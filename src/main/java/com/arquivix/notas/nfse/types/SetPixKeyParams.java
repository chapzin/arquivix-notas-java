package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Body of {@code companies().setPixKey}. {@code declaredByOwner} must be {@code true} when the key is not the CNPJ of
 * the company; {@code null} leaves it out.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SetPixKeyParams(String type, String key, Boolean declaredByOwner) {}
