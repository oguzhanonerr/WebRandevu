package com.example.randevu.controller;

import com.example.randevu.security.HastaPrincipal;
import com.example.randevu.service.RandevuService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SayfaOrtakVeri {
    private final RandevuService service;

    public SayfaOrtakVeri(RandevuService service) {
        this.service = service;
    }

    @ModelAttribute
    public void ortakVeri(HttpServletRequest request,
                          @AuthenticationPrincipal HastaPrincipal principal,
                          Model model) {
        if (principal == null) {
            return;
        }

        // Sadece sayfa gösteren GET isteklerinde çalıştır (POST yönlendirmelerini atla)
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return;
        }

        // JSON / AJAX isteklerinde HTML render edilmediği için panel sorgusu atma
        String accept = request.getHeader("Accept");
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith) ||
                (accept != null && accept.contains("application/json") && !accept.contains("text/html"))) {
            return;
        }

        var panel = service.panel(principal.hastaId());
        model.addAttribute("adSoyad", principal.adSoyad());
        model.addAttribute("gelecek", panel.gelecek());
        model.addAttribute("gecmis", panel.gecmis());
    }
}