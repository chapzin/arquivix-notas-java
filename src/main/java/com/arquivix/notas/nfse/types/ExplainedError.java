package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The last error of a note in plain Portuguese. {@code acao} is {@code corrigir_campo}, {@code tentar_depois},
 * {@code falar_com_contador}, {@code cadastrar_na_prefeitura} or {@code falar_com_suporte}. {@code tela} is the panel
 * screen where the field is fixed ({@code nota.cliente}, {@code nota.servico}, {@code nota.data}, {@code empresa},
 * {@code empresa.numeracao} or {@code empresa.certificado}; null when there is none) and {@code ondeCorrigir} says
 * where, in plain Portuguese.
 */
public record ExplainedError(
		String codigo,
		@JsonProperty("mensagem_leiga") String mensagemLeiga,
		String campo,
		String tela,
		@JsonProperty("onde_corrigir") String ondeCorrigir,
		String acao,
		Boolean reconhecido,
		@JsonProperty("mensagem_original") String mensagemOriginal) {}
