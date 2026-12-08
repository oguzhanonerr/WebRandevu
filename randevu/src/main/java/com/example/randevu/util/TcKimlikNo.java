package com.example.randevu.util;

/* Tc Kimlik No Algoritma Kuralı */
/* İlerleyen Zamanda KPS İle Doğrulama Olabilir */
public final class TcKimlikNo {

    private TcKimlikNo() {
    }

    public static boolean gecerliMi(String tc) {
        /*İlk 11 Hane ve İlk Hane 0 Olamaz*/
        if (tc == null || !tc.matches("[1-9]\\d{10}")) {
            return false;
        }

        int[] d = tc.chars().map(c -> c - '0').toArray();
        int tekSayilar = d[0] + d[2] + d[4] + d[6] + d[8];
        int ciftSayilar = d[1] + d[3] + d[5] + d[7];

        /* Java % Negatif Verebilir */
        int onuncuHane = ((tekSayilar * 7) - ciftSayilar) % 10;
        if (onuncuHane < 0) {
            onuncuHane += 10;
        }

        int onbirinciHane = (tekSayilar + ciftSayilar + d[9]) % 10;
        return d[9] == onuncuHane && d[10] == onbirinciHane;
    }
}
