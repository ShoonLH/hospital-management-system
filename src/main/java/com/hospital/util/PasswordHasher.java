package com.hospital.util;

import org.mindrot.jbcrypt.BCrypt;
import java.nio.charset.StandardCharsets;

public final class PasswordHasher {
    private PasswordHasher() {}
    public static String hash(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Choose a password of at least 8 characters and no more than 72 bytes.");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }
    public static boolean verify(String password, String hash) {
        if (password == null || hash == null) return false;
        try { return BCrypt.checkpw(password, hash); }
        catch (IllegalArgumentException e) { return false; }
    }
}
