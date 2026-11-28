package com.arquivix.notas.nfse.types;

public record IntegrationOperationRetry(
	String lastError,
	String operationId,
	String state) {}
