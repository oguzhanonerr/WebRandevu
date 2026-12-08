package com.example.randevu.controller;

import com.example.randevu.model.HekimModel;
import com.example.randevu.model.KlinikModel;
import com.example.randevu.security.HastaPrincipal;
import com.example.randevu.service.RandevuService;
import com.example.randevu.service.IsKuraliException;
import com.example.randevu.takvim.Slot;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Controller Alanıdır Verileri Get Post İle Ekrana Taşındığı Alandır
 * HTML sayfalarını gösteren bir köprüdür
 */
@Controller
public class RandevuController {

    private final RandevuService service;

    public RandevuController(RandevuService service) {
        this.service = service;
    }

    /**
     * Burada @GetMapping ile / ile yapılan HTTP Get isteklerini bu metoda yönlendirir
     * Model ekranda gösterilecek verileri HTML sayfasına taşır
     * model.addAttribute("klinikler", service.klinikler()); ile veri tabanında ki veriler ekrana çağırıldı
     * return "randevu" ile randevu sayfası render edilir ve ekrana basılır o sayfa
     */
    @GetMapping({"/", "/randevu"})
    public String randevuSayfa(Model model) {
        model.addAttribute("klinikler", service.klinikler());
        return "randevu";
    }

    /**
     * .@GetMapping ile klinik sayfasına ilgili klinikleri listeler @GetMapping("/klinik/{klinikId}") burasıyla
     * .@PathVariable ile kliniğin idsini urlden alır. Model kısmı aynı işlev
     * RedirectAttributes attributes kısmı kullanıcı işlemden sonra başa bir sayfaya yönlendirildiğinde
     * o sayfada tek seferlik gönderilecek başarı ve hata mesajlarını addFlashAttribute ile taşır
     */
    @GetMapping("/klinik/{klinikId}")
    public String hekimler(@PathVariable long klinikId, Model model, RedirectAttributes attributes) {
        KlinikModel klinikModel = service.klinik(klinikId).orElse(null);
        //Klinik var mı yok mu kontrolü yapılır eğer yoksa hata mesajı veriri addFlashAttribute ile
        //ana sayfaya yönlendirir yani randevu sayfasına
        if (klinikModel == null) {
            attributes.addFlashAttribute("hata", "Klinik Bulunamadı.");
            return "redirect:/randevu";
        }
        // Eğer bilgiler varsa o kliniğin bilgilerini ve o klinikte çalışan hekimlerin listesini alır ve
        // hekimler sayfasını açar
        model.addAttribute("klinik", klinikModel);
        model.addAttribute("hekimler", service.hekimler(klinikId));
        return "hekimler";
    }

    /**
     * .@GetMapping sistemi burada aynı hekim sayfasına ilgili hekimleri listeler
     * service ile ilgili hekimler çekildi
     * Sonrasında hekim var mı yok mu kontrolü yapılıyor eğer yoksa hata mesajı dönüyor ve
     * randevu sayfasını döndürüyor
     */
    @GetMapping("/hekim/{hekimId}")
    public String slot(@PathVariable long hekimId, Model model, RedirectAttributes attributes) {
        HekimModel hekimModel = service.hekim(hekimId).orElse(null);
        if (hekimModel == null) {
            attributes.addFlashAttribute("hata", "Doktor Bulunamadı.");
            return "redirect:/randevu";
        }
        // Burada service.musaitGunler(hekimId) kısmı ile doktorun önümüzdeki günlerdeki
        // müsait randevu saatlerini hesaplatır ve slot sayfasına yönlendirir
        model.addAttribute("hekim", hekimModel);
        model.addAttribute("gunler", service.musaitGunler(hekimId));
        return "slot";
    }

    /**
     * Kullanıcının seçtiği doktor ID'sini DateTimeFormat ile yyyy-MM-dd ve saati HH:mm ile alır.
     * Aynı şekilde bulma işlerini yapar
     * Slot kısmında uygun müsait slot var mı diye kontrol eder
     * eğer boşsa değilse kontorl eder ona hata mesajlarını döndürür uygun redirect eder
     * model ile de veriler HTML'e gönderiliyor
     * En sonda onay sayfasına yönlendirme yapılıyor
     */
    @GetMapping("/randevu/onay")
    public String onay(@RequestParam long hekimId,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih,
                       @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime saat,
                       Model model, RedirectAttributes attributes) {
        HekimModel hekimModel = service.hekim(hekimId).orElse(null);
        Slot slot = hekimModel == null ? null : service.musaitSlot(hekimId, tarih, saat).orElse(null);
        if (hekimModel == null || slot == null) {
            attributes.addFlashAttribute("hata", "Seçtiğiniz saat artık uygun değil. Lütfen başka bir saat seçin.");
            return hekimModel == null ? "redirect:/randevu" : "redirect:/hekim/" + hekimId;
        }
        model.addAttribute("hekim", hekimModel);
        model.addAttribute("slot", slot);
        model.addAttribute("tarih", tarih);

        return "onay";
    }

    /**
     * Burası @PostMapping veri tabanı değiştiren kısımdır
     * Burası kullanıcı randevu onaylaya basınca çalışır
     * Ranevu onaylamak için giriş yapmış hasta gerek HastaPrincipal ile verileri aldık
     * long hekimId gibi diğer tarih saat formatlarını aldık
     */
    @PostMapping("/randevu/al")
    public String al(@AuthenticationPrincipal HastaPrincipal principal,
                     @RequestParam long hekimId,
                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih,
                     @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime saat,
                     Model model, RedirectAttributes attributes) {
        // Giriş yapan hastanın id'si service.randevuAl metoduna gönderilir
        // Try catch içide eğer başarılıysa başarı mesajı döner ve randevu sayfasına yönlendirilir
        // Değilse hata mesajı döner ve olduğu sayfaya döner
        try {
            service.randevuAl(hekimId, principal.hastaId(), tarih, saat);
            attributes.addFlashAttribute("basarili", "Randevunuz Başarıyla Oluşturulmuştur.");
            return "redirect:/randevu";
        } catch (IsKuraliException e) {
            attributes.addFlashAttribute("hata", e.getMessage());
            return "redirect:/hekim/" + hekimId;
        }
    }

    /**
     * Randevu iptal etme kısmıdır. Randevu İptal butonuna basınca iptal olmasını sağlayan metodun yapısı
     * Aynı şekilde HastaPrincipal ile giriş yapmış hastanın bilgilerini alıp sadece o hasta üzerinde işlem yapılması sağlanır
     * eğer başarılıysa başarı kodu açıklaması değilse hata kodu ve açıklaması
     * return ile randevu sayfası yönlendirmesi oluyor
     */
    @PostMapping("/randevu/{randevuId}/iptal")
    public String iptal(@AuthenticationPrincipal HastaPrincipal principal,
                        @PathVariable long randevuId,
                        RedirectAttributes attributes) {
        try {
            service.iptalEt(principal.hastaId(), randevuId);
            attributes.addFlashAttribute("basarili", "Randevu Başarıyla İptal Edildi");
        } catch (IsKuraliException e) {
            attributes.addFlashAttribute("hata", e.getMessage());
        }
        return "redirect:/randevu";
    }
}
