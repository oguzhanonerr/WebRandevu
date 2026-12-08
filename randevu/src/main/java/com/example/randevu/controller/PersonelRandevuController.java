package com.example.randevu.controller;

import com.example.randevu.model.RandevuDurum;
import com.example.randevu.service.IsKuraliException;
import com.example.randevu.service.RandevuService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/personel")
public class PersonelRandevuController {

    private final RandevuService service;

    public PersonelRandevuController(RandevuService service) {
        this.service = service;
    }

    /**
     * Personel ekranı: Klinik, Hekim ve Tarih seçimine göre günlük randevu listesini gösterir.
     */
    @GetMapping("/randevular")
    public String gunlukRandevular(
            @RequestParam(required = false) Long klinikId,
            @RequestParam(required = false) Long hekimId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih,
            Model model) {
        LocalDate seciliTarih = (tarih != null) ? tarih : LocalDate.now();
        model.addAttribute("klinikler", service.klinikler());
        model.addAttribute("seciliKlinikId", klinikId);
        model.addAttribute("seciliHekimId", hekimId);
        model.addAttribute("seciliTarih", seciliTarih);

        if (klinikId != null) {
            model.addAttribute("hekimler", service.hekimler(klinikId));
        }
        if (hekimId != null) {
            model.addAttribute("randevular", service.hekimGunlukRandevulari(hekimId, seciliTarih));
        }

        return "personel-randevular";
    }

    /**
     * Personelin "Geldi" veya "Gelmedi" butonuna basmasıyla tetiklenir.
     */
    @PostMapping("/randevular/{randevuId}/katilim")
    public String katilimGuncelle(
            @PathVariable long randevuId,
            @RequestParam RandevuDurum durum,
            @RequestParam(required = false) Long klinikId,
            @RequestParam(required = false) Long hekimId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih,
            RedirectAttributes attributes) {
        try {
            service.katilimIsaretle(randevuId, durum);
            attributes.addFlashAttribute("basarili", "Randevu durumu '" + durum.name() + "' olarak güncellendi.");
        } catch (IsKuraliException e) {
            attributes.addFlashAttribute("hata", e.getMessage());
        }

        String redirectUrl = "redirect:/personel/randevular?tarih=" + (tarih != null ? tarih : LocalDate.now());
        if (klinikId != null) redirectUrl += "&klinikId=" + klinikId;
        if (hekimId != null) redirectUrl += "&hekimId=" + hekimId;

        return redirectUrl;
    }
}
