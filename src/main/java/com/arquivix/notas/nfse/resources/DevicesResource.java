package com.arquivix.notas.nfse.resources;

import java.util.concurrent.CompletableFuture;
import com.arquivix.notas.nfse.transport.HttpMethod;
import com.arquivix.notas.nfse.transport.HttpTransport;
import com.arquivix.notas.nfse.transport.Result;
import com.arquivix.notas.nfse.transport.UnwrapMode;
import com.arquivix.notas.nfse.types.Deleted;
import com.arquivix.notas.nfse.types.Device;
import com.arquivix.notas.nfse.types.RegisterDeviceParams;

/** Push devices of the signed-in person. Needs a person's session: an API key answers {@code 403 ERROR_USER_REQUIRED}. */
public final class DevicesResource {

	private final HttpTransport http;

	public DevicesResource(HttpTransport http) {
		this.http = http;
	}

	/** Registers the FCM token of a phone. */
	public CompletableFuture<Result<Device>> register(RegisterDeviceParams params) {
		return http.request(HttpMethod.POST, "/devices", params, null, null, UnwrapMode.DATA, Device.class);
	}

	/** Forgets a device; an unknown id answers {@code 404 ERROR_DEVICE_NOT_FOUND}. */
	public CompletableFuture<Result<Deleted>> delete(String id) {
		return http.request(HttpMethod.DELETE, "/devices/" + CompaniesResource.encode(id), null, null, null,
				UnwrapMode.DATA, Deleted.class);
	}
}
