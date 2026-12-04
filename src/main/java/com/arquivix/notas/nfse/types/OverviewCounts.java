package com.arquivix.notas.nfse.types;

public record OverviewCounts(
	Double authorized,
	Double processing,
	Double rejected,
	Double viewed,
	Double paid,
	/** Authorized NFS-e not marked paid yet (list them with {@code payment} {@code receivable}). */
	Double receivable) {}
