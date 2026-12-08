package com.example.randevu.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration("kurum")
@ConfigurationProperties(prefix = "kurum")
public class KurumConfig {

    private String ad;
    private String altBaslik;
    private String adres;
    private String telefon;
    private String telefonHref;
    private String eposta;
    private String calismaSaatleri;
    private String web;
    private List<String> uyarilar = new ArrayList<>();

    // Getter ve Setter Metotları
    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getAltBaslik() {
        return altBaslik;
    }

    public void setAltBaslik(String altBaslik) {
        this.altBaslik = altBaslik;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getTelefonHref() {
        return telefonHref;
    }

    public void setTelefonHref(String telefonHref) {
        this.telefonHref = telefonHref;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
    }

    public String getCalismaSaatleri() {
        return calismaSaatleri;
    }

    public void setCalismaSaatleri(String calismaSaatleri) {
        this.calismaSaatleri = calismaSaatleri;
    }

    public String getWeb() {
        return web;
    }

    public void setWeb(String web) {
        this.web = web;
    }

    public List<String> getUyarilar() {
        return uyarilar;
    }

    public void setUyarilar(List<String> uyarilar) {
        this.uyarilar = uyarilar;
    }
}