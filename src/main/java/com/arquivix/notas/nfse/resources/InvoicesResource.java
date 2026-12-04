package com.arquivix.notas.nfse.resources;

import com.arquivix.notas.nfse.types.InvoicePix;
import com.arquivix.notas.nfse.types.NfeInutilizationParams;
import com.arquivix.notas.nfse.types.NfeLastNumber;
import com.arquivix.notas.nfse.types.NfeNumberGap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import com.arquivix.notas.nfse.transport.DownloadedFile;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.Invoice;
import com.arquivix.notas.nfse.types.InvoiceBatchItem;
import com.arquivix.notas.nfse.types.InvoiceBatchSummary;
import com.arquivix.notas.nfse.types.InvoiceCalculation;
import com.arquivix.notas.nfse.types.InvoiceCancelParams;
import com.arquivix.notas.nfse.types.InvoiceCreateParams;
import com.arquivix.notas.nfse.types.InvoiceCreateResult;
import com.arquivix.notas.nfse.types.InvoiceOverview;
import com.arquivix.notas.nfse.types.InvoiceReviewResult;
import com.arquivix.notas.nfse.types.RequestInvoiceEmail;
import com.arquivix.notas.nfse.types.ReviewInvoices;
import com.arquivix.notas.nfse.types.Schedule;
import com.arquivix.notas.nfse.types.SubstituteInvoice;
import com.arquivix.notas.nfse.types.InvoiceDownloadUrl;
import com.arquivix.notas.nfse.types.InvoiceEmailResult;
import com.arquivix.notas.nfse.types.InvoiceEvent;
import com.arquivix.notas.nfse.types.Paginated;

/** NFS-e invoice operations. */
public final class InvoicesResource {

	private static final String BASE = "/invoices";

	private final HttpTransport http;

	public InvoicesResource(HttpTransport http) {
		this.http = http;
	}

	/**
	 * Issues an invoice, or schedules one. Safe to retry with the same {@code idempotencyKey} without
	 * double-issuing. With {@code options.type} {@code IMMEDIATE} (default) the answer is {@code 202}
	 * with the invoice queued; with {@code SCHEDULE} or {@code RECURRING} it is {@code 202} with the
	 * schedule (see {@link InvoiceCreateResult#isSchedule()}).
	 */
	public CompletableFuture<Result<InvoiceCreateResult>> create(InvoiceCreateParams params, String idempotencyKey) {
		boolean scheduled =
				params != null
						&& params.options() != null
						&& ("SCHEDULE".equals(params.options().type()) || "RECURRING".equals(params.options().type()));
		return http.request(
						HttpMethod.POST, BASE, params, null, idempotencyKey, UnwrapMode.DATA, JsonNode.class)
				.thenApply(
						res -> {
							if (res instanceof Result.Err<JsonNode> err) {
								return Result.<InvoiceCreateResult>err(err.error());
							}
							JsonNode data = ((Result.Ok<JsonNode>) res).data();
							if (data == null) {
								return Result.<InvoiceCreateResult>ok(null);
							}
							boolean isSchedule = scheduled || data.has("next_run_on") || data.has("anchor_on");
							if (isSchedule) {
								return Result.ok(
										new InvoiceCreateResult(null, http.mapper().convertValue(data, Schedule.class)));
							}
							return Result.ok(
									new InvoiceCreateResult(http.mapper().convertValue(data, Invoice.class), null));
						});
	}

	/** Convenience overload without an idempotency key. */
	public CompletableFuture<Result<InvoiceCreateResult>> create(InvoiceCreateParams params) {
		return create(params, null);
	}

	/**
	 * Issues 1 to 50 invoices in one call, for one company or several. Items are checked one by one:
	 * valid ones are saved together, invalid ones come back {@code rejected} and are not saved. Match
	 * {@code results[].index} to the item you sent, fix only the rejected ones and send them again. Set
	 * an {@code idempotencyKey} per item; the {@code Idempotency-Key} header is not used by this route.
	 */
	public CompletableFuture<Result<InvoiceBatchSummary>> createBatch(List<InvoiceBatchItem> items) {
		List<Map<String, Object>> invoices = new java.util.ArrayList<>();
		for (InvoiceBatchItem item : items) {
			Map<String, Object> entry =
					http.mapper().convertValue(item.invoice(), new TypeReference<LinkedHashMap<String, Object>>() {});
			if (item.idempotencyKey() != null) {
				entry.put("idempotencyKey", item.idempotencyKey());
			}
			invoices.add(entry);
		}
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("invoices", invoices);
		return http.request(
				HttpMethod.POST, BASE + "/batches", body, null, null, UnwrapMode.DATA,
				InvoiceBatchSummary.class);
	}

