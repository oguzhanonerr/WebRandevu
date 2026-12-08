package com.example.randevu.service.auth;

import com.example.randevu.config.RandevuKurallari;
import com.example.randevu.dao.HastaDao;
import com.example.randevu.model.HastaModel;
import com.example.randevu.util.TrMetin;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class KimlikDogrulamaServiceImpl implements KimlikDogrulamaService {

    private final HastaDao hastaDao;
    private final TcHasher tcHasher;
    private final RandevuKurallari randevuKurallari;

    public KimlikDogrulamaServiceImpl(HastaDao hastaDao, TcHasher tcHasher, RandevuKurallari randevuKurallari) {
        this.hastaDao = hastaDao;
        this.tcHasher = tcHasher;
        this.randevuKurallari = randevuKurallari;
    }

    @Override
    public Optional<HastaModel> dogrulama(KimlikBilgisi b) {
        String hash = tcHasher.hash(b.tc());
        Optional<HastaModel> model = hastaDao.getTcHash(hash);

        if (model.isPresent()) {
            HastaModel h = model.get();

            boolean match = h.aktifMi()
                    && TrMetin.esit(h.ad(), b.ad())
                    && TrMetin.esit(h.soyad(), b.soyad())
                    && Objects.equals(h.dogumTarihi(), b.dogumTarihi())
                    && Objects.equals(h.telefon(), b.telefon());
            return match ? model : Optional.empty();
        }

        if (!randevuKurallari.otomatikKayit()) {
            return Optional.empty();
        }

        try {
            long id = hastaDao.kaydet(TrMetin.duzenle(b.ad()), TrMetin.duzenle(b.soyad()),
                    b.telefon(), b.dogumTarihi(), hash);
            return hastaDao.getByIdHasta(id);
        } catch (DuplicateKeyException e) {
            // Aynı TC ile iki istek aynı anda ilk kez geldi: biri kazandı, ikincisi yenisini bulsun.
            return hastaDao.getTcHash(hash)
                    .filter(h -> TrMetin.esit(h.ad(), b.ad()) && TrMetin.esit(h.soyad(), b.soyad()));
        }
    }
}
