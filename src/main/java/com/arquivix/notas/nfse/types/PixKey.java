package com.arquivix.notas.nfse.types;

/**
 * Pix key of a company. {@code type} is {@code cpf}, {@code cnpj}, {@code email}, {@code phone} or {@code random}; a
 * CPF and a phone come masked. {@code warning} (Portuguese) is set when the key is not the CNPJ of the company. The
 * Pix is static: there is no automatic reconciliation.
 */
public record PixKey(
		String type,
		String key,
		Boolean declaredByOwner,
		Boolean matchesCompanyTaxId,
		String warning,
		String updatedAt) {}
