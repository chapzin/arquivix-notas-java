package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** National service codes suggested for a description (preview). */
public record ServiceCodeSuggestion(
		List<Candidate> candidatos, @JsonProperty("aviso_mei") MeiWarning avisoMei) {

	/** A suggested code; {@code confianca} is {@code alta}, {@code media} or {@code baixa}. */
	public record Candidate(
			@JsonProperty("cTribNac") String cTribNac,
			@JsonProperty("item_lc116") String itemLc116,
			String descricao,
			String motivo,
			String confianca) {}

	/** Warning when the activity is not allowed for a MEI. */
	public record MeiWarning(String ocupacao, String mensagem, String fonte) {}
}
