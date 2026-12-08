package com.example.randevu.takvim;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Temel Amaç Belirli Bir Güne Ait Bilgileri Bir Arada Tutmak Amacıyla Oluşturulmuştur
 * LocalDate ile Tarihi Tutuyoruz, kapaliNeden ile O günün kapalı olmasının nedeni belirlenmiştir
 * List<Slot> slotlar O Güne Ait Zaman Aralıklarını Tutar. Liste İle Gün İçerisinde Birden Fazla Saat Tutulur
 */
public record GunSlotlari(LocalDate tarih, String kapaliNeden, List<Slot> slotlar) {

    /**
     * Burada BASLIK Adında DateTimeFormatter Oluşturuldu ofPattern ile d ayın günü Örn 3 gibi
     * MMMM Ayın Tam Adını Gösterir Örn Kasım, EEEE Haftanın gününün tam adını gösterir Örn. Salı
     * Çıktısı 3 Kasım,Salı diyedir
     * Locale.forLanguageTag("tr-TR")); ile Türkçe Gösterilmesi Sağlanmıştır
     */
    private static final DateTimeFormatter BASLIK = DateTimeFormatter
            .ofPattern("d MMMM,EEEE", Locale.forLanguageTag("tr-TR"));

    /**
     * Günün Kapalı Olup Olmadığına Bakıyor
     * Metot Geriye Yalnız 2 Farklı Sonuç Döndürecek True: Gün Kapalıdır,False:Gün Kapalı Değilidr
     * null değilse true,null ise false
     */
    public boolean kapaliMi() {
        return kapaliNeden != null;
    }
}
