package com.example.randevu.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "randevu.guvenlik")
public record GuvenlikAnahtari(
        String tcHmacAnahtari,
        int maxDeneme,
        int engelDakika,
        int otpGecerlilikDakika,
        int otpMaxDeneme) {

    public GuvenlikAnahtari {
        if (tcHmacAnahtari == null || tcHmacAnahtari.isBlank()) {
            throw new IllegalArgumentException("randevu.guvenlik.tc-hmac-anahtari boş olamaz (TC_HMAC_ANAHTARI)");
        }

        maxDeneme = maxDeneme > 0 ? maxDeneme : 5;
        engelDakika = engelDakika > 0 ? engelDakika : 15;
        otpGecerlilikDakika = otpGecerlilikDakika > 0 ? otpGecerlilikDakika : 3;
        otpMaxDeneme = otpMaxDeneme > 0 ? otpMaxDeneme : 3;
    }
}