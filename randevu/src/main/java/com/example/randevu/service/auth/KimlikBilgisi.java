package com.example.randevu.service.auth;

import java.time.LocalDate;

public record KimlikBilgisi(String tc, String ad, String soyad, LocalDate dogumTarihi, String telefon) {
}
