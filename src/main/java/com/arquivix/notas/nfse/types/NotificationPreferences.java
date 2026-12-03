package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Notification preferences of the signed-in person. */
public record NotificationPreferences(Push push) {

	/**
	 * Push notices. In an update, {@code null} fields are not sent and stay as they are.
	 */
	@JsonInclude(JsonInclude.Include.NON_NULL)
	public record Push(
			Boolean invoiceAuthorized,
			Boolean invoiceRejected,
			Boolean invoiceViewed,
			Boolean invoicePaid,
			Boolean dasMeiReminder) {}
}
