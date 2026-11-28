package com.arquivix.notas.nfse.resources;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.CreditBalance;
import com.arquivix.notas.nfse.types.CreditPlan;
import com.arquivix.notas.nfse.types.CreditTransaction;
import com.arquivix.notas.nfse.types.Paginated;
import com.arquivix.notas.nfse.types.PurchasePreview;

/** Credit balance, plans, and history operations. */
public final class CreditsResource {

	private static final String BASE = "/credits";

	private final HttpTransport http;

	public CreditsResource(HttpTransport http) {
		this.http = http;
	}

	/**
	 * Returns the credit balance: {@code balance} is the plan notes left ({@code planRemaining}) plus
	 * the loose notes bought separately ({@code avulsoBalance}).
	 */
	public CompletableFuture<Result<CreditBalance>> balance() {
		return http.request(HttpMethod.GET, BASE, null, null, null, UnwrapMode.DATA, CreditBalance.class);
	}

	/** Lists one page of purchasable credit plans. */
	public CompletableFuture<Result<Paginated<CreditPlan>>> plans(Integer limit, String cursor) {
		return http.list(BASE + "/plans", CompaniesResource.listQuery(limit, cursor), UnwrapMode.NONE,
				CreditPlan.class);
	}

	/** Lists one page of credit ledger transactions. */
	public CompletableFuture<Result<Paginated<CreditTransaction>>> history(Integer limit, String cursor) {
		return http.list(BASE + "/history", CompaniesResource.listQuery(limit, cursor), UnwrapMode.NONE,
				CreditTransaction.class);
	}

	/**
	 * Walks every page of the credit ledger lazily.
	 *
	 * <p><b>Documented exception to the never-throw rule:</b> if fetching a page fails, a
	 * {@code ArquivixApiError} is thrown from the stream.
	 */
	public Stream<CreditTransaction> iterateHistory(Integer limit, String cursor) {
		return http.iterate(BASE + "/history", CompaniesResource.listQuery(limit, cursor),
				UnwrapMode.NONE, CreditTransaction.class);
	}

	/**
	 * Prices a one-off purchase of {@code units} notes (R$ 0,99 each, at least 3, whole numbers).
	 * Buying is done in the dashboard.
	 */
	public CompletableFuture<Result<PurchasePreview>> previewPurchase(int units) {
		return http.request(HttpMethod.GET, BASE + "/purchase/preview", null, Query.of("units", units), null,
				UnwrapMode.DATA, PurchasePreview.class);
	}
}
