package com.arquivix.notas.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import com.arquivix.notas.nfse.Arquivix;
import com.arquivix.notas.nfse.TestHarness;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.types.EmailPreferences;
import com.arquivix.notas.nfse.types.Invoice;
import com.arquivix.notas.nfse.types.InvoicePix;
import com.arquivix.notas.nfse.types.PixKey;
import com.arquivix.notas.nfse.types.SetPixKeyParams;

/** Pix, payment marking and e-mail preferences (SDK 0.5.0). */
class ApiV050Test extends TestHarness {

	private Arquivix arquivix() {
		return Arquivix.builder().apiKey(API_KEY).baseUrl(server.url("/").toString()).build();
	}

	private static <T> T await(CompletableFuture<Result<T>> f) throws Exception {
		Result<T> result = f.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Ok.class);
		return ((Result.Ok<T>) result).data();
	}

	@Test
	void pixKeyGetSetAndDelete() throws Exception {
		enqueueJson(200, "{\"data\":null}");
		enqueueJson(200, "{\"data\":{\"type\":\"email\",\"key\":\"pix@exemplo.com\",\"declaredByOwner\":true,"
				+ "\"matchesCompanyTaxId\":false,\"warning\":\"A chave não é o CNPJ\",\"updatedAt\":\"2026-12-01T00:00:00Z\"}}");
		enqueueJson(200, "{\"data\":null}");
		assertThat(await(arquivix().companies().getPixKey("c1"))).isNull();
		assertThat(takeRequest().getPath()).isEqualTo("/v1/companies/c1/pix-key");
		PixKey key = await(arquivix().companies().setPixKey("c1", new SetPixKeyParams("email", "pix@exemplo.com", true)));
		assertThat(key.matchesCompanyTaxId()).isFalse();
		RecordedRequest put = takeRequest();
		assertThat(put.getMethod()).isEqualTo("PUT");
		assertThat(put.getBody().readUtf8())
				.isEqualTo("{\"type\":\"email\",\"key\":\"pix@exemplo.com\",\"declaredByOwner\":true}");
		await(arquivix().companies().deletePixKey("c1"));
		assertThat(takeRequest().getMethod()).isEqualTo("DELETE");
	}

	@Test
	void invoicePixAndPaidMarking() throws Exception {
		enqueueJson(200, "{\"data\":{\"invoiceId\":\"i1\",\"copiaECola\":\"000201...\",\"amount\":150.5}}");
		enqueueJson(200, "{\"data\":{\"id\":\"i1\",\"paidAt\":\"2026-12-02T10:00:00Z\",\"viewedAt\":\"2026-12-01T09:00:00Z\"}}");
		enqueueJson(200, "{\"data\":{\"id\":\"i1\",\"paidAt\":null}}");
		InvoicePix pix = await(arquivix().invoices().pix("i1"));
		assertThat(pix.amount()).isEqualTo(150.5);
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices/i1/pix");
		Invoice paid = await(arquivix().invoices().markPaid("i1"));
		assertThat(paid.paidAt()).isEqualTo("2026-12-02T10:00:00Z");
		assertThat(paid.viewedAt()).isNotNull();
		RecordedRequest post = takeRequest();
		assertThat(post.getMethod()).isEqualTo("POST");
		assertThat(post.getPath()).isEqualTo("/v1/invoices/i1/paid");
		assertThat(await(arquivix().invoices().unmarkPaid("i1")).paidAt()).isNull();
		assertThat(takeRequest().getMethod()).isEqualTo("DELETE");
	}

	@Test
	void emailPreferences() throws Exception {
		enqueueJson(200, "{\"data\":{\"dasMeiReminder\":true}}");
		enqueueJson(200, "{\"data\":{\"dasMeiReminder\":false}}");
		assertThat(await(arquivix().emailPreferences().get()).dasMeiReminder()).isTrue();
		assertThat(takeRequest().getPath()).isEqualTo("/v1/email-preferences");
		EmailPreferences updated = await(arquivix().emailPreferences().update(false));
		assertThat(updated.dasMeiReminder()).isFalse();
		RecordedRequest put = takeRequest();
		assertThat(put.getMethod()).isEqualTo("PUT");
		assertThat(put.getBody().readUtf8()).isEqualTo("{\"dasMeiReminder\":false}");
	}
}
