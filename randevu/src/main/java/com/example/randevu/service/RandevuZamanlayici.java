package com.example.randevu.service;

import com.example.randevu.dao.RandevuDao;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

@Component
public class RandevuZamanlayici {

    private final RandevuDao randevuDao;
    private final Clock clock;

    public RandevuZamanlayici(RandevuDao randevuDao, Clock clock) {
        this.randevuDao = randevuDao;
        this.clock = clock;
    }

    @Scheduled(fixedRate = 60000)
    public void suresiGecenRandevuKapat() {
        randevuDao.suresiGecenleriGuncelle(LocalDateTime.now(clock));
    }
}
