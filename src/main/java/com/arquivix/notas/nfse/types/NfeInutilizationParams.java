package com.arquivix.notas.nfse.types;

/** Body of an NF-e or NFC-e number inutilization ({@code type} is {@code nfe} or {@code nfce}). */
public record NfeInutilizationParams(
		String type, String companyId, Integer series, Long start, Long end, String justification) {}
