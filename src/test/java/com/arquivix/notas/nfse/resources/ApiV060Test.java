package com.arquivix.notas.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import com.arquivix.notas.nfse.Arquivix;
import com.arquivix.notas.nfse.TestHarness;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.types.Device;
import com.arquivix.notas.nfse.types.ExternalInvoice;
import com.arquivix.notas.nfse.types.InvoiceOverview;
import com.arquivix.notas.nfse.types.NotificationPreferences;
import com.arquivix.notas.nfse.types.Paginated;
import com.arquivix.notas.nfse.types.PaymentReminder;
import com.arquivix.notas.nfse.types.RegisterDeviceParams;
import com.arquivix.notas.nfse.types.RevenueSummary;
import com.arquivix.notas.nfse.types.SetPaymentReminderParams;

/** Payment reminder, push devices and preferences, imported NFS-e, overview source and revenue origin (SDK 0.6.0). */
class ApiV060Test extends TestHarness {

	private static final String EXTERNAL = "{\"id\":\"e1\",\"type\":\"nfse\",\"source\":\"external\",\"readOnly\":true,"
			+ "\"notice\":null,\"companyId\":\"c1\",\"environment\":\"live\",\"direction\":\"issued\",\"status\":\"authorized\","
			+ "\"accessKey\":\"k\",\"nfseNumber\":\"42\",\"issuedAt\":\"2026-11-24T13:00:00Z\",\"competenceDate\":\"2026-11-24\","
			+ "\"amount\":150.0,\"providerTaxId\":\"41834687000148\",\"providerName\":\"Ana Doces\",\"takerTaxId\":null,"
			+ "\"takerName\":\"Cliente\",\"serviceCode\":\"010701\",\"serviceDescription\":\"Bolo\",\"cancelledAt\":null,"
			+ "\"importedAt\":\"2026-11-25T03:00:00Z\"}";

	private Arquivix arquivix() {
		return Arquivix.builder().apiKey(API_KEY).baseUrl(server.url("/").toString()).build();
	}

