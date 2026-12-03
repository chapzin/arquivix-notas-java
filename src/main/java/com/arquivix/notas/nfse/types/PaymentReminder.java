package com.arquivix.notas.nfse.types;

/**
 * Payment reminder of a company: the customer of each NFS-e issued after {@code enabledAt} gets at most
 * {@code maxReminders} (2) e-mails with the Pix of the note while it is unpaid. Off by default. {@code replyTo}
 * {@code null} uses the e-mail of the account owner.
 */
public record PaymentReminder(
		Boolean enabled,
		Integer daysAfterIssue,
		Integer maxReminders,
		String replyTo,
		String enabledAt,
		String updatedAt) {}