	/**
	 * Estimates the taxes of an invoice without issuing, storing or charging anything. A fiscal gap
	 * is not an error: the result has {@code status == "blocked"} with {@code blocking} and
	 * {@code pendingFields}.
	 */
	public CompletableFuture<Result<InvoiceCalculation>> calculate(InvoiceCreateParams params) {
		return http.request(
				HttpMethod.POST, BASE + "/calculate", params, null, null, UnwrapMode.DATA,
				InvoiceCalculation.class);
	}

	/** Fetches a single invoice by id. */
	public CompletableFuture<Result<Invoice>> get(String id) {
		return http.request(
				HttpMethod.GET, BASE + "/" + encode(id), null, null, null, UnwrapMode.DATA, Invoice.class);
	}

	/** Lists one page of invoices. */
	public CompletableFuture<Result<Paginated<Invoice>>> list(
			String companyId, String status, String from, String to, String externalId, Integer limit,
			String cursor) {
		return http.list(BASE, listQuery(companyId, status, from, to, externalId, limit, cursor),
				UnwrapMode.NONE, Invoice.class);
	}

	/** Lists one page of invoices, also filtered by the customer's CPF or CNPJ (digits). */
	public CompletableFuture<Result<Paginated<Invoice>>> list(
			String companyId, String status, String from, String to, String externalId, String customerTaxId,
			Integer limit, String cursor) {
		Map<String, Object> query = listQuery(companyId, status, from, to, externalId, limit, cursor);
		query.put("customerTaxId", customerTaxId);
		return http.list(BASE, query, UnwrapMode.NONE, Invoice.class);
	}

	/** Lists one page of invoices with no filters. */
	public CompletableFuture<Result<Paginated<Invoice>>> list() {
		return list(null, null, null, null, null, null, null);
	}

	/**
	 * Walks every page of invoices lazily.
	 *
	 * <p><b>Documented exception to the never-throw rule:</b> if fetching a page fails, a
	 * {@code ArquivixApiError} is thrown from the stream.
	 */
	public Stream<Invoice> iterate(
			String companyId, String status, String from, String to, String externalId, Integer limit,
			String cursor) {
		return http.iterate(BASE, listQuery(companyId, status, from, to, externalId, limit, cursor),
				UnwrapMode.NONE, Invoice.class);
	}

	/** Walks every page of invoices of one customer lazily (same exception to the never-throw rule). */
	public Stream<Invoice> iterate(
			String companyId, String status, String from, String to, String externalId, String customerTaxId,
			Integer limit, String cursor) {
		Map<String, Object> query = listQuery(companyId, status, from, to, externalId, limit, cursor);
		query.put("customerTaxId", customerTaxId);
		return http.iterate(BASE, query, UnwrapMode.NONE, Invoice.class);
	}

	/** Lists one page of an invoice's status-transition events. */
	public CompletableFuture<Result<Paginated<InvoiceEvent>>> events(String id, Integer limit, String cursor) {
		return http.list(BASE + "/" + encode(id) + "/events", CompaniesResource.listQuery(limit, cursor),
				UnwrapMode.NONE, InvoiceEvent.class);
	}

	/** Downloads the invoice PDF (binary). */
	public CompletableFuture<Result<DownloadedFile>> pdf(String id) {
		return http.requestRaw(HttpMethod.GET, BASE + "/" + encode(id) + "/pdf", null);
	}

	/** Downloads the invoice XML (binary). */
	public CompletableFuture<Result<DownloadedFile>> xml(String id) {
		return http.requestRaw(HttpMethod.GET, BASE + "/" + encode(id) + "/xml", null);
	}