	private static <T> T await(CompletableFuture<Result<T>> f) throws Exception {
		Result<T> result = f.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Ok.class);
		return ((Result.Ok<T>) result).data();
	}

	private static <T> Result.Err<T> awaitErr(CompletableFuture<Result<T>> f) throws Exception {
		Result<T> result = f.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Err.class);
		return (Result.Err<T>) result;
	}

	@Test
	void paymentReminderGetAndSet() throws Exception {
		enqueueJson(200, "{\"data\":{\"enabled\":false,\"daysAfterIssue\":3,\"maxReminders\":2,\"replyTo\":null,"
				+ "\"enabledAt\":null,\"updatedAt\":null}}");
		enqueueJson(200, "{\"data\":{\"enabled\":true,\"daysAfterIssue\":5,\"maxReminders\":2,\"replyTo\":null,"
				+ "\"enabledAt\":\"2026-12-03T12:00:00Z\",\"updatedAt\":\"2026-12-03T12:00:00Z\"}}");
		enqueueJson(200, "{\"data\":{\"enabled\":true,\"daysAfterIssue\":5,\"maxReminders\":2,\"replyTo\":null,"
				+ "\"enabledAt\":\"2026-12-03T12:00:00Z\",\"updatedAt\":\"2026-12-03T12:00:00Z\"}}");
		assertThat(await(arquivix().companies().getPaymentReminder("c1")).enabled()).isFalse();
		assertThat(takeRequest().getPath()).isEqualTo("/v1/companies/c1/payment-reminder");
		PaymentReminder on = await(arquivix().companies().setPaymentReminder("c1",
				new SetPaymentReminderParams(true, 5, null)));
		assertThat(on.maxReminders()).isEqualTo(2);
		RecordedRequest put = takeRequest();
		assertThat(put.getMethod()).isEqualTo("PUT");
		assertThat(put.getBody().readUtf8()).isEqualTo("{\"enabled\":true,\"daysAfterIssue\":5}");
		Map<String, Object> clear = new HashMap<>();
		clear.put("replyTo", null);
		await(arquivix().companies().setPaymentReminder("c1", clear));
		assertThat(takeRequest().getBody().readUtf8()).isEqualTo("{\"replyTo\":null}");
	}

	@Test
	void paymentReminderDaysOutOfRange() throws Exception {
		enqueueJson(422, "{\"code\":\"ERROR_PAYMENT_REMINDER_DAYS_INVALID\",\"message\":\"1 a 30 dias.\"}");
		var err = awaitErr(arquivix().companies().setPaymentReminder("c1", new SetPaymentReminderParams(null, 31, null)));
		assertThat(err.error().code()).isEqualTo("ERROR_PAYMENT_REMINDER_DAYS_INVALID");
	}

	@Test
	void devicesRegisterAndDelete() throws Exception {
		enqueueJson(201, "{\"data\":{\"id\":\"d1\",\"platform\":\"android\",\"createdAt\":\"2026-12-03T12:00:00Z\","
				+ "\"updatedAt\":\"2026-12-03T12:00:00Z\"}}");
		enqueueJson(200, "{\"data\":{\"deleted\":true}}");
		Device device = await(arquivix().devices().register(new RegisterDeviceParams("fcm-token", "android")));
		assertThat(device.platform()).isEqualTo("android");
		RecordedRequest post = takeRequest();
		assertThat(post.getPath()).isEqualTo("/v1/devices");
		assertThat(post.getBody().readUtf8()).isEqualTo("{\"token\":\"fcm-token\",\"platform\":\"android\"}");
		assertThat(await(arquivix().devices().delete("d1")).deleted()).isTrue();
		RecordedRequest delete = takeRequest();
		assertThat(delete.getMethod()).isEqualTo("DELETE");
		assertThat(delete.getPath()).isEqualTo("/v1/devices/d1");
	}

	@Test
	void devicesWithAnApiKeyAnswerUserRequired() throws Exception {
		enqueueJson(403, "{\"code\":\"ERROR_USER_REQUIRED\",\"message\":\"Somente com sessão.\"}");
		var err = awaitErr(arquivix().devices().register(new RegisterDeviceParams("t", "ios")));
		assertThat(err.error().status()).isEqualTo(403);
		assertThat(err.error().code()).isEqualTo("ERROR_USER_REQUIRED");
	}

	@Test
	void notificationPreferencesSendOnlyWhatChanges() throws Exception {
		String body = "{\"data\":{\"push\":{\"invoiceAuthorized\":true,\"invoiceRejected\":true,\"invoiceViewed\":false,"
				+ "\"invoicePaid\":true,\"dasMeiReminder\":true}}}";
		enqueueJson(200, body);
		enqueueJson(200, body);
		assertThat(await(arquivix().notificationPreferences().get()).push().invoiceAuthorized()).isTrue();
		assertThat(takeRequest().getPath()).isEqualTo("/v1/notification-preferences");
		NotificationPreferences prefs = await(arquivix().notificationPreferences()
				.update(new NotificationPreferences.Push(null, null, false, null, null)));
		assertThat(prefs.push().invoiceViewed()).isFalse();
		RecordedRequest put = takeRequest();
		assertThat(put.getMethod()).isEqualTo("PUT");
		assertThat(put.getBody().readUtf8()).isEqualTo("{\"push\":{\"invoiceViewed\":false}}");
	}

	@Test
	void externalInvoicesListAndGet() throws Exception {
		enqueueJson(200, "{\"data\":[" + EXTERNAL + "],\"pagination\":{\"nextCursor\":null,\"hasMore\":false,\"limit\":10}}");
		enqueueJson(200, "{\"data\":" + EXTERNAL + "}");
		Paginated<ExternalInvoice> page = await(arquivix().externalInvoices().list("c1", "received", 2026, 10, null));
		assertThat(page.data()).hasSize(1);
		assertThat(page.data().get(0).readOnly()).isTrue();
		assertThat(takeRequest().getPath())
				.isEqualTo("/v1/external-invoices?company_id=c1&direction=received&year=2026&limit=10");
		ExternalInvoice note = await(arquivix().externalInvoices().get("e1"));
		assertThat(note.nfseNumber()).isEqualTo("42");
		assertThat(note.amount()).isEqualTo(150.0);
		assertThat(takeRequest().getPath()).isEqualTo("/v1/external-invoices/e1");
	}

	@Test
	void cancellingAnExternalInvoiceIsReadOnly() throws Exception {
		enqueueJson(409, "{\"code\":\"ERROR_EXTERNAL_INVOICE_READ_ONLY\",\"message\":\"Somente leitura.\"}");
		var err = awaitErr(arquivix().invoices().get("e1"));
		assertThat(err.error().code()).isEqualTo("ERROR_EXTERNAL_INVOICE_READ_ONLY");
	}

	@Test
	void overviewWithSource() throws Exception {
		enqueueJson(200, "{\"data\":{\"period\":\"30d\",\"source\":\"all\",\"from\":\"2026-11-04\",\"to\":\"2026-12-03\","
				+ "\"timezone\":\"America/Sao_Paulo\",\"counts\":{\"authorized\":1,\"rejected\":0,\"processing\":0,"
				+ "\"viewed\":0,\"paid\":0},\"dailyActivity\":[],\"recentInvoices\":[{\"id\":\"e1\",\"type\":\"nfse\","
				+ "\"source\":\"external\",\"readOnly\":true,\"companyId\":\"c1\",\"environment\":\"live\","
				+ "\"status\":\"authorized\",\"number\":42,\"accessKey\":\"k\",\"amount\":\"150.00\","
				+ "\"recipientName\":\"Cliente\",\"authorizedAt\":\"2026-11-24T13:00:00Z\",\"createdAt\":\"2026-11-24T13:00:00Z\"}]}}");
		InvoiceOverview overview = await(arquivix().invoices().overview("30d", "all"));
		assertThat(overview.source()).isEqualTo("all");
		assertThat(overview.recentInvoices().get(0).id()).isEqualTo("e1");
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices/overview?period=30d&source=all");
	}

	@Test
	void revenueSummaryByOrigin() throws Exception {
		enqueueJson(200, "{\"data\":{\"company_id\":\"c1\",\"year\":2026,\"regime\":\"MEI\",\"origem\":\"externa\","
				+ "\"faturado_ano\":150.0,\"por_mes\":[0,0,0,0,0,0,0,0,0,0,150,0],"
				+ "\"faturado_por_origem\":{\"arquivix\":1000.0,\"externa\":150.0},\"limite_vigente\":81000.0,"
				+ "\"limite_regra\":\"R$ 81.000,00\",\"percentual_usado\":1.42,\"projecao_ano\":null,\"faixa\":\"ok\","
				+ "\"excesso\":null,\"excesso_efeito\":null,\"aviso_ano_anterior\":null,\"top_clientes\":[],\"top_servicos\":[],"
				+ "\"limite_base\":\"producao\"}}");
		RevenueSummary summary = await(arquivix().companies().revenueSummary("c1", 2026, "externa"));
		assertThat(summary.origem()).isEqualTo("externa");
		assertThat(summary.faturadoPorOrigem().arquivix()).isEqualTo(1000.0);
		assertThat(summary.faturadoPorOrigem().externa()).isEqualTo(150.0);
		assertThat(summary.limiteBase()).isEqualTo("producao");
		assertThat(takeRequest().getPath()).isEqualTo("/v1/companies/c1/revenue-summary?year=2026&origem=externa");
	}

	@Test
	void explainedErrorCarriesScreenAndWhereToFix() throws Exception {
		enqueueJson(200, "{\"data\":{\"id\":\"i1\",\"status\":\"rejected\",\"explainedError\":{\"codigo\":\"E0014\","
				+ "\"mensagem_leiga\":\"Número já usado\",\"campo\":\"numeracao\",\"tela\":\"empresa.numeracao\","
				+ "\"onde_corrigir\":\"Empresa > Numeração\",\"acao\":\"falar_com_suporte\",\"reconhecido\":true,"
				+ "\"mensagem_original\":null}}}");
		var explained = await(arquivix().invoices().get("i1")).explainedError();
		assertThat(explained.tela()).isEqualTo("empresa.numeracao");
		assertThat(explained.ondeCorrigir()).isEqualTo("Empresa > Numeração");
		assertThat(explained.acao()).isEqualTo("falar_com_suporte");
	}

	@Test
	void companyKeepsNewAndUnknownAgreementStatus() throws Exception {
		for (String status : new String[] {"no_national_issuer", "status_from_the_future"}) {
			enqueueJson(200, "{\"data\":{\"id\":\"c1\",\"status\":\"ready\",\"setupGaps\":[],"
					+ "\"municipalityAgreement\":{\"status\":\"" + status + "\",\"agreementType\":null,"
					+ "\"checkedAt\":\"2026-12-03T12:00:00Z\"}}}");
			assertThat(await(arquivix().companies().get("c1")).municipalityAgreement().status()).isEqualTo(status);
			takeRequest();
		}
	}
}
