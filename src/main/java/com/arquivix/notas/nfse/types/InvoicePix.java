package com.arquivix.notas.nfse.types;

/**
 * Static Pix BR Code of what the customer pays according to the authorized NFS-e. {@code copiaECola} and
 * {@code amount} are {@code null} when the company has no key, the note is not authorized, it is already marked
 * paid, or the amount is in doubt; then {@code unavailable} says why.
 */
public record InvoicePix(String invoiceId, String copiaECola, Double amount, Unavailable unavailable) {

	/**
	 * Why a note goes without a Pix. {@code code} is {@code WITHHOLDING_NOT_ALLOWED_FOR_REGIME},
	 * {@code UNKNOWN_REGIME_WITH_WITHHOLDING}, {@code ISS_WITHHELD_WITHOUT_AMOUNT},
	 * {@code ISS_WITHHELD_BY_INTERMEDIARY}, {@code CALCULATION_INCONSISTENT}, {@code NET_DIFFERS_FROM_NFSE} or
	 * {@code AMOUNT_NOT_POSITIVE}; {@code message} is in Portuguese, for the issuer.
	 */
	public record Unavailable(String code, String message) {}
}
