package com.example.randevu.takvim;

import java.time.LocalDate;

/**
 * Temel Amaç Belirli Bir Tarih Aralığındaki İzin Bilgilerini Tek Bir Yapı İçerisinde Tutmaktır
 * LocalDate baslangic ve bitis İzin Tarihinin Başlangıcını ve Bitişini Tutar
 * String neden ise açıklamayı tutar
 */
public record IzinAralik(LocalDate baslangic, LocalDate bitis, String neden) {

    /**
     * Amaç Verilen Tarihin Tanımlanan İzin Aralığında Olup Olmadığını Kontrol Eder
     * LocalDate gun ile isBefore isAfter ile İzin Aralığında Olup Olmadığına Bakılıyor
     * 2 Farklı Sonuç Döndürülüyor
     * True: Tarih İzin Aralığının İçerisindedir False: İçerisinde Değildir gibi
     */
    public boolean kapsam(LocalDate gun) {
        return !gun.isBefore(baslangic) && !gun.isAfter(bitis);
    }
}
