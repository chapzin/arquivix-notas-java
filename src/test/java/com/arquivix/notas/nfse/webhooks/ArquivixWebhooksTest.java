package com.arquivix.notas.nfse.webhooks;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@SuppressWarnings("removal")
class ArquivixWebhooksTest {

	// Shared known vector across all Arquivix SDKs.
	private static final String BODY = "{\"type\":\"nfse.invoice.authorized\",\"data\":{\"id\":\"inv_1\"}}";
	private static final String SECRET = "whsec_test_123";
	private static final String EXPECTED =
			"sha256=8f9bd040d8f717b19618ab3395ddfa4b8c176b8dc863195227b88dd85426bbbc";

	@Test
	void matchesKnownVector() {
		assertThat(ArquivixWebhooks.verifySignature(BODY, EXPECTED, SECRET)).isTrue();
	}

	@Test
	void matchesKnownVectorWithBytesBody() {
		assertThat(
				ArquivixWebhooks.verifySignature(
						BODY.getBytes(StandardCharsets.UTF_8), EXPECTED, SECRET))
				.isTrue();
	}

	@Test
	void toleratesWhitespaceAroundHeader() {
		assertThat(ArquivixWebhooks.verifySignature(BODY, "  " + EXPECTED + "  ", SECRET)).isTrue();
	}

	@Test
	void rejectsTamperedBody() {
		String tampered = BODY.replace("inv_1", "inv_2");
		assertThat(ArquivixWebhooks.verifySignature(tampered, EXPECTED, SECRET)).isFalse();
	}

	@Test
	void rejectsWrongSecret() {
		assertThat(ArquivixWebhooks.verifySignature(BODY, EXPECTED, "whsec_other")).isFalse();
	}

	@Test
	void rejectsMalformedHeader() {
		assertThat(ArquivixWebhooks.verifySignature(BODY, "sha256=xyz", SECRET)).isFalse();
		assertThat(ArquivixWebhooks.verifySignature(BODY, "md5=abc", SECRET)).isFalse();
		assertThat(ArquivixWebhooks.verifySignature(BODY, "", SECRET)).isFalse();
		assertThat(ArquivixWebhooks.verifySignature(BODY, null, SECRET)).isFalse();
		// hex of the right length but wrong digest
		assertThat(
				ArquivixWebhooks.verifySignature(
						BODY, "sha256=" + "0".repeat(64), SECRET))
				.isFalse();
	}

	@Test
	void rejectsNullOrEmptySecret() {
		assertThat(ArquivixWebhooks.verifySignature(BODY, EXPECTED, null)).isFalse();
		assertThat(ArquivixWebhooks.verifySignature(BODY, EXPECTED, "")).isFalse();
	}

	@Test
	void rejectsNullBody() {
		assertThat(ArquivixWebhooks.verifySignature((byte[]) null, EXPECTED, SECRET)).isFalse();
		assertThat(ArquivixWebhooks.verifySignature((String) null, EXPECTED, SECRET)).isFalse();
	}

	@Test
	void signProducesKnownVector() {
		assertThat(ArquivixWebhooks.sign(BODY.getBytes(StandardCharsets.UTF_8), SECRET)).isEqualTo(EXPECTED);
	}

	// v1 vector (timestamp + body) shared across all Arquivix SDKs.
	private static final String V1_SECRET = "whsec_test_123";
	private static final String V1_TIMESTAMP = "1797528000";
	private static final String V1_BODY = "{\"id\":\"evt_1\",\"type\":\"nfse.invoice.authorized\"}";
	private static final String V1_SIGNATURE =
			"v1=426d10cefb4f5edfa3120727c67d6553affe160f8a5a86551f93e20c04b7f2a5";
	private static final Instant V1_NOW = Instant.ofEpochSecond(1797528000L);
	private static final Duration FIVE_MINUTES = Duration.ofSeconds(300);

	private static boolean verifyV1(String body, String timestamp, String signature, String secret) {
		return verifyV1At(body, timestamp, signature, secret, V1_NOW, FIVE_MINUTES);
	}

	private static boolean verifyV1At(
			String body, String timestamp, String signature, String secret, Instant now, Duration tolerance) {
		return ArquivixWebhooks.verifySignatureV1(
				body.getBytes(StandardCharsets.UTF_8), timestamp, signature, secret, now, tolerance);
	}

	@Test
	void v1MatchesKnownVector() {
		assertThat(verifyV1(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, V1_SECRET)).isTrue();
		assertThat(verifyV1(V1_BODY, " " + V1_TIMESTAMP, V1_SIGNATURE + "\n", V1_SECRET)).isTrue();
	}

	@Test
	void v1ToleranceInBothDirections() {
		assertThat(verifyV1At(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, V1_SECRET, V1_NOW.plusSeconds(300), FIVE_MINUTES)).isTrue();
		assertThat(verifyV1At(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, V1_SECRET, V1_NOW.minusSeconds(300), FIVE_MINUTES)).isTrue();
		assertThat(verifyV1At(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, V1_SECRET, V1_NOW.plusSeconds(360), FIVE_MINUTES)).isFalse();
		assertThat(verifyV1At(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, V1_SECRET, V1_NOW.minusSeconds(360), FIVE_MINUTES)).isFalse();
		assertThat(verifyV1At(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, V1_SECRET, V1_NOW.plusSeconds(360), Duration.ofSeconds(600))).isTrue();
	}

	@Test
	void v1RejectsTamperedBodyAndWrongSecret() {
		assertThat(verifyV1(V1_BODY.replace("evt_1", "evt_2"), V1_TIMESTAMP, V1_SIGNATURE, V1_SECRET)).isFalse();
		assertThat(verifyV1(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, "whsec_other")).isFalse();
		assertThat(verifyV1(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, "")).isFalse();
		assertThat(verifyV1(V1_BODY, V1_TIMESTAMP, V1_SIGNATURE, null)).isFalse();
	}

	@Test
	void v1RejectsMissingOrMalformedTimestamp() {
		for (String timestamp : new String[] {null, "", "abc", "1797528000.5", "1797528001", "9999999999999"}) {
			assertThat(verifyV1(V1_BODY, timestamp, V1_SIGNATURE, V1_SECRET)).as(String.valueOf(timestamp)).isFalse();
		}
	}

	@Test
	void v1RejectsMissingOrMalformedSignature() {
		String hex = V1_SIGNATURE.substring(3);
		String[] signatures = {
			null, "", hex, "sha256=" + hex, "v1=" + hex.toUpperCase(java.util.Locale.ROOT),
			V1_SIGNATURE.substring(0, V1_SIGNATURE.length() - 2), "v1=zzzz"
		};
		for (String signature : signatures) {
			assertThat(verifyV1(V1_BODY, V1_TIMESTAMP, signature, V1_SECRET)).as(String.valueOf(signature)).isFalse();
		}
	}
}
