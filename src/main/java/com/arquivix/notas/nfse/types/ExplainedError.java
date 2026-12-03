package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The last error of a note in plain Portuguese. {@code acao} is {@code corrigir_campo}, {@code tentar_depois},
 * {@code falar_com_contador} or {@code cadastrar_na_prefeitura}.
 */
public record ExplainedError(
		String codigo,
		@JsonProperty("mensagem_leiga") String mensagemLeiga,
		String campo,
		String acao,
		Boolean reconhecido,
		@JsonProperty("mensagem_original") String mensagemOriginal) {}
