package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Revenue of a company in a calendar year against the MEI or Simples Nacional limit.
 *
 * <p>{@code excesso} is {@code "ate_20"} or {@code "acima_20"} when a MEI went above its limit (LC 123/2006,
 * art. 18-A, §7º); {@code excessoEfeito} says in Portuguese what that means, with the provision;
 * {@code avisoAnoAnterior} warns that the previous year went above its own limit. All three are null outside the
 * MEI.
 */
public record RevenueSummary(
		@JsonProperty("company_id") String companyId,
		Integer year,
		String regime,
		@JsonProperty("faturado_ano") Double faturadoAno,
		@JsonProperty("por_mes") List<Double> porMes,
		@JsonProperty("limite_vigente") Double limiteVigente,
		@JsonProperty("limite_regra") String limiteRegra,
		@JsonProperty("percentual_usado") Double percentualUsado,
		@JsonProperty("projecao_ano") Double projecaoAno,
		String faixa,
		String excesso,
		@JsonProperty("excesso_efeito") String excessoEfeito,
		@JsonProperty("aviso_ano_anterior") String avisoAnoAnterior,
		@JsonProperty("top_clientes") List<TopCustomer> topClientes,
		@JsonProperty("top_servicos") List<TopService> topServicos) {

	/** A customer among the largest of the year. */
	public record TopCustomer(String nome, Double total) {}

	/** A service among the largest of the year. */
	public record TopService(String codigo, String descricao, Double total) {}
}
