package com.arquivix.notas.nfse.types;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Body of {@code companies().setPaymentReminder}. {@code null} fields are not sent; {@code daysAfterIssue} goes from
 * 1 to 30. To send {@code "replyTo": null} (back to the owner's e-mail), use the {@code Map} overload.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SetPaymentReminderParams(Boolean enabled, Integer daysAfterIssue, String replyTo) {}
