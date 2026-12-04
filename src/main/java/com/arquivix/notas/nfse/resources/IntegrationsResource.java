package com.arquivix.notas.nfse.resources;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.CompleteCustomer;
import com.arquivix.notas.nfse.types.CreateConnection;
import com.arquivix.notas.nfse.types.IntegrationConnection;
import com.arquivix.notas.nfse.types.IntegrationConnectionCreated;
import com.arquivix.notas.nfse.types.IntegrationEvent;
import com.arquivix.notas.nfse.types.IntegrationOperation;
import com.arquivix.notas.nfse.types.IntegrationOperationRetry;
import com.arquivix.notas.nfse.types.IntegrationProvider;
import com.arquivix.notas.nfse.types.IntegrationRule;
import com.arquivix.notas.nfse.types.IntegrationRuleInput;
import com.arquivix.notas.nfse.types.IntegrationUnmatchedPayment;
import com.arquivix.notas.nfse.types.PutRules;
import com.arquivix.notas.nfse.types.UpdateCredentials;

/**
 * Payment-platform integrations that issue invoices from sales. Needs a key of the same
 * environment as the connection: a test key cannot reach live connections.
 */
public final class IntegrationsResource {

	private final HttpTransport http;
	private final Connections connections;
	private final Operations operations;
	private final Payments payments;

	public IntegrationsResource(HttpTransport http) {
		this.http = http;
		this.connections = new Connections(http);
		this.operations = new Operations(http);
		this.payments = new Payments(http);
	}

	/** The connections sub-resource. */
	public Connections connections() {
		return connections;
	}

	/** The operations (sales) sub-resource. */
	public Operations operations() {
		return operations;
	}

	/** Payments that marked no invoice as paid. */
	public Payments payments() {
		return payments;
	}

	/** Lists the payment platforms Arquivix can connect to. */
	public CompletableFuture<Result<List<IntegrationProvider>>> listProviders() {
		return http.requestList(HttpMethod.GET, "/integrations/providers", null, null, IntegrationProvider.class);
	}

	/** Connections: {@code arquivix.integrations().connections()}. */
	public static final class Connections {

		private static final String BASE = "/integrations/connections";

		private final HttpTransport http;

		Connections(HttpTransport http) {
			this.http = http;
		}

		/** Lists the connections. */
		public CompletableFuture<Result<List<IntegrationConnection>>> list() {
			return http.requestList(HttpMethod.GET, BASE, null, null, IntegrationConnection.class);
		}

		/** Creates a connection. The response carries the {@code secrets} the platform needs, shown only once. */
		public CompletableFuture<Result<IntegrationConnectionCreated>> create(CreateConnection params) {
			return http.request(HttpMethod.POST, BASE, params, null, null, UnwrapMode.DATA,
					IntegrationConnectionCreated.class);
		}

		/** Fetches a connection. */
		public CompletableFuture<Result<IntegrationConnection>> get(String id) {
			return http.request(HttpMethod.GET, path(id), null, null, null, UnwrapMode.DATA,
					IntegrationConnection.class);
		}

		/**
		 * Chooses what a paid sale does: {@code false} marks as paid the invoice already issued (never issues),
		 * {@code true} issues an invoice per paid sale. Turning it on in live answers 409
		 * {@code ERROR_INTEGRATION_ISSUE_ON_PAYMENT_LOCKED} (coming soon).
		 */
		public CompletableFuture<Result<IntegrationConnection>> update(String id, boolean issueOnPayment) {
			return http.request(HttpMethod.PATCH, path(id), Map.of("issueOnPayment", issueOnPayment), null, null,
					UnwrapMode.DATA, IntegrationConnection.class);
		}

		/** Checks the credentials and identifies the external account. */
		public CompletableFuture<Result<IntegrationConnection>> validate(String id) {
			return post(id, "validate");
		}

		/** Replaces the credentials (for example a rotated API key). */
		public CompletableFuture<Result<IntegrationConnection>> updateCredentials(String id, UpdateCredentials params) {
			return http.request(HttpMethod.PUT, path(id) + "/credentials", params, null, null, UnwrapMode.DATA,
					IntegrationConnection.class);
		}

		/** Starts issuing invoices automatically. */
		public CompletableFuture<Result<IntegrationConnection>> activate(String id) {
			return post(id, "activate");
		}

		/** Stops issuing; events are still recorded. */
		public CompletableFuture<Result<IntegrationConnection>> pause(String id) {
			return post(id, "pause");
		}

		/** Disconnects for good. */
		public CompletableFuture<Result<IntegrationConnection>> disconnect(String id) {
			return post(id, "disconnect");
		}

		/** Lists the rules of a connection. */
		public CompletableFuture<Result<List<IntegrationRule>>> listRules(String id) {
			return http.requestList(HttpMethod.GET, path(id) + "/rules", null, null, IntegrationRule.class);
		}

