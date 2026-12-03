package com.arquivix.notas.nfse.resources;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.ExternalInvoice;
import com.arquivix.notas.nfse.types.Paginated;

/**
 * NFS-e imported read only from the national portal: those the company issued outside Arquivix Notas
 * ({@code direction} {@code issued}) and those it received as taker ({@code received}).
 */
public final class ExternalInvoicesResource {

	private static final String BASE = "/external-invoices";

	private final HttpTransport http;

	public ExternalInvoicesResource(HttpTransport http) {
		this.http = http;
	}

	/** One page, newest first. Every filter may be {@code null}. */
	public CompletableFuture<Result<Paginated<ExternalInvoice>>> list(
			String companyId, String direction, Integer year, Integer limit, String cursor) {
		return http.list(BASE, query(companyId, direction, year, limit, cursor), UnwrapMode.NONE,
				ExternalInvoice.class);
	}

	/**
	 * Walks every page lazily. <b>Documented exception to the never-throw rule:</b> a failed page throws
	 * {@code ArquivixApiError} from the stream.
	 */
	public Stream<ExternalInvoice> iterate(String companyId, String direction, Integer year, Integer limit) {
		return http.iterate(BASE, query(companyId, direction, year, limit, null), UnwrapMode.NONE,
				ExternalInvoice.class);
	}

	public CompletableFuture<Result<ExternalInvoice>> get(String id) {
		return http.request(HttpMethod.GET, BASE + "/" + CompaniesResource.encode(id), null, null, null,
				UnwrapMode.DATA, ExternalInvoice.class);
	}

	private static java.util.Map<String, Object> query(
			String companyId, String direction, Integer year, Integer limit, String cursor) {
		return Query.of("company_id", companyId, "direction", direction, "year", year, "limit", limit, "cursor", cursor);
	}
}
