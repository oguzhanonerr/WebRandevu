package com.example.randevu.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**/
public record RandevuOzet(long randevuId, LocalDate tarih, LocalTime baslangic, LocalTime bitis,
                          RandevuDurum durum, String klinikAdi, String hekimAdSoyad, String kurumAdi,
                          boolean iptalEdilebilir) {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("d MMMM yyyy,EEEE", TR);
    private static final DateTimeFormatter SAAT = DateTimeFormatter.ofPattern("HH:mm");

    public RandevuOzet iptal(boolean deger) {
        return new RandevuOzet(randevuId, tarih, baslangic, bitis, durum, klinikAdi, hekimAdSoyad, kurumAdi, deger);
    }

    public LocalDateTime baslangicZamani() {
        return tarih.atTime(baslangic);
    }

    /*Geçmiş Randevu Aktif Olarak Gözüküyorsa Geçmiş Randevularım Kısmında Sıralanır*/
    public String durumMetni() {
        return durum.etiket();
    }
}
