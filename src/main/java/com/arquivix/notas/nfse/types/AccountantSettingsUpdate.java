package com.arquivix.notas.nfse.types;

public record AccountantSettingsUpdate(
	String email,
	String lastSentMonth,
	Boolean testEmailSent) {}
