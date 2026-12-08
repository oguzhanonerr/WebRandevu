package com.example.randevu.service.auth;

import com.example.randevu.config.GuvenlikAnahtari;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

/* TC'yi veritabanında düz metin tutmamak için HMAC-SHA256 ile özetleriz. */
/* Düz SHA-256 yetmez: TC sadece 10^9 ihtimal, kaba kuvvetle kırılır. Gizli anahtarlı HMAC bunu engeller. */
@Component
public class TcHasher {

    private static final String ALGORITMA = "HmacSHA256";
    private final byte[] anahtar;

    public TcHasher(GuvenlikAnahtari guvenlikAnahtari) {
        this.anahtar = guvenlikAnahtari.tcHmacAnahtari().getBytes(StandardCharsets.UTF_8);
    }

    public String hash(String tc) {
        try {
            Mac mac = Mac.getInstance(ALGORITMA);
            mac.init(new SecretKeySpec(anahtar, ALGORITMA));
            return HexFormat.of().formatHex(mac.doFinal(tc.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("TC Özeti Hesaplanamadı.", e);
        }
    }
}
