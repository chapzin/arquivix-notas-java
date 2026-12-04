package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.List;

/** A payment that marked no invoice as paid, with the invoices it could be for. */
public final class IntegrationUnmatchedPayment {

	@JsonUnwrapped
	private IntegrationOperation operation;

	@JsonProperty("candidates")
	private List<IntegrationPaymentCandidate> candidates = List.of();

	/** The payment; {@code paymentMatch} is {@code ambiguous} or {@code unmatched}. */
	public IntegrationOperation operation() {
		return operation;
	}

	/** Invoices it could be for; empty when none was found. */
	public List<IntegrationPaymentCandidate> candidates() {
		return candidates;
	}
}
