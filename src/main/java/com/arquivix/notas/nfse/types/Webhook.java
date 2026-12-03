package com.arquivix.notas.nfse.types;

import java.util.List;

/** A webhook configuration. {@code environment} is {@code test} or {@code live}: it only receives that key's events. */
public record Webhook(
		String id,
		String url,
		List<String> events,
		Boolean active,
		String environment,
		String createdAt,
		String updatedAt) {

	/**
	 * The events a webhook can subscribe to. {@code webhook.test} is only sent by {@code
	 * webhooks().test()} and cannot be subscribed.
	 */
	public static final List<String> WEBHOOK_EVENTS =
			List.of(
					"nfse.invoice.authorized",
					"nfse.invoice.rejected",
					"nfse.invoice.failed",
					"nfse.invoice.reconciliation_required",
					"nfse.invoice.manual_review",
					"nfse.invoice.documents_ready",
					"nfse.invoice.email_sent",
					"nfse.invoice.email_failed",
					"nfse.invoice.fiscal_discrepancy",
					"nfse.invoice.cancelled",
					"nfse.invoice.cancellation_rejected",
					"nfse.invoice.taker_rejected",
					"nfe.document.authorized",
					"nfe.document.rejected",
					"nfe.document.denied",
					"nfe.document.failed",
					"nfe.document.reconciliation_required",
					"nfe.document.manual_review",
					"nfe.document.documents_ready",
					"nfe.document.email_sent",
					"nfe.document.email_failed",
					"nfe.document.cancelled",
					"nfe.document.cancellation_rejected",
					"nfe.document.corrected",
					"nfe.inutilization.completed",
					"nfe.inutilization.rejected",
					"nfce.document.authorized",
					"nfce.document.rejected",
					"nfce.document.denied",
					"nfce.document.failed",
					"nfce.document.reconciliation_required",
					"nfce.document.manual_review",
					"nfce.document.documents_ready",
					"nfce.document.email_sent",
					"nfce.document.email_failed",
					"nfce.document.cancelled",
					"nfce.document.cancellation_rejected",
					"nfce.inutilization.completed",
					"nfce.inutilization.rejected",
					"nfce.contingency.deadline_near",
					"nfe.contingency.entered",
					"nfe.contingency.exited",
					"cte.document.authorized",
					"cte.document.rejected",
					"cte.document.denied",
					"cte.document.reconciliation_required",
					"cte.document.manual_review",
					"cte.document.cancelled",
					"cte.document.cancellation_rejected",
					"cte.document.corrected",
					"nfse.invoice.viewed");
}
