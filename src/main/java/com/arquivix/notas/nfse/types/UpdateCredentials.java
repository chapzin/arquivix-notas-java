package com.arquivix.notas.nfse.types;

import java.util.Map;

public record UpdateCredentials(
	Map<String, String> credentials) {}
