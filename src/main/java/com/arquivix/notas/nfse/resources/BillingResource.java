package com.arquivix.notas.nfse.resources;

import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.BillingPlanResponse;
import com.arquivix.notas.nfse.types.QuotaStatus;

/** Billing plan and usage operations. */
public final class BillingResource {

	private final HttpTransport http;

	public BillingResource(HttpTransport http) {
		this.http = http;
	}

	/** Returns the current plan, subscription, and usage snapshot. */
	public CompletableFuture<Result<BillingPlanResponse>> plan() {
		return http.request(
				HttpMethod.GET, "/billing/plan", null, null, null, UnwrapMode.DATA, BillingPlanResponse.class);
	}

	/** Returns the current emission quota. */
	public CompletableFuture<Result<QuotaStatus>> usage() {
		return http.request(HttpMethod.GET, "/billing/usage", null, null, null, UnwrapMode.DATA,
				QuotaStatus.class);
	}
}
