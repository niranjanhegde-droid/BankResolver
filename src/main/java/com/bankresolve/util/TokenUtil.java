package com.bankresolve.util;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;
public final class TokenUtil {
    private TokenUtil() {}
    public static String newToken() { byte[] b = new byte[32]; new SecureRandom().nextBytes(b); return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
    /** Only the hash is stored in the database, so a leaked table cannot be used to reset passwords. */
    public static String sha256(String s) {
        try { byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)); StringBuilder sb = new StringBuilder(); for (byte x : d) sb.append(String.format("%02x", x)); return sb.toString(); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
