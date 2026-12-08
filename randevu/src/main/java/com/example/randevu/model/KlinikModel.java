package com.example.randevu.model;

public record KlinikModel(long klinikId, long kurumId, String klinikAdi, String aciklama,
                          String kurumAdi, boolean aktifMi) {
}
