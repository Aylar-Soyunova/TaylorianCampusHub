package com.example.tayloriancampushub.database;

import android.util.Base64;

import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted password hashing for local accounts; legacy plain values are upgraded at next login. */
public final class PasswordHasher {
    public static final String PREFIX = "pbkdf2-sha256$";
    private static final int ITERATIONS = 120000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private PasswordHasher() { }

    public static String hash(String password) {
        byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
        byte[] key = derive(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
        return PREFIX + ITERATIONS + "$" + Base64.encodeToString(salt, Base64.NO_WRAP) + "$" + Base64.encodeToString(key, Base64.NO_WRAP);
    }

    public static boolean verify(String password, String encoded) {
        try {
            if (encoded == null || !encoded.startsWith(PREFIX)) return false;
            String[] parts = encoded.split("\\$", -1);
            if (parts.length != 4) return false;
            int rounds = Integer.parseInt(parts[1]);
            if (rounds < 10000 || rounds > 1000000) return false;
            byte[] salt = Base64.decode(parts[2], Base64.NO_WRAP);
            byte[] expected = Base64.decode(parts[3], Base64.NO_WRAP);
            byte[] actual = derive(password.toCharArray(), salt, rounds, expected.length * 8);
            if (actual.length != expected.length) return false;
            int diff=0; for(int i=0;i<actual.length;i++) diff |= actual[i] ^ expected[i];
            return diff == 0;
        } catch (Exception e) { return false; }
    }

    private static byte[] derive(char[] password, byte[] salt, int rounds, int bits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, rounds, bits);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception unsupported) {
            try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded(); }
            catch (Exception e) { throw new IllegalStateException("Password hashing is unavailable", e); }
        } finally { spec.clearPassword(); }
    }
}


