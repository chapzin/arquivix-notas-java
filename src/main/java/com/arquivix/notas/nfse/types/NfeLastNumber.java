package com.arquivix.notas.nfse.types;

/** Last NF-e or NFC-e number used in a series. */
public record NfeLastNumber(String companyId, Integer series, Long lastNumber) {}
