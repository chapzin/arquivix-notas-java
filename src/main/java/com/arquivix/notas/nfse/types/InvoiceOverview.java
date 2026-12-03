package com.arquivix.notas.nfse.types;

import java.util.List;

/**
 * Invoice overview. {@code source} is {@code arquivix}, {@code all} or {@code external}. {@code recentInvoices} holds
 * the 5 newest notes of every type: a whole NFS-e, or a short line of an NF-e/NFC-e or of an NFS-e imported from the
 * national portal (in a short line only {@code id}, {@code companyId}, {@code environment}, {@code status},
 * {@code accessKey}, {@code amount}, {@code authorizedAt} and {@code createdAt} are filled). To tell an imported
 * NFS-e apart, ask with {@code source = "external"} or use {@code externalInvoices()}.
 */
public record InvoiceOverview(
	OverviewCounts counts,
	List<OverviewDay> dailyActivity,
	String from,
	String period,
	List<Invoice> recentInvoices,
	String timezone,
	String to,
	String source) {}
