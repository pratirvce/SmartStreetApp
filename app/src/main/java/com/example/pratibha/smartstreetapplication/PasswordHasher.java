package com.example.pratibha.smartstreetapplication;

import android.util.Base64;

import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class PasswordHasher {
    private static final int SALT_BYTES = 16;
    private static final int PBKDF2_ITERATIONS = 120000;
    private static final int PBKDF2_KEY_BITS = 256;
    private static final String PREFIX = "pbkdf2$";

    private PasswordHasher() {
    }

    static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        String saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP);
        return PREFIX + saltBase64 + "$" + pbkdf2(password, salt);
    }

    static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    static boolean matches(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        if (!isHashed(stored)) {
            return password.equals(stored);
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 3) {
            return false;
        }
        byte[] salt = Base64.decode(parts[1], Base64.NO_WRAP);
        return pbkdf2(password, salt).equals(parts[2]);
    }

    private static String pbkdf2(String password, byte[] salt) {
        try {
            KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            byte[] hashed = factory.generateSecret(spec).getEncoded();
            return Base64.encodeToString(hashed, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash password", e);
        }
    }
}
