package com.arquivix.notas.nfse.types;

public record PurchasePreview(
	Integer totalCents,
	Integer unitPriceCents,
	Integer units) {}
