package com.example.randevu.model;

import java.time.LocalDate;

public record HastaModel(long hastaId, String ad, String soyad, String telefon,
                         LocalDate dogumTarihi, boolean aktifMi) {
}
