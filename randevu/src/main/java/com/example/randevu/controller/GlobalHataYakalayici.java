package com.example.randevu.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;


@ControllerAdvice
public class GlobalHataYakalayici {

    private static final Logger log = LoggerFactory.getLogger(GlobalHataYakalayici.class);

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String gecersizParametre(MethodArgumentTypeMismatchException e, HttpServletResponse response, Model model) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        model.addAttribute("kod", 400);
        model.addAttribute("baslik", "Geçersiz İstek");
        model.addAttribute("mesaj", "Girdiğiniz Adres veya Parametre Formatı Hatalı.");

        return "error";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public String sayfaBulunamadi(HttpServletResponse response, Model model) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute("kod", 404);
        model.addAttribute("baslik", "Sayfa Bulunamadı.");
        model.addAttribute("mesaj", "Aradığınız Sayfa Mevcut Değil veya Taşınmış,");

        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String genelHata(Exception e, HttpServletResponse response, Model model) {
        log.error("Beklenmeyen Uygulama Hatası: ", e);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("kod", 500);
        model.addAttribute("baslik", "Sistem Hatası");
        model.addAttribute("mesaj", "İşleminiz Sırasında Beklenmeyen Bir Hata Oluştu. Lütfen Daha Sonra Tekrar Deneyiniz.");

        return "error";
    }
}
