package com.example.randevu.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "randevu.kural")
public record RandevuKurallari(
        int gorunurGunSayisi,
        int onceDakika,
        int maxAktifGunSayisi,
        int iptalIcinSaat,
        int gelmemeLimit,
        int gelmediPencereGun,
        boolean otomatikKayit) {

    public RandevuKurallari {
        gorunurGunSayisi = gorunurGunSayisi > 0 ? gorunurGunSayisi : 30;
        onceDakika = Math.max(onceDakika, 0);
        maxAktifGunSayisi = maxAktifGunSayisi > 0 ? maxAktifGunSayisi : 5;
        iptalIcinSaat = Math.max(iptalIcinSaat, 0);
        gelmemeLimit = gelmemeLimit > 0 ? gelmemeLimit : 3;
        gelmediPencereGun = gelmediPencereGun > 0 ? gelmediPencereGun : 30;
    }
}
