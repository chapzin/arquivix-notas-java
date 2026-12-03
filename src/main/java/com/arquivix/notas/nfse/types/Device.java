package com.arquivix.notas.nfse.types;

/** A push device of the signed-in person. {@code platform} is {@code android} or {@code ios}; the token is never returned. */
public record Device(String id, String platform, String createdAt, String updatedAt) {}
