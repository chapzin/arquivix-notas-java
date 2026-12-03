package com.arquivix.notas.nfse.types;

/** Whether the carrier is credentialed to issue CT-e at the SVRS. */
public record CteReadiness(String status, String message, String credential, String checkedAt) {}
