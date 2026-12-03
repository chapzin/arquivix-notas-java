package com.arquivix.notas.nfse.resources;

import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.ServiceCodeSuggestion;

/** National service code (cTribNac) suggestions for a description in everyday words. */
public final class ServiceCodesResource {

	private final HttpTransport http;

	public ServiceCodesResource(HttpTransport http) {
		this.http = http;
	}

	/** Suggests national service codes for a description; {@code companyId} may be {@code null}. */
	public CompletableFuture<Result<ServiceCodeSuggestion>> suggest(String q, String companyId) {
		return http.request(HttpMethod.GET, "/service-codes/suggest", null, Query.of("q", q, "company_id", companyId),
				null, UnwrapMode.DATA, ServiceCodeSuggestion.class);
	}
}
