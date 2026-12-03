package com.arquivix.notas.nfse.types;

/** Whether a procurador certificate can sign for the company. */
public record ProcuradorCertificate(Boolean available, String taxId, Boolean companyProxy) {}
