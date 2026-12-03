package com.arquivix.notas.nfse.types;

/**
 * An NFS-e Arquivix Notas did not issue, imported read only from the national portal. {@code direction} is
 * {@code issued} (the company is the provider) or {@code received} (the company is the taker; {@code notice} says it
 * does not count in the revenue). {@code status} is {@code authorized} or {@code cancelled}. It never uses credits and
 * cannot be cancelled or replaced here ({@code 409 ERROR_EXTERNAL_INVOICE_READ_ONLY}).
 */
public record ExternalInvoice(
		String id,
		String type,
		String source,
		Boolean readOnly,
		String notice,
		String companyId,
		String environment,
		String direction,
		String status,
		String accessKey,
		String nfseNumber,
		String issuedAt,
		String competenceDate,
		Double amount,
		String providerTaxId,
		String providerName,
		String takerTaxId,
		String takerName,
		String serviceCode,
		String serviceDescription,
		String cancelledAt,
		String importedAt) {}
