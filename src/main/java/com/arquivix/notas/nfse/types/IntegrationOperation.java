package com.arquivix.notas.nfse.types;

public record IntegrationOperation(
	Integer amountCents,
	String blockReason,
	String commercialState,
	String createdAt,
	String currency,
	Customer customer,
	String fiscalStatus,
	String id,
	String invoiceId,
	String operationKey,
	String paidAt,
	String updatedAt,
	/** {@code matched}, {@code already_paid}, {@code ambiguous}, {@code unmatched}, {@code undone} (open string); null for a sale that issues. */
	String paymentMatch,
	/** The invoice this payment marked as paid. */
	String paidInvoiceId) {

	public record Customer(
		String email,
		String name,
		String taxId,
		Boolean taxIdMasked) {}
}
