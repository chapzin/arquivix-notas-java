package com.arquivix.notas.nfse.types;

public record WebhookTestResult(
	Boolean sent,
	String error,
	Integer statusCode) {}
