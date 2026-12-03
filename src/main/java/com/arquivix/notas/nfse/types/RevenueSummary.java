package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Revenue of a company in a calendar year against the MEI or Simples Nacional limit. */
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
		@JsonProperty("top_clientes") List<TopCustomer> topClientes,
		@JsonProperty("top_servicos") List<TopService> topServicos) {

	/** A customer among the largest of the year. */
	public record TopCustomer(String nome, Double total) {}

	/** A service among the largest of the year. */
	public record TopService(String codigo, String descricao, Double total) {}
}
