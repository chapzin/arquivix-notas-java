package com.arquivix.notas.nfse.types;

/** A range of NF-e or NFC-e numbers skipped in a series. */
public record NfeNumberGap(String companyId, Integer series, Long start, Long end) {}
