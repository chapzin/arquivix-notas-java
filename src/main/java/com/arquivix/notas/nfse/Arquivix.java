package com.arquivix.notas.nfse;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Locale;
import com.arquivix.notas.nfse.resources.AccountantPackageResource;
import com.arquivix.notas.nfse.resources.BillingResource;
import com.arquivix.notas.nfse.resources.CertificatesResource;
import com.arquivix.notas.nfse.resources.DevicesResource;
import com.arquivix.notas.nfse.resources.ExternalInvoicesResource;
import com.arquivix.notas.nfse.resources.NotificationPreferencesResource;
import com.arquivix.notas.nfse.resources.CteResource;
import com.arquivix.notas.nfse.resources.EmailPreferencesResource;
import com.arquivix.notas.nfse.resources.ServiceCodesResource;
import com.arquivix.notas.nfse.resources.CompaniesResource;
import com.arquivix.notas.nfse.resources.CreditsResource;
import com.arquivix.notas.nfse.resources.HealthResource;
import com.arquivix.notas.nfse.resources.CnpjResource;
import com.arquivix.notas.nfse.resources.CustomersResource;
import com.arquivix.notas.nfse.resources.ServiceFavoritesResource;
import com.arquivix.notas.nfse.resources.InvoicePackageResource;
import com.arquivix.notas.nfse.resources.DpsSequenceResource;
import com.arquivix.notas.nfse.resources.FiscalProfilesResource;
import com.arquivix.notas.nfse.resources.ServiceTaxProfilesResource;
import com.arquivix.notas.nfse.resources.SchedulesResource;
import com.arquivix.notas.nfse.resources.ImportsResource;
import com.arquivix.notas.nfse.resources.IntegrationsResource;
import com.arquivix.notas.nfse.resources.FiscalPortalResource;
import com.arquivix.notas.nfse.resources.InvoicesResource;
import com.arquivix.notas.nfse.resources.PlansResource;
import com.arquivix.notas.nfse.resources.WebhooksResource;
import com.arquivix.notas.nfse.transport.HttpTransport;

/**
 * Entry point for the Arquivix NFS-e API.
 *
 * <pre>{@code
 * Arquivix arquivix = Arquivix.builder()
 *     .apiKey("arquivix_test_xxx")            // or set ARQUIVIX_API_KEY
 *     .baseUrl("https://api-notas.arquivix.com")   // default; or set ARQUIVIX_BASE_URL
 *     .build();
 *
 * Result<Paginated<Company>> result = arquivix.companies().list(10, null).join();
 * }</pre>
 *
 * <p>Construction validates its configuration and throws {@link IllegalArgumentException} on
 * misuse (missing API key, {@code http://} on a public host, unparseable base URL). Once built,
 * no API, network, or timeout failure throws — results arrive as {@code Result.Ok}/{@code Result.Err}.
 */
public final class Arquivix {

	public static final String DEFAULT_BASE_URL = "https://api-notas.arquivix.com";
	public static final String DEFAULT_PREFIX = "v1";

	private final CompaniesResource companies;
	private final CertificatesResource certificates;
	private final InvoicesResource invoices;
	private final WebhooksResource webhooks;
	private final CreditsResource credits;
	private final BillingResource billing;
	private final PlansResource plans;
	private final HealthResource health;
	private final CnpjResource cnpj;
	private final CustomersResource customers;
	private final ServiceFavoritesResource serviceFavorites;
	private final AccountantPackageResource accountantPackage;
	private final InvoicePackageResource invoicePackage;
	private final DpsSequenceResource dpsSequence;
	private final CteResource cte;
	private final ServiceCodesResource serviceCodes;
	private final EmailPreferencesResource emailPreferences;
	private final ExternalInvoicesResource externalInvoices;
	private final DevicesResource devices;
	private final NotificationPreferencesResource notificationPreferences;
	private final FiscalProfilesResource fiscalProfiles;
	private final ServiceTaxProfilesResource serviceTaxProfiles;
	private final SchedulesResource schedules;
	private final ImportsResource imports;
	private final IntegrationsResource integrations;
	private final FiscalPortalResource fiscalPortal;

