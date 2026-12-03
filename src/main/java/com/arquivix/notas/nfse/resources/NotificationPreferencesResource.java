package com.arquivix.notas.nfse.resources;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.NotificationPreferences;

/**
 * Push preferences of the signed-in person. Needs a person's session: an API key answers {@code 403 ERROR_USER_REQUIRED}.
 */
public final class NotificationPreferencesResource {

	private static final String PATH = "/notification-preferences";

	private final HttpTransport http;

	public NotificationPreferencesResource(HttpTransport http) {
		this.http = http;
	}

	public CompletableFuture<Result<NotificationPreferences>> get() {
		return http.request(HttpMethod.GET, PATH, null, null, null, UnwrapMode.DATA, NotificationPreferences.class);
	}

	/** Changes the push notices given; {@code null} fields stay as they are. */
	public CompletableFuture<Result<NotificationPreferences>> update(NotificationPreferences.Push push) {
		return http.request(HttpMethod.PUT, PATH, Map.of("push", push), null, null, UnwrapMode.DATA,
				NotificationPreferences.class);
	}
}
