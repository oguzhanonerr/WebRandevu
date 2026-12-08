package com.example.randevu.takvim;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Bir Randevunun Hangi Tarihte, Hangi Saatte Başladığını ve Bittiğini Tutmak İçin Oluşturuldu
 * LocalDate tarih ile Randevunun Hangi Tarihte Olduğu Belirleniyor
 * LocalTime baslangic ve bitis İle Randevunun Başlangıç ve Bitiş Tarihleri Belirlenir
 */
public record Slot(LocalDate tarih, LocalTime baslangic, LocalTime bitis) {

    /**
     * Saatin hangi formatta belirleneceği gösterilmiştir
     * ofPattern ile Saat Bilgisini Hangi Formatta Gösterileceği Belirtilmiştir HH saat mm Dakika
     */
    private static final DateTimeFormatter SAAT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Temel Görev Randevu Başlangıç Saatini Belirlediğimiz Formata Dönüştürerek String Türüne Çevirmek
     * return SAAT.format(baslangic); İle Asıl İşlem Gerçekleştirilir
     * SAAT Bilgisini format ile baslangic saatine çeviriliyor
     */
    public String saatMetni() {
        return SAAT.format(baslangic);
    }

    public boolean ortusur(LocalDate digerTarih, LocalTime digerBas, LocalTime digerBit) {
        return tarih.equals(digerTarih)
                && baslangic.isBefore(digerBas)
                && bitis.isAfter(digerBit);
    }
}