	private Arquivix(HttpTransport http) {
		this.companies = new CompaniesResource(http);
		this.certificates = new CertificatesResource(http);
		this.invoices = new InvoicesResource(http);
		this.webhooks = new WebhooksResource(http);
		this.credits = new CreditsResource(http);
		this.billing = new BillingResource(http);
		this.plans = new PlansResource(http);
		this.health = new HealthResource(http);
		this.cnpj = new CnpjResource(http);
		this.customers = new CustomersResource(http);
		this.serviceFavorites = new ServiceFavoritesResource(http);
		this.accountantPackage = new AccountantPackageResource(http);
		this.invoicePackage = new InvoicePackageResource(http);
		this.dpsSequence = new DpsSequenceResource(http);
		this.cte = new CteResource(http);
		this.serviceCodes = new ServiceCodesResource(http);
		this.emailPreferences = new EmailPreferencesResource(http);
		this.externalInvoices = new ExternalInvoicesResource(http);
		this.devices = new DevicesResource(http);
		this.notificationPreferences = new NotificationPreferencesResource(http);
		this.fiscalProfiles = new FiscalProfilesResource(http);
		this.serviceTaxProfiles = new ServiceTaxProfilesResource(http);
		this.schedules = new SchedulesResource(http);
		this.imports = new ImportsResource(http);
		this.integrations = new IntegrationsResource(http);
		this.fiscalPortal = new FiscalPortalResource(http);
	}

	/** Companies (emitters): create, get, update, remove, list, iterate. */
	public CompaniesResource companies() {
		return companies;
	}

	/** Fiscal certificates: upload, list, remove. */
	public CertificatesResource certificates() {
		return certificates;
	}

	/** Invoices: create, createBatch, calculate, get, list, iterate, events, pdf, xml, downloadUrl, cancel, sendEmail, substitute, overview, review. */
	public InvoicesResource invoices() {
		return invoices;
	}

	/** Webhooks: list, create, remove, test, and the {@code deliveries()} sub-resource. */
	public WebhooksResource webhooks() {
		return webhooks;
	}

	/** Credits: balance, plans, history, iterateHistory, previewPurchase. */
	public CreditsResource credits() {
		return credits;
	}

	/** Billing: plan, usage. */
	public BillingResource billing() {
		return billing;
	}

	/** Plans: list, get, quote (the public price catalog). */
	public PlansResource plans() {
		return plans;
	}

	/** Health: live, ready (public endpoints). */
	public HealthResource health() {
		return health;
	}

	/** CNPJ registry lookup. */
	public CnpjResource cnpj() {
		return cnpj;
	}

	/** Saved customers: search, iterate, get, update, remove. */
	public CustomersResource customers() {
		return customers;
	}

	/** Favorite services of a company: list, create, remove. */
	public ServiceFavoritesResource serviceFavorites() {
		return serviceFavorites;
	}

	/** Monthly package for the accountant: get, update, send, listSends. */
	public AccountantPackageResource accountantPackage() {
		return accountantPackage;
	}

	/** Monthly invoice ZIP: summary, download. */
	public InvoicePackageResource invoicePackage() {
		return invoicePackage;
	}

	/** DPS numbering of a company: get, set. */
	/** CT-e (road freight, model 57), homologação (test) only for now. */
	public CteResource cte() {
		return cte;
	}

	/** Service code suggestion (preview, outside the published contract). */
	public EmailPreferencesResource emailPreferences() {
		return emailPreferences;
	}

	/** NFS-e imported read only from the national portal. */
	public ExternalInvoicesResource externalInvoices() {
		return externalInvoices;
	}

	/** Push devices of the signed-in person (a person's session, not an API key). */
	public DevicesResource devices() {
		return devices;
	}

	/** Push preferences of the signed-in person (a person's session, not an API key). */
	public NotificationPreferencesResource notificationPreferences() {
		return notificationPreferences;
	}

	public ServiceCodesResource serviceCodes() {
		return serviceCodes;
	}

	public DpsSequenceResource dpsSequence() {
		return dpsSequence;
	}

	/** Fiscal profile of a company: list, upsert, approve. */
	public FiscalProfilesResource fiscalProfiles() {
		return fiscalProfiles;
	}

	/** Service tax profiles of a company: list, create, update, remove, approve. */
	public ServiceTaxProfilesResource serviceTaxProfiles() {
		return serviceTaxProfiles;
	}

	/** Scheduled and recurring invoices: list, get, update, pause, resume, cancel, listRuns. */
	public SchedulesResource schedules() {
		return schedules;
	}

	/** Spreadsheet imports: start, list, get, emit, rows, discard, template, errors. */
	public ImportsResource imports() {
		return imports;
	}

