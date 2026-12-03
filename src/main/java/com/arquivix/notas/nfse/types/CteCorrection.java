package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonInclude;

/** One field changed by a CT-e correction letter. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CteCorrection(String group, String field, String value, Integer item) {

	public static CteCorrection of(String group, String field, String value) {
		return new CteCorrection(group, field, value, null);
	}
}
