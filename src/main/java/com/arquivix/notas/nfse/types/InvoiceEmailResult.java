package com.arquivix.notas.nfse.types;

/** Result of sending an invoice by email. */
public record InvoiceEmailResult(String emailId, String status) {}
