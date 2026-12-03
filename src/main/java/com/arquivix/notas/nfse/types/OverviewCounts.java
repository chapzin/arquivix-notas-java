package com.arquivix.notas.nfse.types;

public record OverviewCounts(
	Double authorized,
	Double processing,
	Double rejected,
	Double viewed,
	Double paid) {}
