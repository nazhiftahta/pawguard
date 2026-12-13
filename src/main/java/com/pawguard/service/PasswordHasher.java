package com.pawguard.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted PBKDF2 password hashes; verifies legacy SHA-256 hashes for migration. */
public final class PasswordHasher {
    private static final int ITERATIONS = 210_000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private PasswordHasher() {}

    public static String hash(String raw) {
        if (raw == null || raw.length() < 10) throw new IllegalArgumentException("Password minimal 10 karakter.");
        byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
        byte[] derived = derive(raw.toCharArray(), salt, ITERATIONS);
        return "pbkdf2$" + ITERATIONS + "$" + Base64.getEncoder().withoutPadding().encodeToString(salt)
                + "$" + Base64.getEncoder().withoutPadding().encodeToString(derived);
    }

    public static boolean verify(String raw, String encoded) {
        if (raw == null || encoded == null) return false;
        try {
            if (encoded.startsWith("pbkdf2$")) {
                String[] parts = encoded.split("\\$");
                if (parts.length != 4) return false;
                int iterations = Integer.parseInt(parts[1]);
                if (iterations < 100_000 || iterations > 1_000_000) return false;
                byte[] salt = Base64.getDecoder().decode(parts[2]);
                byte[] expected = Base64.getDecoder().decode(parts[3]);
                if (salt.length != 16 || expected.length != KEY_BITS / 8) return false;
                byte[] actual = derive(raw.toCharArray(), salt, iterations);
                return MessageDigest.isEqual(expected, actual);
            }
            // Compatibility for accounts created with the earlier unsalted SHA-256 implementation.
            byte[] oldHash = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return MessageDigest.isEqual(java.util.HexFormat.of().formatHex(oldHash).getBytes(StandardCharsets.US_ASCII),
                    encoded.getBytes(StandardCharsets.US_ASCII));
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception e) { throw new IllegalStateException("Tidak dapat memproses password.", e); }
        finally { spec.clearPassword(); java.util.Arrays.fill(password, '\0'); }
    }
}
