package com.arquivix.notas.nfse.types;

/**
 * Static Pix BR Code of the net amount of a note. {@code copiaECola} and {@code amount} are {@code null} when the
 * company has no key, the note is not authorized or it is already marked paid.
 */
public record InvoicePix(String invoiceId, String copiaECola, Double amount) {}
