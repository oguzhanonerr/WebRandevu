package com.example.randevu.service.auth;

import com.example.randevu.config.GuvenlikAnahtari;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DenemeSayaciImpl implements DenemeSayaci {

    private record Kayit(int sayi, Instant ilk) {
    }

    private final ConcurrentHashMap<String, Kayit> kayitlar = new ConcurrentHashMap<>();
    private final int maxDeneme;
    private final Duration duration;
    private final Clock clock;

    public DenemeSayaciImpl(GuvenlikAnahtari guvenlikAnahtari, Clock clock) {
        this.maxDeneme = guvenlikAnahtari.maxDeneme();
        this.duration = Duration.ofMinutes(guvenlikAnahtari.engelDakika());
        this.clock = clock;
    }

    @Override
    public boolean engelliMi(String anahtar) {
        Kayit kayit = kayitlar.get(anahtar);
        if (kayit == null) {
            return false;
        }
        if (suresiDoldu(kayit)) {
            kayitlar.remove(anahtar, kayit);
            return false;
        }
        return kayit.sayi >= maxDeneme;
    }

    @Override
    public void basarisizKaydet(String anahtar) {
        Instant simdi = clock.instant();
        kayitlar.compute(anahtar, (a, k) ->
                (k == null || suresiDoldu(k)) ? new Kayit(1, simdi) : new Kayit(k.sayi + 1, k.ilk()));
        if (kayitlar.size() > 10_000) {
            kayitlar.values().removeIf(this::suresiDoldu);
        }
    }

    @Override
    public void sifirla(String anahtar) {
        kayitlar.remove(anahtar);
    }

    private boolean suresiDoldu(Kayit kayit) {
        return clock.instant().isAfter(kayit.ilk().plus(duration));
    }
}
