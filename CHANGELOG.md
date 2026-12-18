# Changelog

## Unreleased

### Docs

- README (en/pt-BR), AI agents (MCP) section: 24 tools now return a preview with `confirmation_token` first; `schedule_update`, `schedule_cancel`, `nfe_correct` and `nfe_settings_update` joined the list. Another token or changed arguments return `CONFIRMATION_INVALID`. Third-party text in MCP results is listed in `_meta["arquivix/untrusted_fields"]`; treat it as data. MCP-only change: REST contract and SDK code unchanged.
- README (en/pt-BR): "First invoice in 5 steps" block for MCP agents. Call `company_fiscal_status` first and follow its new `next_step` (`{ code, message, tools }`, `null` only when nothing is pending; codes `company_blocked`, `company_setup_incomplete`, `certificate_missing`, `certificate_expired`, `invoice_in_review`, `service_code_missing`, `ready_first_invoice`; not in `company_list`/`company_get`; NFS-e only). Also fixes a missing comma in the confirmation paragraph.

## 0.9.0 (2026-12-17)

REST contract unchanged (0.8.0, 150 operations).

### Added

- Webhook signature with timestamp, `ArquivixWebhooks.verifySignatureV1(rawBody, timestamp, signature, secret)` and the overload with `Instant now` and `Duration tolerance`; `DEFAULT_TOLERANCE`. The verifier checks `X-Arquivix-Timestamp` and `X-Arquivix-Signature-V1: v1=<hex>`, the HMAC-SHA256 of `<timestamp>.<raw body>`. It rejects a timestamp more than 5 minutes (300 s, adjustable) away from the clock in either direction, a header outside `v1=` + 64 lowercase hex, and compares in constant time. Tested with the shared vector (`whsec_test_123`, timestamp `1797528000`).

### Deprecated

- `ArquivixWebhooks.verifySignature` (`@Deprecated(since = "0.9.0", forRemoval = true)`): `X-Arquivix-Signature: sha256=<hex>` signs the body only, with no timestamp, so it does not stop replays. The API keeps sending it until 2027-06-30; move to the v1 verifier.

### Docs

- README (en and pt-BR): the AI agents (MCP) section now covers the three ways to connect: sign in with the account (OAuth), the API key in the `Authorization: Bearer` or `X-API-Key` header (never in the URL; start with the test key) and the local program `npx -y arquivix-notas-mcp`. Server name `arquivix`; config for each assistant at <https://notas.arquivix.com/en/connect>.
- README (en and pt-BR): the AI agents (MCP) section now says the agent confirms an action with `confirm: true` plus the `confirmation_token` from the preview, after the person's yes (MCP server change of 2026-12-17; REST contract 0.8.0 and types unchanged).
- README (en and pt-BR): the webhook verification example uses the v1 verifier; the pt-BR README gains that section.

## 0.8.0 (2026-12-04)

Follows the public API contract of `spec/openapi.json` (150 operations; `info.version` 0.8.0). Every change is additive on the wire.

### Added

- `integrations().connections().update(id, boolean issueOnPayment)` (`PATCH /integrations/connections/{id}`): `false` (the default for a new connection) marks as paid the authorized NFS-e already issued and never issues; `true` issues an invoice per paid sale. Turning it on in live answers `409 ERROR_INTEGRATION_ISSUE_ON_PAYMENT_LOCKED` (Test only for now, Production coming soon).
- `IntegrationConnection.issueOnPayment()` and `.credentialHints()` (last 4 characters of each secret you gave, null when shorter than 12; a secret is never returned whole).
- `IntegrationOperation.paymentMatch()` (`matched`, `already_paid`, `ambiguous`, `unmatched`, `undone` or null; an open string) and `.paidInvoiceId()`.
- `integrations().payments().listUnmatched(environment, limit)` (`GET /integrations/payments/unmatched`): payments that marked no invoice, typed `IntegrationUnmatchedPayment` (`operation()` and `candidates()`, `IntegrationPaymentCandidate`).
- `integrations().operations().matchPayment(id, invoiceId)` (`POST /integrations/operations/{id}/match`). Errors `409 ERROR_PAYMENT_NOT_PENDING`, `ERROR_PAYMENT_INVOICE_INVALID`, `ERROR_PAYMENT_INVOICE_ALREADY_PAID`; `resolve` and `completeCustomer` of a payment answer `409 ERROR_OPERATION_IS_PAYMENT`.

