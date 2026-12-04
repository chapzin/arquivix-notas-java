package com.arquivix.notas.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import com.arquivix.notas.nfse.Arquivix;
import com.arquivix.notas.nfse.TestHarness;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.types.Invoice;
import com.arquivix.notas.nfse.types.InvoicePix;

/** Due date and reminder per note, the receivable filter and the Pix that is not available (SDK 0.7.0). */
class ApiV070Test extends TestHarness {

	private Arquivix arquivix() {
		return Arquivix.builder().apiKey(API_KEY).baseUrl(server.url("/").toString()).build();
	}

	private static <T> T await(CompletableFuture<Result<T>> f) throws Exception {
		Result<T> result = f.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Ok.class);
		return ((Result.Ok<T>) result).data();
	}

	@Test
	void setPaymentTermsSendsBothKeysEvenWhenNull() throws Exception {
		enqueueJson(200, "{\"data\":{\"id\":\"i1\",\"paymentDueDate\":\"2026-12-20\",\"paymentReminder\":true}}");
		enqueueJson(200, "{\"data\":{\"id\":\"i1\",\"paymentDueDate\":null,\"paymentReminder\":null}}");
		Invoice invoice = await(arquivix().invoices().setPaymentTerms("i1", "2026-12-20", true));
		assertThat(invoice.paymentDueDate()).isEqualTo("2026-12-20");
		assertThat(invoice.paymentReminder()).isTrue();
		RecordedRequest put = takeRequest();
		assertThat(put.getMethod()).isEqualTo("PUT");
		assertThat(put.getPath()).isEqualTo("/v1/invoices/i1/payment-terms");
		assertThat(put.getBody().readUtf8()).isEqualTo("{\"dueDate\":\"2026-12-20\",\"reminder\":true}");
		await(arquivix().invoices().setPaymentTerms("i1", null, null));
		assertThat(takeRequest().getBody().readUtf8()).isEqualTo("{\"dueDate\":null,\"reminder\":null}");
	}

	@Test
	void setPaymentTermsInvalidDate() throws Exception {
		enqueueJson(422, "{\"code\":\"ERROR_PAYMENT_DUE_DATE_INVALID\",\"message\":\"Vencimento inválido.\"}");
		Result<Invoice> result = arquivix().invoices().setPaymentTerms("i1", "2020-01-01", null).get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Err.class);
		Result.Err<Invoice> err = (Result.Err<Invoice>) result;
		assertThat(err.error().status()).isEqualTo(422);
		assertThat(err.error().code()).isEqualTo("ERROR_PAYMENT_DUE_DATE_INVALID");
	}

	@Test
	void listFiltersByPayment() throws Exception {
		enqueueJson(200, "{\"data\":[],\"pagination\":{\"limit\":50,\"hasMore\":false,\"nextCursor\":null}}");
		await(arquivix().invoices().list(null, null, null, null, null, null, null, null, "receivable", null, null));
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices?payment=receivable");
	}

	@Test
	void pixSaysWhyItIsUnavailable() throws Exception {
		enqueueJson(200, "{\"data\":{\"invoiceId\":\"i1\",\"copiaECola\":null,\"amount\":null,"
				+ "\"unavailable\":{\"code\":\"ISS_WITHHELD_WITHOUT_AMOUNT\",\"message\":\"ISS retido sem o valor retido.\"}}}");
		InvoicePix pix = await(arquivix().invoices().pix("i1"));
		assertThat(pix.copiaECola()).isNull();
		assertThat(pix.unavailable().code()).isEqualTo("ISS_WITHHELD_WITHOUT_AMOUNT");
	}
}
