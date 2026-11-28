package com.arquivix.notas.nfse.webhooks;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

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
}