### Changed

- The records `IntegrationConnection` (`issueOnPayment`, `credentialHints`), `IntegrationOperation` (`paymentMatch`, `paidInvoiceId`) and `CreateConnection` (`issueOnPayment`) gained components at the end. Code that calls their canonical constructor (usually tests and fakes) must pass the new arguments (`null` is fine). Reading them from the API is unchanged.
- The vendored contract follows the API contract 0.8.0.

## 0.7.0 (2026-12-04)

Follows the public API contract of `spec/openapi.json` (147 operations; `info.version` 0.7.0). Every change is additive.

### Added

- Due date and reminder per NFS-e: `invoices().setPaymentTerms(id, String dueDate, Boolean reminder)` (`PUT /invoices/{id}/payment-terms`, body `{dueDate, reminder}`, both required and nullable: null removes the date or follows the company reminder). Errors `409 ERROR_INVOICE_NOT_PAYABLE` and `422 ERROR_PAYMENT_DUE_DATE_INVALID`.
- `Invoice.paymentDueDate` and `Invoice.paymentReminder`.
- `invoices().list(...)` and `iterate(...)` overloads with `payment` (`receivable`, `viewed`, `paid`); `OverviewCounts.receivable`.
- `InvoicePix.unavailable` (`InvoicePix.Unavailable(code, message)`): why a note goes without a Pix when the amount is in doubt.
- `ServiceTaxProfile` carries the INSS withholding of the Simples Nacional Anexo IV (`inssWithholding`, `inssWithholdingService`, `inssWithholdingWaiver`).
- `RevenueSummary.proximoDas()` (`RevenueSummary.NextDas`): the next DAS-MEI of a MEI (`vencimento` YYYY-MM-DD, `competencia` YYYY-MM, `adiadoPor` `sábado` | `domingo` | `feriado nacional` | null). Null outside the MEI. The record gains a component at the end, after `limiteBase`.

### Breaking

- `RevenueSummary` gained the component `proximoDas` (type `RevenueSummary.NextDas`) at the end, after `limiteBase`. Code that calls the canonical constructor with every argument (usually tests and fakes) must now pass one more argument: the `NextDas` or `null`. Reading the record from the API and its accessors are unchanged.

### Changed

- The vendored contract follows the API again (`info.version` 0.7.0, 147 operations): `MunicipalityAgreement` status may be `no_national_issuer` (the municipality is not set up for the national issuers, E0039), and the descriptions of the calculation `pendencias` and of the agreement status were updated. The SDK keeps any status it does not know yet as it came. The contract notes `CHANGELOG.md` and `README.md` now sit next to the contract in `src/test/resources/`.

## Unreleased

### Docs

- README: "AI agents (MCP)" section with the one-line connection for Claude Code and Cursor, a sample prompt and the link to the prompt recipes.

## 0.6.0 (2026-12-03)

Follows the public API contract of `src/test/resources/openapi.json` (146 operations; `info.version` 0.6.0).

### Added

