package com.example.randevu.service.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class SmsGondericiImpl implements SmsGonderici {

    private static final Logger log = LoggerFactory.getLogger(SmsGondericiImpl.class);

    @Override
    public void gonder(String telefon, String mesaj) {
        log.info("==========================================");
        log.info("SMS GÖNDERİMİ -> Alıcı: {}", telefon);
        log.info("Mesaj: {}", mesaj);
        log.info("==========================================");
    }
}
