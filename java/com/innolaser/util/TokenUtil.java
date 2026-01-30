package com.innolaser.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class TokenUtil {

    public static String sha256(String valor) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(valor.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (Exception ex) {
            throw new RuntimeException("Error generando hash del token", ex);
        }
    }
}