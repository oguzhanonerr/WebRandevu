package com.example.randevu.util;

import java.util.Locale;

public final class TrMetin {
    /*Yerel Dile göre ayarlama*/
    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private TrMetin() {
    }

    /*duzenle adında sınıf açtık s adında parametre verdik strip ile başında sonunda boşluk
     * varsa sil. replaceAll ile birden fazla boşluk varsa tek boşluğa indir.
     * En Sonda ise Türkçe karakter özelliğine göre Büyük Harfte yaz i->İ gibi ingilizcede I mesela
     * */

    public static String duzenle(String s) {
        if (s == null) {
            return "";
        }
        return s.strip().replaceAll("\\s+", " ").toUpperCase(TR);
    }

    /*esit sınıfını açtı iki parametre aldı
     *duzenleden gelen verilerin birbirine eşit olup olmadığına baktı. Türkçe karakter ve sonlardaki
     * boşluklar
     * "ahmet" ile "AHMET" bunların eşitliğini doğruluğunu kontrol etti
     * */
    public static boolean esit(String a, String b) {
        return duzenle(a).equals(duzenle(b));
    }

    /*
     * Telefon Formatı Kontrolü parametreyi aldı girilen
     */
    public static String telefonNormal(String s) {
        if (s == null) {
            return null;
        }

        /*Rakam olamayan karakterleri siler*/
        String r = s.replaceAll("\\D", "");
        /*Eğer uzunluk 12 karakter ise ve 90 ile başlıyorsa iki karakteri siler düz formatta yazar*/
        if (r.length() == 12 && r.startsWith("90")) {
            r = r.substring(2);
        } else if (r.length() == 11 && r.startsWith("0")) { // Aynı şekilde 11 ise ve 0la başlıyorsa siler
            r = r.substring(1);
        }
        return r;
    }

}
