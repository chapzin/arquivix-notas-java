package com.arquivix.notas.nfse.types;

public record InvoiceService(
	String code,
	String description,
	ServiceFiscal fiscal,
	String municipalityCode,
	String serviceProfileId) {}
