package com.example.randevu.model;

public enum RandevuDurum {
    AKTIF("Aktif"),
    ONAY_BEKLIYOR("Onay Bekliyor"),
    IPTAL("İptal Edildi"),
    GELDI("Muayene Oldu"),
    GELMEDI("Gelmedi"),
    GECMIS("Süresi Geçti");

    private final String etiket;

    RandevuDurum(String etiket) {
        this.etiket = etiket;
    }

    public String etiket() {
        return etiket;
    }
}
