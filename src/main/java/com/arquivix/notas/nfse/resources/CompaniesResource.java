package com.arquivix.notas.nfse.resources;

import com.fasterxml.jackson.databind.JsonNode;
import com.arquivix.notas.nfse.types.RevenueSummary;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.Company;
import com.arquivix.notas.nfse.types.CompanyCreateParams;
import com.arquivix.notas.nfse.types.CompanyUpdateParams;
import com.arquivix.notas.nfse.types.Paginated;
import com.arquivix.notas.nfse.types.PaymentReminder;
import com.arquivix.notas.nfse.types.PixKey;
import com.arquivix.notas.nfse.types.SetPaymentReminderParams;
import com.arquivix.notas.nfse.types.SetPixKeyParams;

/** Companies (emitters) operations. */
public final class CompaniesResource {

	private static final String BASE = "/companies";

	private final HttpTransport http;

	public CompaniesResource(HttpTransport http) {
		this.http = http;
	}

	/** Creates a company. */
	public CompletableFuture<Result<Company>> create(CompanyCreateParams params) {
		return http.request(HttpMethod.POST, BASE, params, null, null, UnwrapMode.DATA, Company.class);
	}

	/** Fetches a single company by id. */
	public CompletableFuture<Result<Company>> get(String id) {
		return http.request(
				HttpMethod.GET, BASE + "/" + encode(id), null, null, null, UnwrapMode.DATA, Company.class);
	}

	/** Updates a company; only non-null fields of {@code params} are sent. */
	public CompletableFuture<Result<Company>> update(String id, CompanyUpdateParams params) {
		return http.request(
				HttpMethod.PATCH, BASE + "/" + encode(id), params, null, null, UnwrapMode.DATA, Company.class);
	}

	/** Deletes a company. 204 responses yield {@code Ok(null)}. */
	public CompletableFuture<Result<Void>> remove(String id) {
		return http.request(
				HttpMethod.DELETE, BASE + "/" + encode(id), null, null, null, UnwrapMode.DATA, Void.class);
	}

	/** Lists one page of companies. */
	public CompletableFuture<Result<Paginated<Company>>> list(Integer limit, String cursor) {
		return http.list(BASE, listQuery(limit, cursor), UnwrapMode.DATA, Company.class);
	}

	/**
	 * Walks every page of companies lazily.
	 *
	 * <p><b>Documented exception to the never-throw rule:</b> if fetching a page fails, a
	 * {@code ArquivixApiError} is thrown from the stream.
	 */
	public Stream<Company> iterate(Integer limit, String cursor) {
		return http.iterate(BASE, listQuery(limit, cursor), UnwrapMode.DATA, Company.class);
	}

	static Map<String, Object> listQuery(Integer limit, String cursor) {
		Map<String, Object> query = new LinkedHashMap<>();
		query.put("limit", limit);
		query.put("cursor", cursor);
		return query;
	}

	static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
	}

	/** Revenue of the year against the MEI or Simples Nacional limit; {@code year} {@code null} is the current one. */
	public CompletableFuture<Result<RevenueSummary>> revenueSummary(String id, Integer year) {
		return http.request(HttpMethod.GET, BASE + "/" + encode(id) + "/revenue-summary", null,
				Query.of("year", year), null, UnwrapMode.DATA, RevenueSummary.class);
	}

	/**
	 * Revenue summary of one origin: {@code origem} is {@code todas} (default), {@code arquivix} or {@code externa}
	 * (NFS-e the company issued elsewhere, imported from the national portal). The limit fields always add both.
	 */
	public CompletableFuture<Result<RevenueSummary>> revenueSummary(String id, Integer year, String origem) {
		return http.request(HttpMethod.GET, BASE + "/" + encode(id) + "/revenue-summary", null,
				Query.of("year", year, "origem", origem), null, UnwrapMode.DATA, RevenueSummary.class);
	}

	/** Payment reminder of the company (off by default). */
	public CompletableFuture<Result<PaymentReminder>> getPaymentReminder(String id) {
		return http.request(HttpMethod.GET, BASE + "/" + encode(id) + "/payment-reminder", null, null, null,
				UnwrapMode.DATA, PaymentReminder.class);
	}

	/**
	 * Turns the payment reminder on or off or changes it. Errors {@code 422 ERROR_PAYMENT_REMINDER_DAYS_INVALID} and
	 * {@code ERROR_PAYMENT_REMINDER_REPLY_TO_INVALID}.
	 */
	public CompletableFuture<Result<PaymentReminder>> setPaymentReminder(String id, SetPaymentReminderParams params) {
		return http.request(HttpMethod.PUT, BASE + "/" + encode(id) + "/payment-reminder", params, null, null,
				UnwrapMode.DATA, PaymentReminder.class);
	}

	/** Same with a raw body that keeps {@code null} values ({@code "replyTo": null} goes back to the owner's e-mail). */
	public CompletableFuture<Result<PaymentReminder>> setPaymentReminder(String id, Map<String, Object> body) {
		return http.request(HttpMethod.PUT, BASE + "/" + encode(id) + "/payment-reminder", body, null, null,
				UnwrapMode.DATA, PaymentReminder.class);
	}

	/** Pix key of the company; {@code data} is {@code null} when it has none. */
	public CompletableFuture<Result<PixKey>> getPixKey(String id) {
		return http.request(HttpMethod.GET, BASE + "/" + encode(id) + "/pix-key", null, null, null, UnwrapMode.DATA,
				PixKey.class);
	}

	/**
	 * Saves the key printed on the notes as a static Pix (no automatic reconciliation). A key that is not the CNPJ of
	 * the company needs {@code declaredByOwner = true}.
	 */
	public CompletableFuture<Result<PixKey>> setPixKey(String id, SetPixKeyParams params) {
		return http.request(HttpMethod.PUT, BASE + "/" + encode(id) + "/pix-key", params, null, null, UnwrapMode.DATA,
				PixKey.class);
	}

	/** Removes the Pix key; the notes stop carrying the Pix code. */
	public CompletableFuture<Result<JsonNode>> deletePixKey(String id) {
		return http.request(HttpMethod.DELETE, BASE + "/" + encode(id) + "/pix-key", null, null, null, UnwrapMode.DATA,
				JsonNode.class);
	}

	/** NF-e and NFC-e settings of a company; {@code check} {@code "sefaz"} asks the SEFAZ again. */
	public CompletableFuture<Result<JsonNode>> getNfeSettings(String id, String check) {
		return http.request(HttpMethod.GET, BASE + "/" + encode(id) + "/nfe-settings", null,
				Query.of("check", check), null, UnwrapMode.DATA, JsonNode.class);
	}

	public CompletableFuture<Result<JsonNode>> getNfeSettings(String id) {
		return getNfeSettings(id, null);
	}

	/** Saves the NF-e and NFC-e settings of a company. */
	public CompletableFuture<Result<JsonNode>> updateNfeSettings(String id, Object settings) {
		return http.request(HttpMethod.PUT, BASE + "/" + encode(id) + "/nfe-settings", settings, null, null,
				UnwrapMode.DATA, JsonNode.class);
	}
}
