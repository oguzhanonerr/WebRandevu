package com.example.randevu.security;

import com.example.randevu.model.HastaModel;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Klasik Kullanıcı Adı + Şifre Sistemi Olmadığı İçin Girişi Biz Tamamlıyoruz
 * Spring Security'ye Bu Kişi Doğrulandı Diyip Oturuma Kayıt Ediyoruz
 *
 */

@Component
public class OturumAcici {

    private final SecurityContextRepository securityContextRepository;

    public OturumAcici(SecurityContextRepository securityContextRepository) {
        this.securityContextRepository = securityContextRepository;
    }

    public void ac(HastaModel hastaModel, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        servletRequest.getSession();
        servletRequest.changeSessionId();

        HastaPrincipal hastaPrincipal = new HastaPrincipal(hastaModel.hastaId(), hastaModel.ad() + " " + hastaModel.soyad());
        var kimlik = UsernamePasswordAuthenticationToken.authenticated(
                hastaPrincipal, null, List.of(new SimpleGrantedAuthority("ROLE_HASTA")));

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(kimlik);
        SecurityContextHolder.setContext(context);
        //Bundan Sonraki İsteklerde Hatırlanır
        securityContextRepository.saveContext(context, servletRequest, servletResponse);
    }
}
