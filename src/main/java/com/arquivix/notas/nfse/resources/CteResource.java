package com.arquivix.notas.nfse.resources;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import com.arquivix.notas.nfse.transport.DownloadedFile;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.CteCorrection;
import com.arquivix.notas.nfse.types.CteReadiness;
import com.arquivix.notas.nfse.types.Paginated;

/** CT-e (road freight, model 57). Homologação (test) only for now; production is coming soon. */
public final class CteResource {

	private static final String BASE = "/cte";

	private final HttpTransport http;

	public CteResource(HttpTransport http) {
		this.http = http;
	}

	/** Whether the carrier is credentialed at the SVRS. */
	public CompletableFuture<Result<CteReadiness>> readiness(String companyId) {
		return http.request(HttpMethod.GET, BASE + "/readiness", null, Query.of("companyId", companyId), null,
				UnwrapMode.DATA, CteReadiness.class);
	}

	/** Issues a CT-e. Safe to retry with the same {@code idempotencyKey}. */
	public CompletableFuture<Result<JsonNode>> create(Object body, String idempotencyKey) {
		return http.request(HttpMethod.POST, BASE, body, null, idempotencyKey, UnwrapMode.DATA, JsonNode.class);
	}

	/** Lists one page of CT-e. */
	public CompletableFuture<Result<Paginated<JsonNode>>> list(
			String companyId, String status, Integer limit, String cursor) {
		return http.list(BASE, query(companyId, status, limit, cursor), UnwrapMode.NONE, JsonNode.class);
	}

	/** Walks every page of CT-e (throws {@code ArquivixApiError} from the stream when a page fails). */
	public Stream<JsonNode> iterate(String companyId, String status, Integer limit, String cursor) {
		return http.iterate(BASE, query(companyId, status, limit, cursor), UnwrapMode.NONE, JsonNode.class);
	}

	public CompletableFuture<Result<JsonNode>> get(String id) {
		return http.request(HttpMethod.GET, path(id), null, null, null, UnwrapMode.DATA, JsonNode.class);
	}

	/** Sends a rejected CT-e again with a corrected body. */
	public CompletableFuture<Result<JsonNode>> resubmit(String id, Object body) {
		return http.request(HttpMethod.PUT, path(id), body, null, null, UnwrapMode.DATA, JsonNode.class);
	}

	public CompletableFuture<Result<JsonNode>> cancel(String id, String justification) {
		return http.request(HttpMethod.POST, path(id) + "/cancel", Map.of("justification", justification), null,
				null, UnwrapMode.DATA, JsonNode.class);
	}

	/** Correction letter of an authorized CT-e. */
	public CompletableFuture<Result<JsonNode>> correct(String id, List<CteCorrection> corrections) {
		return http.request(HttpMethod.POST, path(id) + "/correction", Map.of("corrections", corrections), null,
				null, UnwrapMode.DATA, JsonNode.class);
	}

	public CompletableFuture<Result<JsonNode>> discard(String id) {
		return http.request(HttpMethod.POST, path(id) + "/discard", null, null, null, UnwrapMode.DATA,
				JsonNode.class);
	}

	/** Asks the SEFAZ again for a CT-e without a final answer. */
	public CompletableFuture<Result<JsonNode>> sync(String id) {
		return http.request(HttpMethod.POST, path(id) + "/sync", null, null, null, UnwrapMode.DATA,
				JsonNode.class);
	}

	public CompletableFuture<Result<List<JsonNode>>> events(String id) {
		return http.requestList(HttpMethod.GET, path(id) + "/events", null, null, JsonNode.class);
	}

	public CompletableFuture<Result<DownloadedFile>> eventXml(String id, String eventId) {
		return http.requestRaw(HttpMethod.GET, path(id) + "/events/" + CompaniesResource.encode(eventId) + "/xml",
				null);
	}

	public CompletableFuture<Result<DownloadedFile>> pdf(String id) {
		return http.requestRaw(HttpMethod.GET, path(id) + "/pdf", null);
	}

	public CompletableFuture<Result<DownloadedFile>> xml(String id) {
		return http.requestRaw(HttpMethod.GET, path(id) + "/xml", null);
	}

	private static Map<String, Object> query(String companyId, String status, Integer limit, String cursor) {
		return Query.of("companyId", companyId, "status", status, "limit", limit, "cursor", cursor);
	}

	private static String path(String id) {
		return BASE + "/" + CompaniesResource.encode(id);
	}
}
