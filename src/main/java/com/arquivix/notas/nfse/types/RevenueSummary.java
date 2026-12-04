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
 *
 * <p>{@code origem} ({@code todas}, {@code arquivix} or {@code externa}) filters {@code faturadoAno}, {@code porMes}
 * and the tops; {@code faturadoPorOrigem} has the total of each origin, and the limit fields always add both. {@code limiteBase} is
 * {@code producao}: the limit fields count only production notes (in the test environment they come from the
 * production company with the same CNPJ).
 *
 * <p>{@code proximoDas} is the next DAS-MEI of a MEI; null for any other regime.
 */
public record RevenueSummary(
		@JsonProperty("company_id") String companyId,
		Integer year,
		String regime,
		String origem,
		@JsonProperty("faturado_ano") Double faturadoAno,
		@JsonProperty("faturado_por_origem") ByOrigin faturadoPorOrigem,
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
		@JsonProperty("top_servicos") List<TopService> topServicos,
		@JsonProperty("limite_base") String limiteBase,
		@JsonProperty("proximo_das") NextDas proximoDas) {

	/** Year total of each origin: issued in Arquivix Notas and imported from the national portal. */
	public record ByOrigin(Double arquivix, Double externa) {}

	/**
	 * The next DAS-MEI, seen from today (Brasília time).
	 *
	 * @param vencimento due date, YYYY-MM-DD: day 20, or the next business day when the 20th falls on a Saturday,
	 *     Sunday or national holiday
	 * @param competencia the month this DAS pays, YYYY-MM
	 * @param adiadoPor why the due date left the 20th ({@code sábado}, {@code domingo} or {@code feriado nacional});
	 *     null when it did not
	 */
	public record NextDas(String vencimento, String competencia, @JsonProperty("adiado_por") String adiadoPor) {}

	/** A customer among the largest of the year. */
	public record TopCustomer(String nome, Double total) {}

	/** A service among the largest of the year. */
	public record TopService(String codigo, String descricao, Double total) {}
}
