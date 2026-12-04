package com.arquivix.notas.nfse.types;

import java.util.List;

public record ServiceTaxProfile(
	String catalogVersion,
	String classCode,
	String classificationSource,
	String companyId,
	String createdAt,
	String cst,
	String effectiveFrom,
	String effectiveUntil,
	String id,
	String incidenceMunicipalityCode,
	String issRate,
	String issTaxation,
	Boolean issWithholdingDefault,
	String municipalServiceCode,
	String name,
	String nbsCode,
	String operationIndicator,
	String operationNature,
	List<String> regimeApplicability,
	String reviewStatus,
	String serviceCode,
	String tenantId,
	String withholdingPolicy,
	WithholdingRates withholdingRates,
	/** Simples Nacional Anexo IV only: {@code NONE}, {@code LABOR_ASSIGNMENT} or {@code CONTRACT_WORK} (11% INSS). */
	String inssWithholding,
	/** Inciso of IN RFB 2.110/2022, art. 111 ({@code ART111_I..VI}) or 112 ({@code ART112_I..XXIV}), or null. */
	String inssWithholdingService,
	/** Waiver of IN RFB 2.110/2022, art. 115: {@code NONE}, {@code ART115_II} or {@code ART115_III}. */
	String inssWithholdingWaiver) {}
