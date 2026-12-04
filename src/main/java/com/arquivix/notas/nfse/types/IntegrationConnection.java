package com.arquivix.notas.nfse.types;

import java.util.Map;

public record IntegrationConnection(
	String activeFrom,
	String companyId,
	String createdAt,
	String environment,
	String externalAccountId,
	String id,
	String provider,
	String state,
	String webhookUrl,
	/** {@code true}: each paid sale issues an invoice; {@code false}: a payment marks the issued invoice as paid. */
	Boolean issueOnPayment,
	/** Last 4 characters of each secret you gave, by field; null when shorter than 12. Never the whole secret. */
	Map<String, String> credentialHints) {}
