package com.arquivix.notas.nfse.resources;

import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.PortalStatus;

/** Status of the national NFS-e portal. */
public final class FiscalPortalResource {

	private final HttpTransport http;

	public FiscalPortalResource(HttpTransport http) {
		this.http = http;
	}

	/** Whether the national portal is answering for this environment. */
	public CompletableFuture<Result<PortalStatus>> status() {
		return http.request(HttpMethod.GET, "/fiscal-portal/status", null, null, null, UnwrapMode.DATA,
				PortalStatus.class);
	}
}
