package com.arquivix.notas.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import com.arquivix.notas.nfse.Arquivix;
import com.arquivix.notas.nfse.TestHarness;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.types.CreateConnection;
import com.arquivix.notas.nfse.types.IntegrationConnection;
import com.arquivix.notas.nfse.types.IntegrationOperation;
import com.arquivix.notas.nfse.types.IntegrationUnmatchedPayment;

/** A payment marks the invoice as paid, payments without an invoice and the pick of the invoice (SDK 0.8.0). */
class ApiV080Test extends TestHarness {

	private static final String OPERATION = "\"id\":\"op1\",\"amountCents\":100000,\"commercialState\":\"paid\","
			+ "\"currency\":\"BRL\",\"fiscalStatus\":\"none\",\"operationKey\":\"asaas:pay_1\","
			+ "\"createdAt\":\"2026-12-03T15:00:00Z\",\"updatedAt\":\"2026-12-03T15:00:00Z\"";

	private Arquivix arquivix() {
		return Arquivix.builder().apiKey(API_KEY).baseUrl(server.url("/").toString()).build();
	}

	private static <T> T await(CompletableFuture<Result<T>> f) throws Exception {
		Result<T> result = f.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Ok.class);
		return ((Result.Ok<T>) result).data();
	}

	@Test
	void updateSendsIssueOnPaymentAndReadsCredentialHints() throws Exception {
		enqueueJson(200, "{\"data\":{\"id\":\"c1\",\"provider\":\"asaas\",\"issueOnPayment\":false,"
				+ "\"credentialHints\":{\"access_token\":\"WXYZ\",\"webhookToken\":null}}}");
		IntegrationConnection conn = await(arquivix().integrations().connections().update("c1", false));
		RecordedRequest req = takeRequest();
		assertThat(req.getMethod()).isEqualTo("PATCH");
		assertThat(req.getPath()).isEqualTo("/v1/integrations/connections/c1");
		assertThat(req.getBody().readUtf8()).isEqualTo("{\"issueOnPayment\":false}");
		assertThat(conn.issueOnPayment()).isFalse();
		assertThat(conn.credentialHints()).containsEntry("access_token", "WXYZ").containsEntry("webhookToken", null);
	}

	@Test
	void issueOnPaymentInLiveIsLocked() throws Exception {
		enqueueJson(409, "{\"code\":\"ERROR_INTEGRATION_ISSUE_ON_PAYMENT_LOCKED\",\"message\":\"Em breve.\"}");
		Result<IntegrationConnection> result = arquivix().integrations().connections().update("c1", true)
				.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Err.class);
		Result.Err<IntegrationConnection> err = (Result.Err<IntegrationConnection>) result;
		assertThat(err.error().status()).isEqualTo(409);
		assertThat(err.error().code()).isEqualTo("ERROR_INTEGRATION_ISSUE_ON_PAYMENT_LOCKED");
	}

	@Test
	void createSendsIssueOnPaymentOnlyWhenGiven() throws Exception {
		enqueueJson(201, "{\"data\":{\"connection\":{\"id\":\"c1\"},\"secrets\":{}}}");
		enqueueJson(201, "{\"data\":{\"connection\":{\"id\":\"c2\"},\"secrets\":{}}}");
		await(arquivix().integrations().connections().create(
				new CreateConnection(null, "co", Map.of("access_token", "x"), "test", "asaas", true)));
		assertThat(takeRequest().getBody().readUtf8()).contains("\"issueOnPayment\":true");
		await(arquivix().integrations().connections().create(
				new CreateConnection(null, "co", Map.of("access_token", "x"), "test", "asaas", null)));
		assertThat(takeRequest().getBody().readUtf8()).doesNotContain("issueOnPayment");
	}

	@Test
	void listUnmatchedSendsFiltersAndReadsCandidates() throws Exception {
		enqueueJson(200, "{\"data\":[{" + OPERATION + ",\"paymentMatch\":\"ambiguous\",\"paidInvoiceId\":null,"
				+ "\"candidates\":[{\"invoiceId\":\"a\",\"nfseNumber\":\"7\",\"amountCents\":100000,"
				+ "\"issuedAt\":\"2026-12-01T00:00:00Z\",\"paidAt\":null},{\"invoiceId\":\"b\",\"nfseNumber\":null,"
				+ "\"amountCents\":100000,\"issuedAt\":\"2026-12-02T00:00:00Z\",\"paidAt\":null}]}]}");
		List<IntegrationUnmatchedPayment> rows = await(arquivix().integrations().payments().listUnmatched("test", 10));
		assertThat(takeRequest().getPath()).isEqualTo("/v1/integrations/payments/unmatched?environment=test&limit=10");
		assertThat(rows).hasSize(1);
		assertThat(rows.get(0).operation().id()).isEqualTo("op1");
		assertThat(rows.get(0).operation().paymentMatch()).isEqualTo("ambiguous");
		assertThat(rows.get(0).candidates()).hasSize(2);
		assertThat(rows.get(0).candidates().get(0).nfseNumber()).isEqualTo("7");
		assertThat(rows.get(0).candidates().get(1).nfseNumber()).isNull();
	}

	@Test
	void matchPaymentSendsTheInvoice() throws Exception {
		enqueueJson(200, "{\"data\":{" + OPERATION + ",\"paymentMatch\":\"matched\",\"paidInvoiceId\":\"b\"}}");
		IntegrationOperation op = await(arquivix().integrations().operations().matchPayment("op1", "b"));
		RecordedRequest req = takeRequest();
		assertThat(req.getMethod()).isEqualTo("POST");
		assertThat(req.getPath()).isEqualTo("/v1/integrations/operations/op1/match");
		assertThat(req.getBody().readUtf8()).isEqualTo("{\"invoiceId\":\"b\"}");
		assertThat(op.paymentMatch()).isEqualTo("matched");
		assertThat(op.paidInvoiceId()).isEqualTo("b");
	}

	@Test
	void unknownPaymentMatchPassesThrough() throws Exception {
		enqueueJson(200, "{\"data\":{" + OPERATION + ",\"paymentMatch\":\"future_state\",\"paidInvoiceId\":null}}");
		IntegrationOperation op = await(arquivix().integrations().operations().matchPayment("op1", "b"));
		assertThat(op.paymentMatch()).isEqualTo("future_state");
	}
}
