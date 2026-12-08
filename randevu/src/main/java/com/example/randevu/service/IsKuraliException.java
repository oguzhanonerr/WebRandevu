package com.example.randevu.service;

/** Kullanıcıya olduğu gibi gösterilebilecek iş kuralı hatası ("Bu saat dolu" gibi). Sistem hatası DEĞİLDİR. */
public class IsKuraliException extends RuntimeException {
    public IsKuraliException(String message) {
        super(message);
    }
}