	/** Requests a presigned download URL ({@code format} is {@code "pdf"} or {@code "xml"}). */
	public CompletableFuture<Result<InvoiceDownloadUrl>> downloadUrl(String id, String format) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("format", format);
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/download-url", body, null, null,
				UnwrapMode.DATA, InvoiceDownloadUrl.class);
	}

	/**
	 * Cancels an invoice. A queued invoice is cancelled at once ({@code status = "cancelled"}); an
	 * authorized one moves to {@code cancelling} while the cancellation is processed, and a processing
	 * one stays {@code processing} with {@code cancellationRequestedAt} set. Call {@link #get} later:
	 * {@code cancelled} when done, or back to {@code authorized} with {@code lastErrorCode} when the
	 * cancellation was rejected.
	 */
	public CompletableFuture<Result<Invoice>> cancel(String id, InvoiceCancelParams params) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/cancel", params, null, null, UnwrapMode.DATA,
				Invoice.class);
	}

	/**
	 * Sends the invoice by email. {@code email} is another destination than the customer's address
	 * ({@code null} uses the customer's). The invoice must be authorized with its documents ready.
	 * Idempotent when {@code idempotencyKey} is set.
	 */
	public CompletableFuture<Result<InvoiceEmailResult>> sendEmail(String id, String email, String idempotencyKey) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/email", email == null ? null : new RequestInvoiceEmail(email), null,
				idempotencyKey, UnwrapMode.DATA, InvoiceEmailResult.class);
	}

	/** Sends the invoice to the customer by email. Idempotent when {@code idempotencyKey} is set. */
	public CompletableFuture<Result<InvoiceEmailResult>> sendEmail(String id, String idempotencyKey) {
		return sendEmail(id, null, idempotencyKey);
	}

	/** Convenience overload without an idempotency key. */
	public CompletableFuture<Result<InvoiceEmailResult>> sendEmail(String id) {
		return sendEmail(id, null, null);
	}

	/**
	 * Replaces an authorized invoice with a corrected one: only {@code description} (why), {@code
	 * service.description}, {@code purchaseOrder} and {@code notes} can change. Answers {@code 202} with
	 * the new invoice. Idempotent when {@code idempotencyKey} is set.
	 */
	public CompletableFuture<Result<Invoice>> substitute(
			String id, SubstituteInvoice params, String idempotencyKey) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/substitute", params, null, idempotencyKey,
				UnwrapMode.DATA, Invoice.class);
	}

	/** Convenience overload without an idempotency key. */
	public CompletableFuture<Result<Invoice>> substitute(String id, SubstituteInvoice params) {
		return substitute(id, params, null);
	}

	/** Counters, daily activity and the latest invoices. {@code period} is {@code 7d} (default) or {@code 30d}. */
	public CompletableFuture<Result<InvoiceOverview>> overview(String period) {
		return http.request(
				HttpMethod.GET, BASE + "/overview", null, Query.of("period", period), null, UnwrapMode.DATA,
				InvoiceOverview.class);
	}

	/**
	 * Overview with {@code source}: {@code arquivix} (default), {@code all} (also the NFS-e the company issued
	 * elsewhere, imported from the national portal) or {@code external} (only those).
	 */
	public CompletableFuture<Result<InvoiceOverview>> overview(String period, String source) {
		return http.request(HttpMethod.GET, BASE + "/overview", null, Query.of("period", period, "source", source),
				null, UnwrapMode.DATA, InvoiceOverview.class);
	}

	/**
	 * Resolves invoices in {@code manual_review} (up to 100). {@code action} is {@code retry} (send again
	 * with the same DPS, never issues twice) or {@code discard} (reject, only after the portal confirms
	 * the DPS was never registered).
	 */
	public CompletableFuture<Result<InvoiceReviewResult>> review(String action, List<String> invoiceIds) {
		return http.request(
				HttpMethod.POST, BASE + "/review", new ReviewInvoices(action, invoiceIds), null, null,
				UnwrapMode.DATA, InvoiceReviewResult.class);
	}

	private static Map<String, Object> listQuery(
			String companyId, String status, String from, String to, String externalId, Integer limit,
			String cursor) {
		Map<String, Object> query = new LinkedHashMap<>();
		query.put("companyId", companyId);
		query.put("status", status);
		query.put("from", from);
		query.put("to", to);
		query.put("externalId", externalId);
		query.put("limit", limit);
		query.put("cursor", cursor);
		return query;
	}

	private static String encode(String value) {
		return CompaniesResource.encode(value);
	}

	/**
	 * Lists one page of invoices also filtered by {@code type} ({@code nfse}, {@code nfe}, {@code nfce},
	 * {@code all}) and {@code origin} ({@code dashboard}, {@code api}, {@code integration}, {@code schedule},
	 * {@code import}).
	 */
	public CompletableFuture<Result<Paginated<Invoice>>> list(
			String companyId, String status, String from, String to, String externalId, String customerTaxId,
			String type, String origin, Integer limit, String cursor) {
		Map<String, Object> query = listQuery(companyId, status, from, to, externalId, limit, cursor);
		query.put("customerTaxId", customerTaxId);
		query.put("type", type);
		query.put("origin", origin);
		return http.list(BASE, query, UnwrapMode.NONE, Invoice.class);
	}

	/**
	 * Lists one page of invoices with every filter, {@code payment} included: {@code receivable} (authorized, not
	 * paid), {@code viewed} (not paid, the customer opened the link) or {@code paid}. NFS-e only.
	 */
	public CompletableFuture<Result<Paginated<Invoice>>> list(
			String companyId, String status, String from, String to, String externalId, String customerTaxId,
			String type, String origin, String payment, Integer limit, String cursor) {
		Map<String, Object> query = listQuery(companyId, status, from, to, externalId, limit, cursor);
		query.put("customerTaxId", customerTaxId);
		query.put("type", type);
		query.put("origin", origin);
		query.put("payment", payment);
		return http.list(BASE, query, UnwrapMode.NONE, Invoice.class);
	}

	/** Walks every page of invoices with every filter lazily (same exception to the never-throw rule). */
	public Stream<Invoice> iterate(
			String companyId, String status, String from, String to, String externalId, String customerTaxId,
			String type, String origin, String payment, Integer limit, String cursor) {
		Map<String, Object> query = listQuery(companyId, status, from, to, externalId, limit, cursor);
		query.put("customerTaxId", customerTaxId);
		query.put("type", type);
		query.put("origin", origin);
		query.put("payment", payment);
		return http.iterate(BASE, query, UnwrapMode.NONE, Invoice.class);
	}

	/** Issues an NF-e or NFC-e (body with {@code type} {@code nfe} or {@code nfce}). Homologação only for now. */
	public CompletableFuture<Result<JsonNode>> createNfe(Object body, String idempotencyKey) {
		return http.request(HttpMethod.POST, BASE, body, null, idempotencyKey, UnwrapMode.DATA, JsonNode.class);
	}

	/** Validates a document without issuing it; {@code includeXml} returns the signed-ready XML. */
	public CompletableFuture<Result<JsonNode>> validate(Object body, Boolean includeXml) {
		return http.request(HttpMethod.POST, BASE + "/validate", body, Query.of("includeXml", includeXml), null,
				UnwrapMode.DATA, JsonNode.class);
	}

	public CompletableFuture<Result<Invoice>> getByExternalId(String externalId) {
		return http.request(HttpMethod.GET, BASE + "/external/" + encode(externalId), null, null, null,
				UnwrapMode.DATA, Invoice.class);
	}

	/** Downloads the DANFE in a layout: {@code 80mm} or {@code a4}. */
	public CompletableFuture<Result<DownloadedFile>> pdf(String id, String layout) {
		return http.requestRaw(HttpMethod.GET, BASE + "/" + encode(id) + "/pdf", Query.of("layout", layout));
	}

	/** Sends a rejected NF-e or NFC-e again with a corrected body. */
	public CompletableFuture<Result<JsonNode>> resubmit(String id, Object body) {
		return http.request(HttpMethod.PUT, BASE + "/" + encode(id), body, null, null, UnwrapMode.DATA,
				JsonNode.class);
	}

	/** Correction letter of an authorized NF-e. */
	public CompletableFuture<Result<JsonNode>> correct(String id, String correction) {
		return http.request(HttpMethod.POST, BASE + "/" + encode(id) + "/corrections",
				Map.of("correction", correction), null, null, UnwrapMode.DATA, JsonNode.class);
	}

	/**
	 * Static Pix of an authorized note (key of the company, no reconciliation); {@code unavailable} says why a
	 * note goes without one.
	 */
	public CompletableFuture<Result<InvoicePix>> pix(String id) {
		return http.request(HttpMethod.GET, BASE + "/" + encode(id) + "/pix", null, null, null, UnwrapMode.DATA,
				InvoicePix.class);
	}

	/**
	 * Sets the due date ({@code YYYY-MM-DD}, or null to remove it) and the payment reminder ({@code true},
	 * {@code false}, or null to follow the company setting) of one NFS-e. Both keys are always sent. Errors:
	 * 409 {@code ERROR_INVOICE_NOT_PAYABLE}, 422 {@code ERROR_PAYMENT_DUE_DATE_INVALID}.
	 */
	public CompletableFuture<Result<Invoice>> setPaymentTerms(String id, String dueDate, Boolean reminder) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("dueDate", dueDate);
		body.put("reminder", reminder);
		return http.request(HttpMethod.PUT, BASE + "/" + encode(id) + "/payment-terms", body, null, null,
				UnwrapMode.DATA, Invoice.class);
	}

	/** Marks the note paid by hand ({@code paidAt}); nothing is reconciled automatically. */
	public CompletableFuture<Result<Invoice>> markPaid(String id) {
		return http.request(HttpMethod.POST, BASE + "/" + encode(id) + "/paid", null, null, null, UnwrapMode.DATA,
				Invoice.class);
	}

	/** Undoes {@link #markPaid(String)}. */
	public CompletableFuture<Result<Invoice>> unmarkPaid(String id) {
		return http.request(HttpMethod.DELETE, BASE + "/" + encode(id) + "/paid", null, null, null, UnwrapMode.DATA,
				Invoice.class);
	}

	public CompletableFuture<Result<JsonNode>> discard(String id) {
		return http.request(HttpMethod.POST, BASE + "/" + encode(id) + "/discard", null, null, null,
				UnwrapMode.DATA, JsonNode.class);
	}

	/** Asks the SEFAZ again for a document without a final answer. */
	public CompletableFuture<Result<JsonNode>> sync(String id) {
		return http.request(HttpMethod.POST, BASE + "/" + encode(id) + "/sync", null, null, null,
				UnwrapMode.DATA, JsonNode.class);
	}

	public CompletableFuture<Result<DownloadedFile>> eventXml(String id, String eventId) {
		return http.requestRaw(HttpMethod.GET, BASE + "/" + encode(id) + "/events/" + encode(eventId) + "/xml",
				null);
	}

	/** Last number used in each series; {@code type} {@code nfe} or {@code nfce}. */
	public CompletableFuture<Result<List<NfeLastNumber>>> numbering(String type, String companyId) {
		return http.requestList(HttpMethod.GET, BASE + "/numbering", null,
				Query.of("type", type, "companyId", companyId), NfeLastNumber.class);
	}

	/** Ranges of skipped numbers; {@code type} {@code nfe} or {@code nfce}. */
	public CompletableFuture<Result<List<NfeNumberGap>>> numberGaps(String type, String companyId) {
		return http.requestList(HttpMethod.GET, BASE + "/number-gaps", null,
				Query.of("type", type, "companyId", companyId), NfeNumberGap.class);
	}

	/** Inutilizes a range of NF-e or NFC-e numbers. Safe to retry with the same {@code idempotencyKey}. */
	public CompletableFuture<Result<JsonNode>> createInutilization(
			NfeInutilizationParams params, String idempotencyKey) {
		return http.request(HttpMethod.POST, BASE + "/inutilizations", params, null, idempotencyKey,
				UnwrapMode.DATA, JsonNode.class);
	}

	public CompletableFuture<Result<Paginated<JsonNode>>> listInutilizations(
			String type, String companyId, String status, Integer limit, String cursor) {
		return http.list(BASE + "/inutilizations", Query.of("type", type, "companyId", companyId, "status", status,
				"limit", limit, "cursor", cursor), UnwrapMode.NONE, JsonNode.class);
	}

	public CompletableFuture<Result<DownloadedFile>> inutilizationXml(String id, String type) {
		return http.requestRaw(HttpMethod.GET, BASE + "/inutilizations/" + encode(id) + "/xml",
				Query.of("type", type));
	}
}
