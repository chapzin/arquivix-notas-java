package com.arquivix.notas.nfse.resources;

import java.util.Map;
import com.arquivix.notas.nfse.types.DpsNumberingCheck;

import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.DpsSequence;
import com.arquivix.notas.nfse.types.SetDpsSequence;

/** DPS numbering of a company. */
public final class DpsSequenceResource {

	private final HttpTransport http;

	public DpsSequenceResource(HttpTransport http) {
		this.http = http;
	}

	/** Returns the DPS numbering of a company. */
	public CompletableFuture<Result<DpsSequence>> get(String companyId) {
		return http.request(HttpMethod.GET, path(companyId), null, null, null, UnwrapMode.DATA, DpsSequence.class);
	}

	/**
	 * Continues the numbering from the last note issued elsewhere: the next note uses {@code
	 * lastNumber + 1}. Answers {@code ERROR_DPS_NUMBER_BELOW_CURRENT} for a number below the current one.
	 */
	public CompletableFuture<Result<DpsSequence>> set(String companyId, SetDpsSequence params) {
		return http.request(HttpMethod.PUT, path(companyId), params, null, null, UnwrapMode.DATA,
				DpsSequence.class);
	}

	/** Same as {@link #set(String, SetDpsSequence)} for a whole number. */
	public CompletableFuture<Result<DpsSequence>> set(String companyId, long lastNumber) {
		return set(companyId, new SetDpsSequence((double) lastNumber));
	}

	private static String path(String companyId) {
		return "/companies/" + CompaniesResource.encode(companyId) + "/dps-sequence";
	}

	/** Asks the government which DPS numbers are already used, from the next one on. */
	public CompletableFuture<Result<DpsNumberingCheck>> check(String companyId) {
		return http.request(HttpMethod.POST, path(companyId) + "/check", null, null, null, UnwrapMode.DATA,
				DpsNumberingCheck.class);
	}

	/** Confirms the numbering after a check; {@code lastNumber} {@code null} keeps the suggested one. */
	public CompletableFuture<Result<DpsSequence>> confirm(String companyId, Long lastNumber) {
		Object body = lastNumber == null ? null : Map.of("lastNumber", lastNumber);
		return http.request(HttpMethod.POST, path(companyId) + "/confirm", body, null, null, UnwrapMode.DATA,
				DpsSequence.class);
	}
}
