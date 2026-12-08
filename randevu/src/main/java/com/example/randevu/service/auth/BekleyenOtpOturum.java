package com.example.randevu.service.auth;

import com.example.randevu.model.HastaModel;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

public class BekleyenOtpOturum implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final HastaModel hasta;
    private final String hamTelefon;
    private final String maskeliTelefon;
    private final String kod;
    private final Instant sonGecerlilik;
    private final Instant tekrarGondermeZamani;
    private int kalanDeneme;

    public BekleyenOtpOturum(HastaModel hasta, String hamTelefon, String maskeliTelefon,
                              String kod, Instant sonGecerlilik, Instant tekrarGondermeZamani, int kalanDeneme) {
        this.hasta = hasta;
        this.hamTelefon = hamTelefon;
        this.maskeliTelefon = maskeliTelefon;
        this.kod = kod;
        this.sonGecerlilik = sonGecerlilik;
        this.tekrarGondermeZamani = tekrarGondermeZamani;
        this.kalanDeneme = kalanDeneme;
    }

    public HastaModel getHasta() {
        return hasta;
    }

    public String getHamTelefon() {
        return hamTelefon;
    }

    public String getMaskeliTelefon() {
        return maskeliTelefon;
    }

    public String getKod() {
        return kod;
    }

    public Instant getSonGecerlilik() {
        return sonGecerlilik;
    }

    public Instant getTekrarGondermeZamani() {
        return tekrarGondermeZamani;
    }

    public int getKalanDeneme() {
        return kalanDeneme;
    }

    public void denemeAzalt() {
        if (this.kalanDeneme > 0) {
            this.kalanDeneme--;
        }
    }

    public boolean suresiDolduMu() {
        return Instant.now().isAfter(sonGecerlilik);
    }

    public boolean tekrarGonderilebilirMi() {
        return !Instant.now().isBefore(tekrarGondermeZamani);
    }
}