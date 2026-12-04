package com.arquivix.notas.nfse.types;

import java.util.Map;

public record Invoice(
	String accessKey,
	Double amount,
	String authorizedAt,
	String cancellationDescription,
	String cancellationReason,
	String cancellationRequestedAt,
	String cancelledAt,
	String companyId,
	String competenceDate,
	String createdAt,
	String currency,
	CustomerSnapshot customerSnapshot,
	Double deduction,
	Double discount,
	String documentsReadyAt,
	String documentsStatus,
	String dpsId,
	Long dpsNumber,
	String dpsSeries,
	EmailSnapshot emailSnapshot,
	String emailStatus,
	String environment,
	ExplainedError explainedError,
	String externalId,
	String fiscalProvider,
	String fiscalSchemaVersion,
	String id,
	String idempotencyKey,
	String issuedAt,
	String lastEmailSentAt,
	String lastEmailStatus,
	String lastErrorCode,
	String lastErrorMessage,
	String lastErrorProvider,
	Long nfseNumber,
	String paidAt,
	/** When the customer should pay (YYYY-MM-DD), set with {@code invoices().setPaymentTerms}, or null. */
	String paymentDueDate,
	/** The reminder of this note: true or false overrides the company setting, null follows it. */
	Boolean paymentReminder,
	String portalFlag,
	String scheduledFor,
	ServiceSnapshot serviceSnapshot,
	String stage,
	String status,
	String substitutesInvoiceId,
	String substitutionDescription,
	Map<String, Object> taxSnapshot,
	String tenantId,
	String updatedAt,
	String viewedAt) {

	/**
	 * Whether the e-mail to the customer was requested.
	 */
	public record EmailSnapshot(
		Boolean send) {}
}
