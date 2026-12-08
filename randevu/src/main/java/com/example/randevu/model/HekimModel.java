package com.example.randevu.model;

public record HekimModel(long hekimId, long klinikId, long kurumId, String ad, String soyad,
                         String unvan, String klinikAdi, String kurumAdi, boolean aktifMi) {

    public String adSoyad() {
        return ((unvan == null ? " " : unvan + " ") + ad + " " + soyad).trim();
    }
}
