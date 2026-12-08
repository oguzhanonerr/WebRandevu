package com.example.randevu.controller;

import com.example.randevu.form.LoginForm;
import com.example.randevu.security.HastaPrincipal;
import com.example.randevu.security.OturumAcici;
import com.example.randevu.service.auth.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.time.Instant;

@Controller
public class AuthController {

    private static final String GENEL_HATA = "Bilgileriniz Doğrulanamadı Lütfen Sonra Tekrar Deneyiniz.";
    private static final String ENGEL_HATA = "Çok Fazla Hatalı Deneme Yaptınız. Bir Süre Sonra Tekrar Deneyiniz.";

    @Value("${google.recaptcha.site-key}")
    private String recaptchaSiteKey;

    private final KimlikDogrulamaService kimlikDogrulamaService;
    private final TcHasher tcHasher;
    private final CaptchaService captchaService;
    private final DenemeSayaci denemeSayaci;
    private final OturumAcici oturumAcici;
    private final SmsOtpService smsOtpService;

    public AuthController(KimlikDogrulamaService kimlikDogrulamaService, TcHasher tcHasher,
                          CaptchaService captchaService,
                          DenemeSayaci denemeSayaci, OturumAcici oturumAcici,
                          SmsOtpService smsOtpService) {
        this.kimlikDogrulamaService = kimlikDogrulamaService;
        this.tcHasher = tcHasher;
        this.captchaService = captchaService;
        this.denemeSayaci = denemeSayaci;
        this.oturumAcici = oturumAcici;
        this.smsOtpService = smsOtpService;
    }

    @GetMapping("/login")
    public String loginSayfa(@AuthenticationPrincipal HastaPrincipal hastaPrincipal, Model model) {
        if (hastaPrincipal != null) {
            return "redirect:/randevu";
        }
        model.addAttribute("loginForm", new LoginForm());
        model.addAttribute("cb", System.nanoTime());
        model.addAttribute("recaptchaSiteKey", recaptchaSiteKey);
        return "login";
    }

    @PostMapping("/login")
    public String giris(@Valid @ModelAttribute("loginForm") LoginForm loginForm, BindingResult bindingResult,
                        HttpServletRequest httpServletRequest,
                        Model model) {
        model.addAttribute("cb", System.nanoTime());
        model.addAttribute("recaptchaSiteKey", recaptchaSiteKey);

        String ipAnahtar = "ip:" + httpServletRequest.getRemoteAddr();

        if (denemeSayaci.engelliMi(ipAnahtar)) {
            bindingResult.reject("engelli", ENGEL_HATA);
            return "login";
        }

        if (bindingResult.hasErrors()) {
            return "login";
        }

        String tcAnahtar = "tc:" + tcHasher.hash(loginForm.getTc());
        if (denemeSayaci.engelliMi(ipAnahtar) || denemeSayaci.engelliMi(tcAnahtar)) {
            bindingResult.reject("engelli", ENGEL_HATA);
            return "login";
        }

        boolean isHuman = captchaService.verifyCaptcha(loginForm.getCaptcha());
        if (!isHuman) {
            bindingResult.rejectValue("captcha", "error.captcha", "Güvenlik Doğrulaması Başarısız Oldu.");
            return "login";
        }

        var hasta = kimlikDogrulamaService.dogrulama(new KimlikBilgisi(
                loginForm.getTc(), loginForm.getAd(), loginForm.getSoyad(),
                loginForm.getDogumTarih(), loginForm.getTelefon()));

        if (hasta.isEmpty()) {
            denemeSayaci.basarisizKaydet(ipAnahtar);
            denemeSayaci.basarisizKaydet(tcAnahtar);
            bindingResult.reject("kimlik", GENEL_HATA);
            return "login";
        }

        denemeSayaci.sifirla(tcAnahtar);
        denemeSayaci.sifirla(ipAnahtar);

        // Kimlik doğru -> Oturumu henüz açma, SMS OTP oluştur ve doğrulama ekranına yönlendir
        HttpSession session = httpServletRequest.getSession(true);
        smsOtpService.olusturVeGonder(hasta.get(), loginForm.getTelefon(), session);

        return "redirect:/login/dogrula";
    }

    @GetMapping("/login/dogrula")
    public String otpSayfa(@AuthenticationPrincipal HastaPrincipal hastaPrincipal,
                           HttpSession session,
                           Model model) {
        if (hastaPrincipal != null) {
            return "redirect:/randevu";
        }

        BekleyenOtpOturum otp = smsOtpService.mevcutOturum(session);
        if (otp == null || otp.suresiDolduMu()) {
            smsOtpService.temizle(session);
            return "redirect:/login";
        }

        Instant simdi = Instant.now();
        long kalanSaniye = Math.max(0, Duration.between(simdi, otp.getSonGecerlilik()).getSeconds());
        long tekrarKalanSaniye = Math.max(0, Duration.between(simdi, otp.getTekrarGondermeZamani()).getSeconds());

        model.addAttribute("maskeliTelefon", otp.getMaskeliTelefon());
        model.addAttribute("kalanSaniye", kalanSaniye);
        model.addAttribute("toplamSaniye", smsOtpService.toplamGecerlilikSaniye());
        model.addAttribute("tekrarKalanSaniye", tekrarKalanSaniye);
        model.addAttribute("kalanDeneme", otp.getKalanDeneme());
        return "otp-dogrula";
    }

    @PostMapping("/login/dogrula")
    public String otpDogrula(@RequestParam("kod") String kod,
                             HttpServletRequest request,
                             HttpServletResponse response,
                             RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return "redirect:/login";
        }

        BekleyenOtpOturum otp = smsOtpService.mevcutOturum(session);
        if (otp == null) {
            return "redirect:/login";
        }

        var hasta = otp.getHasta();
        SmsOtpService.DogrulamaSonucu sonuc = smsOtpService.dogrula(kod, session);

        return switch (sonuc) {
            case BASARILI -> {
                oturumAcici.ac(hasta, request, response);
                yield "redirect:/randevu";
            }
            case HATALI_KOD -> {
                redirectAttributes.addFlashAttribute("otpHata",
                        "Girdiğiniz doğrulama kodu hatalı. Kalan hakkınız: " + otp.getKalanDeneme());
                yield "redirect:/login/dogrula";
            }
            case SURESI_DOLDU -> {
                redirectAttributes.addFlashAttribute("otpSureDoldu",
                        "Doğrulama kodunun süresi doldu. Lütfen tekrar giriş yapınız.");
                yield "redirect:/login";
            }
            case HAK_BITTI -> {
                redirectAttributes.addFlashAttribute("otpHakBitti",
                        "Çok fazla hatalı kod girdiniz. Lütfen bilgilerinizi yeniden doğrulayınız.");
                yield "redirect:/login";
            }
            case OTURUM_YOK -> "redirect:/login";
        };
    }

    @PostMapping("/login/dogrula/tekrar")
    public String otpTekrarGonder(HttpSession session, RedirectAttributes redirectAttributes) {
        BekleyenOtpOturum otp = smsOtpService.mevcutOturum(session);
        if (otp == null) {
            return "redirect:/login";
        }

        if (smsOtpService.tekrarGonder(session)) {
            redirectAttributes.addFlashAttribute("otpBilgi", "Yeni doğrulama kodu telefonunuza gönderildi.");
        }
        return "redirect:/login/dogrula";
    }
}