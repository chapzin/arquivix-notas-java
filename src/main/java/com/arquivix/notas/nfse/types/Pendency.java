package com.arquivix.notas.nfse.types;

/** What the Sefin may refuse, in plain Portuguese. A warning only: it never blocks. */
public record Pendency(String campo, String mensagem, String sugestao) {}
