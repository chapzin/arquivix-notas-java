package com.arquivix.notas.nfse.resources;

import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.CnpjProfile;

/** CNPJ registry lookup. */
public final class CnpjResource {

	private final HttpTransport http;

	public CnpjResource(HttpTransport http) {
		this.http = http;
	}

	/**
	 * Looks up the registration data of a CNPJ (digits or formatted). Answers {@code ERROR_CNPJ_INVALID} for
	 * a malformed number and {@code ERROR_CNPJ_LOOKUP_UNAVAILABLE} when the registry is down.
	 */
	public CompletableFuture<Result<CnpjProfile>> lookup(String cnpj) {
		return http.request(
				HttpMethod.GET, "/cnpj/" + CompaniesResource.encode(cnpj), null, null, null, UnwrapMode.DATA,
				CnpjProfile.class);
	}
}
