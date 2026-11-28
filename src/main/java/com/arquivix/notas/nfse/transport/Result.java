package com.arquivix.notas.nfse.transport;

import com.arquivix.notas.nfse.error.ArquivixApiError;

/**
 * Result-style outcome of a Arquivix API call. API, network, and timeout failures never throw —
 * they are returned as {@link Err}.
 *
 * <pre>{@code
 * Result<Company> result = arquivix.companies().getAsync("comp_1").join();
 * switch (result) {
 *   case Ok<Company> ok -> System.out.println(ok.data().legalName());
 *   case Err<Company> err -> System.err.println(err.error().code());
 * }
 * }</pre>
 *
 * @param <T> the success payload type
 */
public sealed interface Result<T> permits Result.Ok, Result.Err {

	/** Successful outcome carrying the unwrapped payload ({@code null} for 204/empty responses). */
	record Ok<T>(T data) implements Result<T> {}

	/** Failed outcome carrying the typed {@link ArquivixApiError}. */
	record Err<T>(ArquivixApiError error) implements Result<T> {}

	static <T> Result<T> ok(T data) {
		return new Ok<>(data);
	}

	static <T> Result<T> err(ArquivixApiError error) {
		return new Err<>(error);
	}

	default boolean isOk() {
		return this instanceof Ok;
	}

	default boolean isErr() {
		return this instanceof Err;
	}
}
