package com.example.randevu.service.auth;

import com.example.randevu.config.GuvenlikAnahtari;
import com.example.randevu.model.HastaModel;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

@Service
public class SmsOtpService {

    public static final String SESSION_KEY = "BEKLEYEN_SMS_OTP";
    private static final int TEKRAR_GONDERME_BEKLEME_SANIYE = 60;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final GuvenlikAnahtari guvenlikAnahtari;
    private final SmsGonderici smsGonderici;

    public SmsOtpService(GuvenlikAnahtari guvenlikAnahtari, SmsGonderici smsGonderici) {
        this.guvenlikAnahtari = guvenlikAnahtari;
        this.smsGonderici = smsGonderici;
    }

    public int toplamGecerlilikSaniye() {
        return guvenlikAnahtari.otpGecerlilikDakika() * 60;
    }

    public BekleyenOtpOturum olusturVeGonder(HastaModel hasta, String girilenTelefon, HttpSession session) {
        String kod = String.format("%06d", RANDOM.nextInt(1_000_000));
        Instant simdi = Instant.now();
        Instant sonGecerlilik = simdi.plus(Duration.ofMinutes(guvenlikAnahtari.otpGecerlilikDakika()));
        Instant tekrarZamani = simdi.plusSeconds(TEKRAR_GONDERME_BEKLEME_SANIYE);
        String maskeli = telefonuMaskele(girilenTelefon);

        BekleyenOtpOturum otpOturumu = new BekleyenOtpOturum(
                hasta,
                girilenTelefon,
                maskeli,
                kod,
                sonGecerlilik,
                tekrarZamani,
                guvenlikAnahtari.otpMaxDeneme()
        );

        session.setAttribute(SESSION_KEY, otpOturumu);

        String mesaj = String.format(
                "Randevu sistemi dogrulama kodunuz: %s (Bu kod %d dakika gecerlidir.)",
                kod,
                guvenlikAnahtari.otpGecerlilikDakika()
        );
        smsGonderici.gonder(girilenTelefon, mesaj);

        return otpOturumu;
    }

    public boolean tekrarGonder(HttpSession session) {
        BekleyenOtpOturum mevcut = mevcutOturum(session);
        if (mevcut == null || !mevcut.tekrarGonderilebilirMi()) {
            return false;
        }
        olusturVeGonder(mevcut.getHasta(), mevcut.getHamTelefon(), session);
        return true;
    }

    public BekleyenOtpOturum mevcutOturum(HttpSession session) {
        Object attr = session.getAttribute(SESSION_KEY);
        return (attr instanceof BekleyenOtpOturum otp) ? otp : null;
    }

    public void temizle(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
    }

    public DogrulamaSonucu dogrula(String girilenKod, HttpSession session) {
        BekleyenOtpOturum otp = mevcutOturum(session);
        if (otp == null) {
            return DogrulamaSonucu.OTURUM_YOK;
        }

        if (otp.suresiDolduMu()) {
            temizle(session);
            return DogrulamaSonucu.SURESI_DOLDU;
        }

        String temizKod = girilenKod != null ? girilenKod.trim() : "";
        if (otp.getKod().equals(temizKod)) {
            temizle(session);
            return DogrulamaSonucu.BASARILI;
        }

        otp.denemeAzalt();
        if (otp.getKalanDeneme() <= 0) {
            temizle(session);
            return DogrulamaSonucu.HAK_BITTI;
        }

        return DogrulamaSonucu.HATALI_KOD;
    }

    private String telefonuMaskele(String tel) {
        if (tel == null) return "05•• ••• •• ••";
        String rakamlar = tel.replaceAll("\\D", "");
        if (rakamlar.length() < 10) return "05•• ••• •• ••";
        String sonIki = rakamlar.substring(rakamlar.length() - 2);
        String bas = rakamlar.startsWith("0") ? rakamlar.substring(0, 2) : "0" + rakamlar.substring(0, 1);
        return bas + "•• ••• •• " + sonIki;
    }

    public enum DogrulamaSonucu {
        BASARILI,
        HATALI_KOD,
        SURESI_DOLDU,
        HAK_BITTI,
        OTURUM_YOK
    }
}