- Payment reminder: `companies().getPaymentReminder|setPaymentReminder` (`/companies/{id}/payment-reminder`), `PaymentReminder`, `SetPaymentReminderParams` (`enabled`, `daysAfterIssue` 1–30, `replyTo`) and a `Map` overload to send `"replyTo": null`. Errors `422 ERROR_PAYMENT_REMINDER_DAYS_INVALID` and `ERROR_PAYMENT_REMINDER_REPLY_TO_INVALID`.
- Push devices and preferences of a signed-in person: `devices().register|delete` (`404 ERROR_DEVICE_NOT_FOUND`) and `notificationPreferences().get|update`. An API key answers `403 ERROR_USER_REQUIRED`.
- NFS-e imported read only from the national portal: `externalInvoices().list|iterate|get` (`company_id`, `direction`, `year`), `ExternalInvoice`. Cancelling or replacing one answers `409 ERROR_EXTERNAL_INVOICE_READ_ONLY`.
- `invoices().overview(period, source)` and `InvoiceOverview.source`; `companies().revenueSummary(id, year, origem)`, `RevenueSummary.origem`, `faturadoPorOrigem` and `limiteBase` (`producao`: the limit fields count only production notes).
- `ExplainedError.tela` (the panel screen where the field is fixed) and `ondeCorrigir`; `acao` may be `falar_com_suporte`.

### Changed

- `InvoiceOverview` and `RevenueSummary` records gained components (`source`; `origem`, `faturadoPorOrigem`, `limiteBase`), and so did `ExplainedError` (`tela`, `ondeCorrigir`): code that calls their constructors needs the new arguments.

## 0.5.0 (2026-12-03)

Follows the public API contract of `spec/openapi.json` (138 operations, 51 webhook events; `info.version` 0.5.0).

### Added

- Revenue summary: `excesso` (`ate_20`, `acima_20` or null), `excesso_efeito` and `aviso_ano_anterior` (Portuguese text or null) for a MEI above the limit (LC 123/2006, art. 18-A, §7º); all three are null outside the MEI.
- Pix, static by the company key, with no automatic reconciliation (a note is marked paid by hand): `companies().getPixKey|setPixKey|deletePixKey` (`/companies/{id}/pix-key`), `invoices().pix|markPaid|unmarkPaid` (`GET /invoices/{id}/pix`, `POST` and `DELETE /invoices/{id}/paid`).
- E-mail preferences (`GET`/`PUT /email-preferences`, `dasMeiReminder`): `emailPreferences().get|update`.
- Invoice fields: `Invoice.explainedError|paidAt|viewedAt`, `OverviewCounts.viewed|paid`, `InvoiceCalculation.pendencias`.
- Webhook event `nfse.invoice.viewed`.

### Changed

- `serviceCodes().suggest` is part of the contract now; it is no longer a preview.

## 0.4.0

Follows the API contract 0.4.0 (129 operations, `openapi.json`).

### Added

- `companies().revenueSummary(id, year)` (`companies_revenueSummary`): revenue of the year against the MEI or Simples Nacional limit, typed as `RevenueSummary`.
- NF-e and NFC-e (homologação): `companies().getNfeSettings/updateNfeSettings`, `invoices().createNfe`, `validate`, `getByExternalId`, `resubmit`, `correct`, `discard`, `sync`, `eventXml`, `pdf(id, layout)`, `numbering`, `numberGaps`, `createInutilization`, `listInutilizations`, `inutilizationXml`.
- CT-e (homologação): `cte()` with readiness, create, list, iterate, get, resubmit, cancel, correct, discard, sync, events, eventXml, pdf and xml.
- `certificates().procurador`, `dpsSequence().check/confirm`, `integrations().operations().listPending/get/ignore/resolve`.
- New filters: `invoices().list(..., type, origin, ...)`, `schedules().list(..., type, ...)`, `schedules().listRuns(id, type, ...)`, `serviceFavorites().list(companyId, kind)`, `webhooks().deliveries().list(..., invoiceId, documentId, eventType, status, ...)`.
- `Webhook.WEBHOOK_EVENTS` has the 50 events of the contract.
- Preview: `serviceCodes().suggest(q, companyId)` (`GET /service-codes/suggest`), outside the coverage table until it enters the published contract.

