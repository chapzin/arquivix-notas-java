package com.arquivix.notas.nfse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ArquivixTest {

	@Test
	void buildsWithExplicitApiKey() {
		Arquivix arquivix = Arquivix.builder().apiKey(TestHarness.API_KEY).baseUrl("https://api-notas.arquivix.com").build();
		assertThat(arquivix.companies()).isNotNull();
		assertThat(arquivix.certificates()).isNotNull();
		assertThat(arquivix.invoices()).isNotNull();
		assertThat(arquivix.webhooks()).isNotNull();
		assertThat(arquivix.credits()).isNotNull();
		assertThat(arquivix.billing()).isNotNull();
		assertThat(arquivix.health()).isNotNull();
	}

	@Test
	void throwsWithoutApiKey() {
		// Skips itself if ARQUIVIX_API_KEY is set in the environment (contract runs).
		if (System.getenv("ARQUIVIX_API_KEY") != null) {
			return;
		}
		assertThatThrownBy(() -> Arquivix.builder().build())
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("apiKey is required");
	}

	@Test
	void rejectsHttpOnPublicHosts() {
		assertThatThrownBy(
						() ->
								Arquivix.builder()
										.apiKey(TestHarness.API_KEY)
										.baseUrl("http://api.example.com")
										.build())
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("http:// is only allowed");
	}

	@Test
	void allowsHttpOnLoopbackAndPrivateHosts() {
		assertThatCode(
						() ->
								Arquivix.builder()
										.apiKey(TestHarness.API_KEY)
										.baseUrl("http://localhost:4000")
										.build())
				.doesNotThrowAnyException();
		assertThatCode(
						() ->
								Arquivix.builder()
										.apiKey(TestHarness.API_KEY)
										.baseUrl("http://192.168.1.10")
										.build())
				.doesNotThrowAnyException();
		assertThatCode(
						() ->
								Arquivix.builder()
										.apiKey(TestHarness.API_KEY)
										.baseUrl("http://10.0.0.1")
										.build())
				.doesNotThrowAnyException();
	}

	@Test
	void allowsHttpOnPublicHostsWithOptOut() {
		assertThatCode(
						() ->
								Arquivix.builder()
										.apiKey(TestHarness.API_KEY)
										.baseUrl("http://api.example.com")
										.allowInsecureHttp(true)
										.build())
				.doesNotThrowAnyException();
	}

	@Test
	void rejectsMalformedBaseUrl() {
		assertThatThrownBy(
						() ->
								Arquivix.builder()
										.apiKey(TestHarness.API_KEY)
										.baseUrl("not a url")
										.build())
				.isInstanceOf(IllegalArgumentException.class);
	}
}
