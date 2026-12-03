package com.arquivix.notas.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import com.arquivix.notas.nfse.Arquivix;
import com.arquivix.notas.nfse.TestHarness;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.types.CteCorrection;
import com.arquivix.notas.nfse.types.CteReadiness;
import com.arquivix.notas.nfse.types.DpsNumberingCheck;
import com.arquivix.notas.nfse.types.NfeInutilizationParams;
import com.arquivix.notas.nfse.types.NfeNumberGap;
import com.arquivix.notas.nfse.types.Paginated;
import com.arquivix.notas.nfse.types.ProcuradorCertificate;
import com.arquivix.notas.nfse.types.RevenueSummary;
import com.arquivix.notas.nfse.types.ServiceCodeSuggestion;

/** Request and response details of the operations added in contract 0.4.0. */
class ApiV040Test extends TestHarness {

	private Arquivix arquivix() {
		return Arquivix.builder().apiKey(API_KEY).baseUrl(server.url("/").toString()).build();
	}

	private static <T> T await(CompletableFuture<Result<T>> f) throws Exception {
		Result<T> result = f.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Ok.class);
		return ((Result.Ok<T>) result).data();
	}

	@Test
	void revenueSummaryParsesTheSnakeCaseFields() throws Exception {
		enqueueJson(200, "{\"data\":{\"company_id\":\"c1\",\"year\":2026,\"regime\":\"MEI\",\"faturado_ano\":60000.5,"
				+ "\"por_mes\":[1,2,3,4,5,6,7,8,9,10,11,12],\"limite_vigente\":81000,\"limite_regra\":\"mei\","
				+ "\"percentual_usado\":74.1,\"projecao_ano\":72000,\"faixa\":\"atencao\","
				+ "\"top_clientes\":[{\"nome\":\"Maria\",\"total\":100}],"
				+ "\"top_servicos\":[{\"codigo\":\"010101\",\"descricao\":\"Consultoria\",\"total\":50}]}}");
		RevenueSummary summary = await(arquivix().companies().revenueSummary("c1", 2026));
		assertThat(summary.faturadoAno()).isEqualTo(60000.5);
		assertThat(summary.porMes()).hasSize(12);
		assertThat(summary.faixa()).isEqualTo("atencao");
		assertThat(summary.topClientes().get(0).nome()).isEqualTo("Maria");
		assertThat(summary.topServicos().get(0).codigo()).isEqualTo("010101");
		assertThat(takeRequest().getPath()).isEqualTo("/v1/companies/c1/revenue-summary?year=2026");
	}

	@Test
	void revenueSummaryWithoutYearSendsNoQuery() throws Exception {
		enqueueJson(200, "{\"data\":{\"company_id\":\"c1\",\"year\":2026,\"faixa\":null}}");
		RevenueSummary summary = await(arquivix().companies().revenueSummary("c1", null));
		assertThat(summary.faixa()).isNull();
		assertThat(takeRequest().getPath()).isEqualTo("/v1/companies/c1/revenue-summary");
	}

	@Test
	void dpsCheckAndConfirm() throws Exception {
		enqueueJson(200, "{\"data\":{\"series\":\"1\",\"nextNumber\":10,\"usedNumbers\":[10,11],"
				+ "\"suggestedNext\":12,\"moreMayBeUsed\":false}}");
		enqueueJson(200, "{\"data\":{\"lastNumber\":11,\"series\":\"1\"}}");
		enqueueJson(200, "{\"data\":{\"lastNumber\":11,\"series\":\"1\"}}");
		DpsNumberingCheck check = await(arquivix().dpsSequence().check("c1"));
		assertThat(check.usedNumbers()).containsExactly(10L, 11L);
		assertThat(takeRequest().getPath()).isEqualTo("/v1/companies/c1/dps-sequence/check");
		await(arquivix().dpsSequence().confirm("c1", 11L));
		assertThat(takeRequest().getBody().readUtf8()).isEqualTo("{\"lastNumber\":11}");
		await(arquivix().dpsSequence().confirm("c1", null));
		assertThat(takeRequest().getBodySize()).isZero();
	}

	@Test
	void procuradorAndReadiness() throws Exception {
		enqueueJson(200, "{\"data\":{\"available\":true,\"taxId\":\"12345678000195\",\"companyProxy\":false}}");
		enqueueJson(200, "{\"data\":{\"status\":\"ready\",\"message\":\"ok\",\"checkedAt\":\"2026-12-01T00:00:00Z\"}}");
		ProcuradorCertificate p = await(arquivix().certificates().procurador("c1"));
		assertThat(p.available()).isTrue();
		takeRequest();
		CteReadiness r = await(arquivix().cte().readiness("c1"));
		assertThat(r.status()).isEqualTo("ready");
		assertThat(takeRequest().getPath()).isEqualTo("/v1/cte/readiness?companyId=c1");
	}

	@Test
	void cteCreateSendsIdempotencyKeyAndCorrectSendsTheList() throws Exception {
		enqueueJson(202, "{\"data\":{\"id\":\"t1\",\"status\":\"processing\"}}");
		enqueueJson(200, "{\"data\":{\"id\":\"t1\"}}");
		JsonNode cte = await(arquivix().cte().create(Map.of("companyId", "c1"), "key-9"));
		assertThat(cte.get("status").asText()).isEqualTo("processing");
		assertThat(takeRequest().getHeader("Idempotency-Key")).isEqualTo("key-9");
		await(arquivix().cte().correct("t1", List.of(CteCorrection.of("ide", "natOp", "Frete"))));
		RecordedRequest req = takeRequest();
		assertThat(req.getPath()).isEqualTo("/v1/cte/t1/correction");
		assertThat(req.getBody().readUtf8())
				.isEqualTo("{\"corrections\":[{\"group\":\"ide\",\"field\":\"natOp\",\"value\":\"Frete\"}]}");
	}

	@Test
	void cteListIsPaginated() throws Exception {
		enqueueJson(200, "{\"data\":[{\"id\":\"t1\"}],\"pagination\":{\"limit\":1,\"hasMore\":false,\"nextCursor\":null}}");
		Paginated<JsonNode> page = await(arquivix().cte().list("c1", null, 1, null));
		assertThat(page.data()).hasSize(1);
		assertThat(takeRequest().getPath()).isEqualTo("/v1/cte?companyId=c1&limit=1");
	}

	@Test
	void nfeNumberingGapsAndInutilization() throws Exception {
		enqueueJson(200, "{\"data\":[{\"companyId\":\"c1\",\"series\":1,\"start\":5,\"end\":7}]}");
		enqueueJson(202, "{\"data\":{\"id\":\"i1\"}}");
		List<NfeNumberGap> gaps = await(arquivix().invoices().numberGaps("nfe", "c1"));
		assertThat(gaps.get(0).end()).isEqualTo(7L);
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices/number-gaps?type=nfe&companyId=c1");
		await(arquivix().invoices().createInutilization(
				new NfeInutilizationParams("nfe", "c1", 1, 5L, 7L, "numeracao pulada por erro"), "key-2"));
		RecordedRequest req = takeRequest();
		assertThat(req.getHeader("Idempotency-Key")).isEqualTo("key-2");
		assertThat(req.getBody().readUtf8()).contains("\"start\":5").contains("\"type\":\"nfe\"");
	}

	@Test
	void newFiltersGoInTheQuery() throws Exception {
		String page = "{\"data\":[],\"pagination\":{\"limit\":10,\"hasMore\":false,\"nextCursor\":null}}";
		enqueueJson(200, page);
		enqueueJson(200, page);
		enqueueJson(200, page);
		await(arquivix().invoices().list(null, null, null, null, null, null, "nfce", "api", null, null));
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices?type=nfce&origin=api");
		await(arquivix().schedules().list(null, null, "nfe", null, null));
		assertThat(takeRequest().getPath()).isEqualTo("/v1/schedules?type=nfe");
		await(arquivix().webhooks().deliveries().list(null, null, "inv1", null, "nfe.document.authorized", "failed",
				null, null));
		assertThat(takeRequest().getPath())
				.isEqualTo("/v1/webhooks/deliveries?invoice_id=inv1&event_type=nfe.document.authorized&status=failed");
	}

	@Test
	void pdfLayoutAndIgnoreReason() throws Exception {
		server.enqueue(new okhttp3.mockwebserver.MockResponse().setResponseCode(200)
				.setHeader("Content-Type", "application/pdf").setBody("pdf"));
		enqueueJson(200, "{\"data\":{\"id\":\"o1\",\"status\":\"ignored\"}}");
		await(arquivix().invoices().pdf("n1", "80mm"));
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices/n1/pdf?layout=80mm");
		await(arquivix().integrations().operations().ignore("o1", "duplicada"));
		assertThat(takeRequest().getBody().readUtf8()).isEqualTo("{\"reason\":\"duplicada\"}");
	}

	@Test
	void serviceCodeSuggestionIsAPreview() throws Exception {
		enqueueJson(200, "{\"data\":{\"candidatos\":[{\"cTribNac\":\"010101\",\"item_lc116\":\"1.01\","
				+ "\"descricao\":\"Analise\",\"motivo\":\"m\",\"confianca\":\"alta\"}],"
				+ "\"aviso_mei\":{\"ocupacao\":\"x\",\"mensagem\":\"y\",\"fonte\":\"z\"}}}");
		ServiceCodeSuggestion s = await(arquivix().serviceCodes().suggest("desenvolvimento de sistemas", "c1"));
		assertThat(s.candidatos().get(0).cTribNac()).isEqualTo("010101");
		assertThat(s.candidatos().get(0).itemLc116()).isEqualTo("1.01");
		assertThat(s.avisoMei().fonte()).isEqualTo("z");
		assertThat(takeRequest().getPath()).startsWith("/v1/service-codes/suggest?q=desenvolvimento");
	}
}
