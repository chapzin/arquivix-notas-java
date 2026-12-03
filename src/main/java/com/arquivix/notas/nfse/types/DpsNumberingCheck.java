package com.arquivix.notas.nfse.types;

import java.util.List;

/** What the government already has from the DPS numbering of a company. */
public record DpsNumberingCheck(
		String series,
		Long nextNumber,
		List<Long> usedNumbers,
		Long suggestedNext,
		Boolean moreMayBeUsed,
		String checkedAt) {}
