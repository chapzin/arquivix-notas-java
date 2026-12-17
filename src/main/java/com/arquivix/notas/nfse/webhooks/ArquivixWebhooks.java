package com.arquivix.notas.nfse.webhooks;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Webhook signature verification.
 *
 * <p>Arquivix signs webhook deliveries with HMAC-SHA256 over the <b>raw</b> request body, using the
 * secret returned once at webhook creation. Each delivery carries {@code X-Arquivix-Timestamp} and
 * {@code X-Arquivix-Signature-V1: v1=<hex>}, the HMAC of {@code <timestamp>.<raw body>}: verify it
 * with {@link #verifySignatureV1}. The previous {@code X-Arquivix-Signature: sha256=<hex>} (body
 * only) is sent until 2027-06-30. Comparisons are constant-time ({@link MessageDigest#isEqual}).
 */
public final class ArquivixWebhooks {

	private static final String HMAC_ALGORITHM = "HmacSHA256";
	private static final String PREFIX = "sha256=";
	private static final Pattern SIGNATURE_V1 = Pattern.compile("^v1=([0-9a-f]{64})$");
	private static final Pattern TIMESTAMP = Pattern.compile("^[0-9]{1,12}$");

	/** Default tolerance of {@link #verifySignatureV1}: 5 minutes. */
	public static final Duration DEFAULT_TOLERANCE = Duration.ofSeconds(300);

	private ArquivixWebhooks() {}

	/**
	 * Verifies {@code X-Arquivix-Timestamp} and {@code X-Arquivix-Signature-V1} against the raw body,
	 * the webhook secret and the current clock, with {@link #DEFAULT_TOLERANCE}.
	 *
	 * @param rawBody the raw request body bytes, exactly as received
	 * @param timestampHeader the {@code X-Arquivix-Timestamp} header (Unix seconds)
	 * @param signatureHeader the {@code X-Arquivix-Signature-V1} header ({@code v1=<hex>})
	 * @param secret the webhook secret returned at creation
	 * @return {@code true} when the signature matches and the timestamp is recent
	 */
	public static boolean verifySignatureV1(
			byte[] rawBody, String timestampHeader, String signatureHeader, String secret) {
		return verifySignatureV1(
				rawBody, timestampHeader, signatureHeader, secret, Instant.now(), DEFAULT_TOLERANCE);
	}

	/**
	 * Verifies {@code X-Arquivix-Signature-V1: v1=<hex>}, the HMAC-SHA256 of {@code
	 * <timestamp>.<raw body>}, and rejects a timestamp more than {@code tolerance} away from {@code
	 * now}, so a captured delivery cannot be replayed. Missing or malformed values return {@code
	 * false}; the comparison is constant-time.
	 */
	public static boolean verifySignatureV1(
			byte[] rawBody,
			String timestampHeader,
			String signatureHeader,
			String secret,
			Instant now,
			Duration tolerance) {
		if (rawBody == null
				|| timestampHeader == null
				|| signatureHeader == null
				|| secret == null
				|| secret.isEmpty()
				|| now == null
				|| tolerance == null) {
			return false;
		}
		String timestamp = timestampHeader.trim();
		if (!TIMESTAMP.matcher(timestamp).matches()) {
			return false;
		}
		if (Math.abs(now.getEpochSecond() - Long.parseLong(timestamp)) > tolerance.toSeconds()) {
			return false;
		}
		Matcher match = SIGNATURE_V1.matcher(signatureHeader.trim());
		if (!match.matches()) {
			return false;
		}
		byte[] received = HexFormat.of().parseHex(match.group(1));
		byte[] prefix = (timestamp + ".").getBytes(StandardCharsets.US_ASCII);
		byte[] signed = new byte[prefix.length + rawBody.length];
		System.arraycopy(prefix, 0, signed, 0, prefix.length);
		System.arraycopy(rawBody, 0, signed, prefix.length, rawBody.length);
		return MessageDigest.isEqual(received, hmacSha256(secret, signed));
	}

	/** Convenience overload accepting the body as a UTF-8 string, with the current clock. */
	public static boolean verifySignatureV1(
			String rawBody, String timestampHeader, String signatureHeader, String secret) {
		if (rawBody == null) {
			return false;
		}
		return verifySignatureV1(
				rawBody.getBytes(StandardCharsets.UTF_8), timestampHeader, signatureHeader, secret);
	}

	/**
	 * Verifies a {@code X-Arquivix-Signature} header against the raw body and the webhook secret.
	 *
	 * <p>Pass the raw bytes exactly as received — re-serializing the body will change the HMAC and
	 * verification will fail.
	 *
	 * @param rawBody the raw request body bytes
	 * @param signatureHeader the {@code X-Arquivix-Signature} header value ({@code sha256=<hex>});
	 *     {@code null}/malformed values return {@code false}
	 * @param secret the webhook secret returned at creation
	 * @return {@code true} when the signature matches, compared in constant time
	 * @deprecated use {@link #verifySignatureV1}: this header has no timestamp, so it does not stop
	 *     replays, and the API sends it only until 2027-06-30
	 */
	@Deprecated(since = "0.9.0", forRemoval = true)
	public static boolean verifySignature(byte[] rawBody, String signatureHeader, String secret) {
		if (rawBody == null || secret == null || secret.isEmpty() || signatureHeader == null) {
			return false;
		}
		String header = signatureHeader.trim();
		if (!header.startsWith(PREFIX)) {
			return false;
		}
		String receivedHex = header.substring(PREFIX.length());
		if (receivedHex.length() != 64) {
			return false;
		}
		byte[] received;
		try {
			received = HexFormat.of().parseHex(receivedHex.toLowerCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return false; // non-hex characters
		}
		byte[] expected = hmacSha256(secret, rawBody);
		if (received.length != expected.length) {
			return false;
		}
		return MessageDigest.isEqual(received, expected);
	}

	/**
	 * Convenience overload accepting the body as a UTF-8 string.
	 *
	 * @deprecated use {@link #verifySignatureV1(String, String, String, String)}
	 */
	@Deprecated(since = "0.9.0", forRemoval = true)
	public static boolean verifySignature(String rawBody, String signatureHeader, String secret) {
		if (rawBody == null) {
			return false;
		}
		return verifySignature(rawBody.getBytes(StandardCharsets.UTF_8), signatureHeader, secret);
	}

	/** Computes {@code sha256=<hex>} for the given body and secret. Exposed for testing. */
	static String sign(byte[] rawBody, String secret) {
		return PREFIX + HexFormat.of().formatHex(hmacSha256(secret, rawBody));
	}

	private static byte[] hmacSha256(String secret, byte[] body) {
		try {
			Mac mac = Mac.getInstance(HMAC_ALGORITHM);
			mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
			return mac.doFinal(body);
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("HMAC-SHA256 unavailable", e);
		}
	}
}
