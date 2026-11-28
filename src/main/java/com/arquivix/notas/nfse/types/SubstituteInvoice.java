package com.arquivix.notas.nfse.types;

public record SubstituteInvoice(
	String description,
	String notes,
	String purchaseOrder,
	SubstituteService service) {}
