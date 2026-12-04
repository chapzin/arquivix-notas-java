package com.arquivix.notas.nfse.types;

/** An invoice an unmatched payment could be for. */
public record IntegrationPaymentCandidate(
	String invoiceId,
	String nfseNumber,
	Integer amountCents,
	String issuedAt,
	String paidAt) {}
