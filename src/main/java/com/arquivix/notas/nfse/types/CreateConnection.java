package com.arquivix.notas.nfse.types;

import java.util.Map;

public record CreateConnection(
	String activeFrom,
	String companyId,
	Map<String, String> credentials,
	String environment,
	String provider,
	/** {@code true} issues an invoice per paid sale; in live it answers 409 ERROR_INTEGRATION_ISSUE_ON_PAYMENT_LOCKED. */
	Boolean issueOnPayment) {}