	/** Payment-platform integrations: providers, connections(), operations(). */
	public IntegrationsResource integrations() {
		return integrations;
	}

	/** Status of the national NFS-e portal. */
	public FiscalPortalResource fiscalPortal() {
		return fiscalPortal;
	}

	public static Builder builder() {
		return new Builder();
	}

	/** Fluent builder for {@link Arquivix}. */
	public static final class Builder {

		private String apiKey;
		private String baseUrl;
		private String prefix = DEFAULT_PREFIX;
		private Duration timeout = HttpTransport.DEFAULT_TIMEOUT;
		private boolean allowInsecureHttp;

		private Builder() {}

		/** API key ({@code arquivix_test_}/{@code arquivix_live_} + 40 hex). Falls back to {@code ARQUIVIX_API_KEY}. */
		public Builder apiKey(String apiKey) {
			this.apiKey = apiKey;
			return this;
		}

		/** Base URL of the Arquivix API. Falls back to {@code ARQUIVIX_BASE_URL}, then the public default. */
		public Builder baseUrl(String baseUrl) {
			this.baseUrl = baseUrl;
			return this;
		}

		/** API prefix; default {@code v1}. */
		public Builder prefix(String prefix) {
			this.prefix = prefix;
			return this;
		}

		/** Per-request timeout; default 30s. */
		public Builder timeout(Duration timeout) {
			this.timeout = timeout;
			return this;
		}

		/** Allow {@code http://} on public hosts (loopback/private hosts are always allowed). */
		public Builder allowInsecureHttp(boolean allowInsecureHttp) {
			this.allowInsecureHttp = allowInsecureHttp;
			return this;
		}

		public Arquivix build() {
			String effectiveApiKey = firstNonEmpty(apiKey, System.getenv("ARQUIVIX_API_KEY"));
			if (effectiveApiKey == null) {
				throw new IllegalArgumentException(
						"Arquivix: apiKey is required — pass apiKey or set ARQUIVIX_API_KEY");
			}
			String effectiveBaseUrl = firstNonEmpty(baseUrl, System.getenv("ARQUIVIX_BASE_URL"), DEFAULT_BASE_URL);
			validateBaseUrl(effectiveBaseUrl, allowInsecureHttp);
			HttpTransport http =
					new HttpTransport(effectiveApiKey, effectiveBaseUrl, prefix, timeout);
			return new Arquivix(http);
		}

		private static void validateBaseUrl(String baseUrl, boolean allowInsecureHttp) {
			URI uri;
			try {
				uri = new URI(baseUrl);
			} catch (URISyntaxException e) {
				throw new IllegalArgumentException("Arquivix: invalid baseUrl: " + baseUrl, e);
			}
			String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
			if (!scheme.equals("http") && !scheme.equals("https")) {
				throw new IllegalArgumentException("Arquivix: invalid baseUrl (must be http/https): " + baseUrl);
			}
			String host = uri.getHost() == null ? "" : uri.getHost();
			if (scheme.equals("http") && !allowInsecureHttp && !isPrivateHost(host)) {
				throw new IllegalArgumentException(
						"Arquivix: http:// is only allowed for loopback/private hosts (got " + host
								+ "). Use https:// or pass allowInsecureHttp(true).");
			}
		}

		/**
		 * Mirrors the Node SDK's private-host check: loopback names, and RFC1918 / link-local
		 * IPv4 ranges.
		 */
		static boolean isPrivateHost(String hostname) {
			String host = hostname.toLowerCase(Locale.ROOT);
			if (host.equals("localhost")
					|| host.equals("[::1]")
					|| host.equals("::1")
					|| host.endsWith(".localhost")) {
				return true;
			}
			String[] parts = host.split("\\.", -1);
			if (parts.length != 4) {
				return false;
			}
			int a;
			int b;
			try {
				a = Integer.parseInt(parts[0]);
				b = Integer.parseInt(parts[1]);
				Integer.parseInt(parts[2]);
				Integer.parseInt(parts[3]);
			} catch (NumberFormatException e) {
				return false;
			}
			return a == 127
					|| a == 10
					|| a == 0
					|| (a == 192 && b == 168)
					|| (a == 172 && b >= 16 && b <= 31)
					|| (a == 169 && b == 254);
		}

		private static String firstNonEmpty(String... values) {
			for (String value : values) {
				if (value != null && !value.isEmpty()) {
					return value;
				}
			}
			return null;
		}
	}
}
