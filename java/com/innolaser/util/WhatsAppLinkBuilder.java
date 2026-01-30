package com.innolaser.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class WhatsAppLinkBuilder {

    private WhatsAppLinkBuilder() {
    }

    public static String build(String phone, String message) {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        return "https://wa.me/" + phone + "?text=" + encoded;
    }
}