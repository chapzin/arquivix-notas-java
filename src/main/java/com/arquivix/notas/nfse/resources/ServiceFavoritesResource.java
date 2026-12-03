package com.arquivix.notas.nfse.resources;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.CreateServiceFavorite;
import com.arquivix.notas.nfse.types.Deleted;
import com.arquivix.notas.nfse.types.ServiceFavorite;

/** Favorite services of a company (a saved service code, description and default amount). */
public final class ServiceFavoritesResource {

	private final HttpTransport http;

	public ServiceFavoritesResource(HttpTransport http) {
		this.http = http;
	}

	/** Lists the favorite services of a company. */
	public CompletableFuture<Result<List<ServiceFavorite>>> list(String companyId) {
		return http.requestList(HttpMethod.GET, base(companyId), null, null, ServiceFavorite.class);
	}

	/** Saves a favorite service. */
	public CompletableFuture<Result<ServiceFavorite>> create(String companyId, CreateServiceFavorite params) {
		return http.request(HttpMethod.POST, base(companyId), params, null, null, UnwrapMode.DATA,
				ServiceFavorite.class);
	}

	/** Removes a favorite service. */
	public CompletableFuture<Result<Deleted>> remove(String companyId, String favoriteId) {
		return http.request(
				HttpMethod.DELETE, base(companyId) + "/" + CompaniesResource.encode(favoriteId), null, null,
				null, UnwrapMode.DATA, Deleted.class);
	}

	private static String base(String companyId) {
		return "/companies/" + CompaniesResource.encode(companyId) + "/service-favorites";
	}

	/** Lists the favorites of one kind: {@code service} or {@code product}. */
	public CompletableFuture<Result<List<ServiceFavorite>>> list(String companyId, String kind) {
		return http.requestList(HttpMethod.GET, base(companyId), null, Query.of("kind", kind), ServiceFavorite.class);
	}
}