### Notes

- NF-e and CT-e documents are returned as `JsonNode`; the small schemas are typed records.

## 0.3.0

Follows the API contract 0.3.0 (94 operations, `openapi.json`).

### Breaking

- `invoices().create(...)` returns `Result<InvoiceCreateResult>`: `SCHEDULE` and the new `RECURRING` answer with a schedule, not an invoice (`isSchedule()`, `schedule()`, `invoice()`).
- Plan slugs are now `free`, `solo`, `equipe`, `empresa`, `escala`; `developer`, `growth`, `scale` and `volume` are gone. Treat the slug as an open string.
- `CreditBalance`: `overageUnits`, `overageAmountCents` and `tenantId` removed; `planRemaining` and `avulsoBalance` added; `balance` and the amounts are integers.
- `BillingPlanResponse`: `usage.overage_units` and `usage.overage_amount_cents` removed; `usage.avulso_balance`, `subscription.stripe_portal_available`, `stripe_subscription` and `pix_subscription` added. A workspace without a plan answers 404 `ERROR_NO_PLAN_ASSIGNED`.
- `Invoice`, `Company`, `CreditTransaction`, `InvoiceEvent`, `Webhook`, `WebhookWithSecret` follow the contract exactly (for example `Invoice` loses `documentKeyVersion`, `Company` loses `deletedAt`, numbers that the contract types as `number` are `Double`).
- `webhooks().remove`, `webhooks().test` and `deliveries().retry` return `Deleted`, `WebhookTestResult` and `WebhookRetried` (the nested `DeletedResult`, `SentResult` and `RetryResult` are gone).
- A test key can no longer reach live webhooks (`Webhook.environment`); webhook URLs on private networks are refused by the API.

### Added

- Public `plans().list(limit, cursor, cycle)` and `plans().get(slug, cycle)` (`plans_list`, `plans_get`, no API key); they return `PlanPrice` (`monthlyEquivalentCents`, `chargeTotalCents`; replaces `PlanQuote`).
- 51 operations: `cnpj()`, `customers()`, `serviceFavorites()`, `accountantPackage()`, `invoicePackage()`, `dpsSequence()`, `fiscalProfiles()`, `serviceTaxProfiles()`, `schedules()`, `imports()` (multipart upload, template and errors CSV), `integrations()`, `fiscalPortal()`, `invoices().substitute/overview/review`, `credits().previewPurchase` (now `GET /credits/purchase/preview`).
- `invoices().list(...)` filter `customerTaxId`; `invoices().sendEmail(id, email, key)` to another address.
- Invoice request fields `purchaseOrder`, `notes`, foreign customer, `options.recurrence` (`Options.recurring`); response fields `portalFlag`, `substitutesInvoiceId`, `substitutionDescription`; event type `nfse.invoice.taker_rejected`.
- `User-Agent: arquivix-notas-java/0.3.0`; `Version` class.
- `Map` and `JsonNode` request bodies keep `null` values (to clear fields); records still drop them.
- `OperationCoverageTest` checks every operationId of the vendored `openapi.json` against the SDK.

### Changed

- `PackageSummary.total` is a decimal string (`"1234.50"`), not a number.
- `Invoice.nfseNumber`, `Invoice.dpsNumber` and `DpsSequence.lastNumber` are `Long` (int64).
- Fields the contract marks nullable (company trade name, address, municipal registration, default service code and tax rates; invoice `emailStatus`, `lastEmailStatus`, `cancellationReason`, `portalFlag`; `calculate` blocks `classification`, `applicability`, `calculation`) may be `null`; `InvoiceBatchSummary.Error.details` is a list of issues or an object.
- `invoices().sendEmail` and `imports().emit` send no body when they have no parameters.
- The company `taxId` is not accepted on update (the CNPJ is immutable); `CompanyUpdateParams` never had it.
- Binary downloads send `Accept: */*`.
