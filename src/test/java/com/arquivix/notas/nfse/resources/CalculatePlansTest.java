package com.arquivix.notas.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import com.arquivix.notas.nfse.Arquivix;
import com.arquivix.notas.nfse.TestHarness;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.types.InvoiceCalculation;
import com.arquivix.notas.nfse.types.InvoiceCreateParams;
import com.arquivix.notas.nfse.types.Paginated;
import com.arquivix.notas.nfse.types.PlanPrice;
import com.arquivix.notas.nfse.types.PlanRecommendation;
import com.arquivix.notas.nfse.types.Webhook;

class CalculatePlansTest extends TestHarness {

	@Test
	void calculateReturnsTheEstimateAndOmitsAMissingCustomer() throws Exception {
		enqueueJson(
				200,
				"{\"data\":{\"preEmission\":true,\"status\":\"ready\","
						+ "\"taxes\":{\"iss\":{\"base\":\"15000.00\",\"rate\":\"3\",\"amount\":\"450.00\"},"
						+ "\"ibsTotal\":{\"base\":\"14550.00\",\"amount\":\"14.55\"}},"
						+ "\"netReceivableAmount\":\"15000.00\",\"blocking\":null}}");

		InvoiceCreateParams params =
				InvoiceCreateParams.of(
								null, InvoiceCreateParams.Service.ofDescription("Consultoria"), 15000.0, "2026-10-16")
						.withCompanyTaxId("11222333000181");
		Result<InvoiceCalculation> result = arquivix().invoices().calculate(params).get(5, TimeUnit.SECONDS);

		InvoiceCalculation estimate = ((Result.Ok<InvoiceCalculation>) result).data();
		assertThat(estimate.status()).isEqualTo("ready");
		assertThat(estimate.taxes().iss().amount()).isEqualTo("450.00");
		assertThat(estimate.taxes().ibsTotal().rate()).isNull();
		RecordedRequest request = takeRequest();
		assertThat(request.getMethod()).isEqualTo("POST");
		assertThat(request.getPath()).isEqualTo("/v1/invoices/calculate");
		assertThat(request.getBody().readUtf8()).doesNotContain("customer");
	}

	@Test
	void calculateBlockedIsDataNotAnError() throws Exception {
		enqueueJson(
				200,
				"{\"data\":{\"status\":\"blocked\","
						+ "\"blocking\":{\"code\":\"TAX_RATE_NOT_FOUND\",\"message\":\"x\",\"step\":\"s\"},"
						+ "\"pendingFields\":[{\"field\":\"iss.rate\",\"reason\":\"missing\"}]}}");

		Result<InvoiceCalculation> result =
				arquivix()
						.invoices()
						.calculate(InvoiceCreateParams.of(null, null, 10.0, "2026-10-16"))
						.get(5, TimeUnit.SECONDS);

		InvoiceCalculation estimate = ((Result.Ok<InvoiceCalculation>) result).data();
		assertThat(estimate.blocking().code()).isEqualTo("TAX_RATE_NOT_FOUND");
		assertThat(estimate.pendingFields()).hasSize(1);
	}

	@Test
	void plansCatalogListGetAndQuote() throws Exception {
		enqueueJson(
				200,
				"{\"data\":[{\"slug\":\"solo\",\"monthlyAllowance\":200,\"monthlyEquivalentCents\":2990}],"
						+ "\"pagination\":{\"limit\":5,\"hasMore\":false,\"nextCursor\":null}}");
		enqueueJson(200, "{\"data\":{\"slug\":\"equipe\",\"monthlyEquivalentCents\":8990}}");
		enqueueJson(
				200, "{\"data\":{\"recommended_plan\":\"escala\",\"total_estimated_cents\":179990}}");
		enqueueJson(200, "{\"data\":null}");

		Result<Paginated<PlanPrice>> page = arquivix().plans().list(5, null).get(5, TimeUnit.SECONDS);
		assertThat(((Result.Ok<Paginated<PlanPrice>>) page).data().data().get(0).slug())
				.isEqualTo("solo");
		assertThat(takeRequest().getPath()).isEqualTo("/v1/plans?limit=5");

		Result<PlanPrice> plan = arquivix().plans().get("equipe").get(5, TimeUnit.SECONDS);
		assertThat(((Result.Ok<PlanPrice>) plan).data().monthlyEquivalentCents()).isEqualTo(8990);

		Result<PlanRecommendation> quote = arquivix().plans().quote(20000).get(5, TimeUnit.SECONDS);
		PlanRecommendation recommendation = ((Result.Ok<PlanRecommendation>) quote).data();
		assertThat(recommendation.recommendedPlan()).isEqualTo("escala");
		assertThat(recommendation.totalEstimatedCents()).isEqualTo(179990);
		takeRequest();
		assertThat(takeRequest().getPath()).isEqualTo("/v1/plans/quote?volume=20000");

		Result<PlanRecommendation> none = arquivix().plans().quote(0).get(5, TimeUnit.SECONDS);
		assertThat(((Result.Ok<PlanRecommendation>) none).data()).isNull();
	}

	@Test
	void subscribableEventsExcludeWebhookTest() {
		assertThat(Webhook.WEBHOOK_EVENTS).hasSize(12);
		assertThat(Webhook.WEBHOOK_EVENTS)
				.contains(
						"nfse.invoice.fiscal_discrepancy",
						"nfse.invoice.cancelled",
						"nfse.invoice.taker_rejected",
						"nfse.invoice.cancellation_rejected");
		assertThat(Webhook.WEBHOOK_EVENTS).doesNotContain("webhook.test");
	}

	private Arquivix arquivix() {
		return Arquivix.builder().apiKey(API_KEY).baseUrl(server.url("/").toString()).build();
	}
}