		/** Replaces the rules of a connection (up to 50). */
		public CompletableFuture<Result<List<IntegrationRule>>> replaceRules(String id, List<IntegrationRuleInput> rules) {
			return http.requestList(HttpMethod.PUT, path(id) + "/rules", new PutRules(rules), null,
					IntegrationRule.class);
		}

		/** Lists the recent events received for a connection. */
		public CompletableFuture<Result<List<IntegrationEvent>>> listEvents(String id, Integer limit) {
			return http.requestList(HttpMethod.GET, path(id) + "/events", null, Query.of("limit", limit),
					IntegrationEvent.class);
		}

		/** Lists the recent operations (sales) and their invoice status. */
		public CompletableFuture<Result<List<IntegrationOperation>>> listOperations(String id, Integer limit) {
			return http.requestList(HttpMethod.GET, path(id) + "/operations", null, Query.of("limit", limit),
					IntegrationOperation.class);
		}

		private CompletableFuture<Result<IntegrationConnection>> post(String id, String action) {
			return http.request(HttpMethod.POST, path(id) + "/" + action, null, null, null, UnwrapMode.DATA,
					IntegrationConnection.class);
		}

		private static String path(String id) {
			return BASE + "/" + CompaniesResource.encode(id);
		}
	}

	/** Operations: {@code arquivix.integrations().operations()}. */
	public static final class Operations {

		private static final String BASE = "/integrations/operations";

		private final HttpTransport http;

		Operations(HttpTransport http) {
			this.http = http;
		}

		/** Fills in the customer of an operation that is waiting for it. */
		public CompletableFuture<Result<IntegrationOperation>> completeCustomer(String id, CompleteCustomer params) {
			return http.request(HttpMethod.PATCH, BASE + "/" + CompaniesResource.encode(id) + "/customer", params,
					null, null, UnwrapMode.DATA, IntegrationOperation.class);
		}

		/** Says which invoice an {@code ambiguous} or {@code unmatched} payment is for and marks it as paid. */
		public CompletableFuture<Result<IntegrationOperation>> matchPayment(String id, String invoiceId) {
			return http.request(HttpMethod.POST, BASE + "/" + CompaniesResource.encode(id) + "/match",
					Map.of("invoiceId", invoiceId), null, null, UnwrapMode.DATA, IntegrationOperation.class);
		}

		/** Tries to issue the invoice of an operation again; a payment looks for its invoice again. */
		public CompletableFuture<Result<IntegrationOperationRetry>> retry(String id) {
			return http.request(HttpMethod.POST, BASE + "/" + CompaniesResource.encode(id) + "/retry", null, null,
					null, UnwrapMode.DATA, IntegrationOperationRetry.class);
		}

		/** Lists the operations waiting for an action; {@code environment} {@code test} or {@code live}. */
		public CompletableFuture<Result<List<JsonNode>>> listPending(String environment, Integer limit) {
			return http.requestList(HttpMethod.GET, BASE, null, Query.of("environment", environment, "limit", limit),
					JsonNode.class);
		}

		public CompletableFuture<Result<JsonNode>> get(String id) {
			return http.request(HttpMethod.GET, BASE + "/" + CompaniesResource.encode(id), null, null, null,
					UnwrapMode.DATA, JsonNode.class);
		}

		/** Ignores an operation; the reason is required. */
		public CompletableFuture<Result<JsonNode>> ignore(String id, String reason) {
			return http.request(HttpMethod.POST, BASE + "/" + CompaniesResource.encode(id) + "/ignore",
					Map.of("reason", reason), null, null, UnwrapMode.DATA, JsonNode.class);
		}

		/** Resolves an operation with {@code customer}, {@code sendEmail} and {@code service}, all optional. */
		public CompletableFuture<Result<JsonNode>> resolve(String id, Map<String, Object> params) {
			return http.request(HttpMethod.POST, BASE + "/" + CompaniesResource.encode(id) + "/resolve",
					params == null ? Map.of() : params, null, null, UnwrapMode.DATA, JsonNode.class);
		}
	}

	/** Payments: {@code arquivix.integrations().payments()}. */
	public static final class Payments {

		private final HttpTransport http;

		Payments(HttpTransport http) {
			this.http = http;
		}

		/**
		 * Payments whose {@code paymentMatch} is {@code ambiguous} (see {@code candidates}) or {@code unmatched},
		 * newest first; {@code environment} {@code test} or {@code live}, {@code limit} 1 to 100.
		 */
		public CompletableFuture<Result<List<IntegrationUnmatchedPayment>>> listUnmatched(String environment,
				Integer limit) {
			return http.requestList(HttpMethod.GET, "/integrations/payments/unmatched", null,
					Query.of("environment", environment, "limit", limit), IntegrationUnmatchedPayment.class);
		}
	}
}
