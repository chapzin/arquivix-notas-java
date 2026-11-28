package com.arquivix.notas.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import com.arquivix.notas.nfse.TestHarness;
import com.arquivix.notas.nfse.error.ArquivixApiError;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.types.Company;
import com.arquivix.notas.nfse.types.CompanyCreateParams;
import com.arquivix.notas.nfse.types.CompanyUpdateParams;
import com.arquivix.notas.nfse.types.Paginated;

class CompaniesResourceTest extends TestHarness {

	private static final String COMPANY_JSON =
			"{\"id\":\"comp_1\",\"tenantId\":\"t_1\",\"legalName\":\"Acme Ltda\",\"tradeName\":null,"
					+ "\"taxId\":\"52998224725\",\"municipalReg\":null,\"municipalityCode\":\"3170206\","
					+ "\"taxRegime\":\"Simples Nacional\",\"simpleNational\":true,\"specialRegime\":null,"
					+ "\"addressStreet\":\"Rua A\",\"addressNumber\":\"1\",\"addressComplement\":null,"
					+ "\"addressDistrict\":\"Centro\",\"addressCity\":\"Belo Horizonte\",\"addressState\":\"MG\","
					+ "\"addressZip\":\"30000-000\",\"fiscalSchemaVersion\":\"1.00\",\"environment\":\"test\","
					+ "\"status\":\"active\",\"createdAt\":\"2026-10-01T00:00:00Z\","
					+ "\"updatedAt\":\"2026-10-01T00:00:00Z\",\"deletedAt\":null,\"setupGaps\":[]}";

	@Test
	void createPostsToCompaniesPath() throws Exception {
		enqueueJson(200, "{\"data\":" + COMPANY_JSON + "}");

		Result<Company> result =
				arquivix().companies()
						.create(CompanyCreateParams.of("Acme Ltda", "52998224725", "Simples Nacional", "3550308"))
						.get(5, TimeUnit.SECONDS);

		assertThat(((Result.Ok<Company>) result).data().legalName()).isEqualTo("Acme Ltda");
		RecordedRequest request = takeRequest();
		assertThat(request.getMethod()).isEqualTo("POST");
		assertThat(request.getPath()).isEqualTo("/v1/companies");
		assertThat(request.getBody().readUtf8()).contains("\"taxId\":\"52998224725\"");
	}

	@Test
	void getUpdateRemoveUseIdInPath() throws Exception {
		enqueueJson(200, "{\"data\":" + COMPANY_JSON + "}");
		enqueueJson(200, "{\"data\":" + COMPANY_JSON + "}");
		enqueueJson(204, "");

		arquivix().companies().get("comp_1").get(5, TimeUnit.SECONDS);
		arquivix().companies().update("comp_1", new CompanyUpdateParams(null, "New Name", null, null, null, null, null,
						null, null, null))
				.get(5, TimeUnit.SECONDS);
		Result<Void> removed =
				arquivix().companies().remove("comp_1").get(5, TimeUnit.SECONDS);

		assertThat(takeRequest().getPath()).isEqualTo("/v1/companies/comp_1");
		RecordedRequest patch = takeRequest();
		assertThat(patch.getMethod()).isEqualTo("PATCH");
		assertThat(patch.getBody().readUtf8()).isEqualTo("{\"tradeName\":\"New Name\"}");
		RecordedRequest delete = takeRequest();
		assertThat(delete.getMethod()).isEqualTo("DELETE");
		// 204 -> null payload
		assertThat(((Result.Ok<Void>) removed).data()).isNull();
	}

	@Test
	void listDecodesPaginatedCompanies() throws Exception {
		enqueueJson(
				200,
				"{\"data\":[" + COMPANY_JSON + "],\"pagination\":{\"limit\":10,\"hasMore\":false,"
						+ "\"nextCursor\":null}}");

		Result<Paginated<Company>> result =
				arquivix().companies().list(10, null).get(5, TimeUnit.SECONDS);

		Paginated<Company> page = ((Result.Ok<Paginated<Company>>) result).data();
		assertThat(page.data()).hasSize(1);
		assertThat(page.data().get(0).setupGaps()).isEmpty();
		assertThat(takeRequest().getRequestUrl().queryParameter("limit")).isEqualTo("10");
	}

	@Test
	void iterateWalksAllPages() throws Exception {
		enqueueJson(
				200,
				"{\"data\":[" + COMPANY_JSON + "],\"pagination\":{\"limit\":1,\"hasMore\":true,"
						+ "\"nextCursor\":\"cur_2\"}}");
		enqueueJson(
				200,
				"{\"data\":[" + COMPANY_JSON.replace("comp_1", "comp_2") + "],"
						+ "\"pagination\":{\"limit\":1,\"hasMore\":false,\"nextCursor\":null}}");

		List<Company> all = arquivix().companies().iterate(1, null).toList();

		assertThat(all).extracting(Company::id).containsExactly("comp_1", "comp_2");
		takeRequest();
		assertThat(takeRequest().getRequestUrl().queryParameter("cursor")).isEqualTo("cur_2");
	}

	@Test
	void iterateThrowsTypedErrorOnFirstPageFailure() throws Exception {
		enqueueJson(401, "{\"code\":\"ERROR_UNAUTHORIZED\",\"message\":\"bad key\"}");

		assertThatThrownBy(() -> arquivix().companies().iterate(10, null).toList())
				.isInstanceOf(ArquivixApiError.class)
				.extracting(t -> ((ArquivixApiError) t).code())
				.isEqualTo("ERROR_UNAUTHORIZED");
	}

	private com.arquivix.notas.nfse.Arquivix arquivix() {
		return com.arquivix.notas.nfse.Arquivix.builder()
				.apiKey(API_KEY)
				.baseUrl(server.url("/").toString())
				.build();
	}
}
