package com.arquivix.notas.nfse.types;

/** Body of {@code devices().register}: the FCM registration token and {@code android} or {@code ios}. */
public record RegisterDeviceParams(String token, String platform) {}
