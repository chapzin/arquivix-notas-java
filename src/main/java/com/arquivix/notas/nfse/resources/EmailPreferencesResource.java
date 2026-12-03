package com.arquivix.notas.nfse.resources;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.EmailPreferences;

/** E-mail preferences of the account (today, the monthly DAS-MEI reminder). */
public final class EmailPreferencesResource {

	private final HttpTransport http;

	public EmailPreferencesResource(HttpTransport http) {
		this.http = http;
	}

	public CompletableFuture<Result<EmailPreferences>> get() {
		return http.request(HttpMethod.GET, "/email-preferences", null, null, null, UnwrapMode.DATA,
				EmailPreferences.class);
	}

	public CompletableFuture<Result<EmailPreferences>> update(boolean dasMeiReminder) {
		return http.request(HttpMethod.PUT, "/email-preferences", Map.of("dasMeiReminder", dasMeiReminder), null, null,
				UnwrapMode.DATA, EmailPreferences.class);
	}
}
