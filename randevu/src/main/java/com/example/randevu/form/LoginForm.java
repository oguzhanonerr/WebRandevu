package com.example.randevu.form;

import com.example.randevu.util.TrMetin;
import com.example.randevu.validation.GecerliTc;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class LoginForm {

    @NotBlank(message = "T.C. Kimlik Numarası Zorunludur.")
    @Pattern(regexp = "\\d{11}", message = "T.C. Kimlik Numarası 11 Haneli Olmak Zorundadır.")
    @GecerliTc
    private String tc;

    @NotBlank(message = "Ad Zorunludur.")
    @Size(max = 50, message = "Ad Alanı En Fazla 50 Karakterdir.")
    @Pattern(regexp = "^[\\p{L} .'-]*$", message = "Ad Alanı Yalnızca Harf İçermelidir.")
    private String ad;

    @NotBlank(message = "Soyad Zorunludur.")
    @Size(max = 50, message = "Soyad Alanı En Fazla 50 Karakterdir.")
    @Pattern(regexp = "^[\\p{L} .'-]*$", message = "Soyad Alanı Yalnızca Harf İçermelidir.")
    private String soyad;

    @NotBlank(message = "Telefon Alanı Boş Bırakılamaz.")
    @Pattern(regexp = "5\\d{9}", message = "Telefon 5XX XXX XX XX Şeklinde Yalnızca 10 Karakter Olmalıdır.")
    private String telefon;

    @NotNull(message = "Doğum Tarihi Zorunludur.")
    @Past(message = "Doğum Tarihi Geçmişte Olmalıdır.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dogumTarih;

    private String captcha;

    public String getTc() {
        return tc;
    }

    public void setTc(String tc) {
        this.tc = tc;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        /*"0 (555) 123 45 67" gibi girişler kabul edilir.*/
        this.telefon = TrMetin.telefonNormal(telefon);
    }

    public LocalDate getDogumTarih() {
        return dogumTarih;
    }

    public void setDogumTarih(LocalDate dogumTarih) {
        this.dogumTarih = dogumTarih;
    }

    public String getCaptcha() {
        return captcha;
    }

    public void setCaptcha(String captcha) {
        this.captcha = captcha;
    }
}
