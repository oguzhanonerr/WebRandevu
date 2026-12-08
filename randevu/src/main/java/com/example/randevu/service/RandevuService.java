package com.example.randevu.service;

import com.example.randevu.config.RandevuKurallari;
import com.example.randevu.dao.KatalogDao;
import com.example.randevu.dao.RandevuDao;
import com.example.randevu.dao.TakvimDao;
import com.example.randevu.model.*;
import com.example.randevu.takvim.GunSlotlari;
import com.example.randevu.takvim.Slot;
import com.example.randevu.takvim.SlotHesaplayici;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class RandevuService {

    /**
     * Temel Yapı ve Genel Bağımlılıklardır
     * Sistemin Çalışması İşleyişin Yürümesi İçin Gerekli Dışarıdan Aldığı Bileşenlerdir
     */
    private final KatalogDao katalogDao; // Aktif Klinik ve Doktorları Veritabanından çeker
    private final TakvimDao takvimDao; // Doktor Çalışma Saatini, İzinlerini, Resmi Tatilleri Getirir
    private final RandevuDao randevuDao; // Mevcut Randevu Sorgular, Ekleme Çıkarma Yapar
    private final RandevuKurallari kurallar; // Randevu Ayarlarını Tutar. Kaç Gün Sonrasına Randevu Alınır, İptal Edilir Gibi
    private final Clock clock; // Sistemin Saatini İfade Eder.

    /**
     * Constructor Dependency Incejtion Kısmıdır. Bağımlılıkları Tanımlar
     */
    public RandevuService(KatalogDao katalogDao, TakvimDao takvimDao, RandevuDao randevuDao, RandevuKurallari kurallar, Clock clock) {
        this.katalogDao = katalogDao;
        this.takvimDao = takvimDao;
        this.randevuDao = randevuDao;
        this.kurallar = kurallar;
        this.clock = clock;
    }


    /**
     * Veri tabanı aktif Klinikleri ve o kliniklere bağlı aktif Doktorları getirir
     * katalogDao bileşeni ile veriler veri tabanından çekildi
     */
    public List<KlinikModel> klinikler() {
        return katalogDao.aktifKlinik();
    }

    public Optional<KlinikModel> klinik(long klinikId) {
        return katalogDao.klinik(klinikId);
    }

    public List<HekimModel> hekimler(long klinikId) {
        return katalogDao.aktifHekim(klinikId);
    }

    public Optional<HekimModel> hekim(long hekimId) {
        return katalogDao.hekim(hekimId);
    }

    public String kurumAdi() {
        return katalogDao.ilkKurumAdi().orElse("Hasta Randevu Sistemi.");
    }

    /**
     * Bir Doktorun önümüzdeki günlerdeki boş randevu saatlerini(slotalrını) hesaplar
     * slotHesaplayici adlı yardımcı sınıfa şunlar gider bugünün tarihinden ve kaç günlük tarih gösterileceği
     * Doktor normal çalışma saati, resmi tatil ve doktorun izinli olduğu
     * Doktroun Dolmuş Olan Randevu Saatleri
     * simdi.plusMinutes(kurallar.onceDakika()) ile şu andan itibaren X dakika sonrasının randevuya
     * açık olmasını sağlar Örneğin randevu 15 dakika sonra seçilemez gibi
     */
    public List<GunSlotlari> musaitGunler(long hekimId) {
        LocalDateTime simdi = LocalDateTime.now(clock);
        LocalDate ilk = simdi.toLocalDate();
        return gunAraligiSlotlari(hekimId, ilk, kurallar.gorunurGunSayisi(), simdi);
    }

    /**
     * Kullanıcının Seçtiği Belirlediği saatin tarihin gerçekten boş olup olmadığını kontrol eder
     */
    public Optional<Slot> musaitSlot(long hekimId, LocalDate tarih, LocalTime saat) {
        LocalDateTime simdi = LocalDateTime.now(clock);
        LocalDate ilk = simdi.toLocalDate();
        LocalDate son = ilk.plusDays(kurallar.gorunurGunSayisi() - 1);

        // Seçilen tarih izin verilen randevu penceresinin dışındaysa DB'ye hiç gitme
        if (tarih.isBefore(ilk) || tarih.isAfter(son)) {
            return Optional.empty();
        }

        return gunAraligiSlotlari(hekimId, tarih, 1, simdi).stream()
                .flatMap(g -> g.slotlar().stream())
                .filter(s -> s.baslangic().equals(saat))
                .findFirst();
    }

    /**
     * En Kritik yerdir @Transactional kullanılarak bir hata olursa veri tabanına yarım yamalak kayıt yapılmaz her şey geri alınır
     */
    @Transactional
    public long randevuAl(long hekimId, long hastaId, LocalDate tarih, LocalTime saat) {

        // Aynı hastanın eşzamanlı isteklerini sıraya sok (TOCTOU yarış durumunu önler)
        randevuDao.hastaKilitle(hastaId);

        // Hekim kontrolü ve saat uygunluğu kontrolü ediliyor
        HekimModel hekimModel = katalogDao.hekim(hekimId)
                .orElseThrow(() -> new IsKuraliException("Hekim bulunamadı veya şu an randevuya kapalı."));

        Slot slot = musaitSlot(hekimId, tarih, saat)
                .orElseThrow(() -> new IsKuraliException("Seçtiğiniz saat artık uygun değil. Lütfen başka bir saat seçin."));

        LocalDateTime simdi = LocalDateTime.now(clock);
        LocalDate bugun = simdi.toLocalDate();

        // Kara Liste olayı vardır eğer randevuya gelmez ise belirli gün içerisinde randevu alamıyor
        int gelmedi = randevuDao.sonGelmedi(hastaId, bugun.minusDays(kurallar.gelmediPencereGun()));
        if (gelmedi >= kurallar.gelmemeLimit()) {
            throw new IsKuraliException("Son " + kurallar.gelmediPencereGun() + " gün içinde " + gelmedi
                    + " randevuya gelmediğiniz için geçici olarak randevu alamazsınız.");
        }

        // Maksimum randevu alma limiti vardır çok fazla varsa yenisini alamaz
        if (randevuDao.aktifGelecekSayisi(hastaId, simdi) >= kurallar.maxAktifGunSayisi()) {
            throw new IsKuraliException("En fazla " + kurallar.maxAktifGunSayisi()
                    + " aktif randevunuz olabilir, yeni randevu için birini iptal edin.");
        }

        // Hastanın aynı klinikte aktif randevusu varsa yenisini aldırmaz
        if (randevuDao.ayniKlinikteGelecekVarMi(hastaId, hekimModel.klinikId(), simdi)) {
            throw new IsKuraliException(hekimModel.klinikAdi() + " kliniğinde aktif randevunuz vardır."
                    + " Yenisi için aktif randevunuzun geçmesi gerekiyor.");
        }

        // Çakışma kontrolü vardır. Eğer aynı saatte başka klinikte randevusu varsa alamaz çünkü
        // Kişi aynı anda başka yerde bulunamaz
        if (randevuDao.ayniSaatVarMi(hastaId, tarih, slot.baslangic())) {
            throw new IsKuraliException("Aynı Gün ve saatte başka randevunuz vardır.");
        }

        // Tüm Kurallar geçelirse veri tabanına AKTIF Olarak kayıt edilir
        // DuplicateKeyException ile iki hasta aynı anda milisaniyeler içerisinde aynı doktorun
        // aynı saatine randevu isteği atarsa veri tabanı ikinci isteği reddeder
        try {
            return randevuDao.ekle(new RandevuModel(
                    0L,
                    hastaId,
                    hekimId,
                    hekimModel.klinikId(),
                    hekimModel.kurumId(),
                    tarih,
                    slot.baslangic(),
                    slot.bitis(),
                    RandevuDurum.AKTIF
            ));
        } catch (DuplicateKeyException e) {
            throw new IsKuraliException("Bu Saat Başka Bir Hasta Tarafından Alındı, Lütfen Başka Bir Tarih Seçiniz.");
        }
    }

    /**
     * Randevu iptal işleminin olduğu yerdir void ile geriye bir şey döndürmeyeceğiz
     * bul ile randvu buluyoruz ilk etapta sahiplik işlemi gibi o hastaya ait olup olmadığını buluyoruz
     * Randevu Durumunun aktif olup olmadığına bakıyoruz iptal edilen randevu iptal edilemez
     */
    @Transactional
    public void iptalEt(long hastaId, long randevuId) {
        RandevuOzet ozet = randevuDao.bul(randevuId, hastaId)
                .orElseThrow(() -> new IsKuraliException("Randevu Bulunamadı,"));

        if (ozet.durum() != RandevuDurum.AKTIF) {
            throw new IsKuraliException("Bu Randevu Zaten İptal Edilmiş veya Sonuçlanmış.");
        }

        // Burada yaptığımız sistem randevunun başlamasına az kaldıysa randevu iptal edilemez
        LocalDateTime sinir = LocalDateTime.now(clock).plusHours(kurallar.iptalIcinSaat());
        if (sinir.isAfter(ozet.baslangicZamani())) {
            throw new IsKuraliException("Randevu Saatine " + kurallar.iptalIcinSaat()
                    + " Saatten Az Kaldığı İçin İptal Edilemez.");
        }

        //Veritabanında iptal işlemi gerçekleştirilir. Eğer o esnada başka bir işlemle
        // durum değişmişse (== 0 dönerse) kullanıcıya sayfayı yenilemesi söylenir.
        if (randevuDao.iptalEt(randevuId, hastaId) == 0) {
            throw new IsKuraliException("Randevu İptal Edilemedi Sayfa Yenileyip Tekrar Deneyiniz.");
        }
    }

    public RandevuPanel panel(long hastaId) {
        LocalDateTime simdi = LocalDateTime.now(clock);
        List<RandevuOzet> hepsi = randevuDao.hastaRandevulari(hastaId);

        List<RandevuOzet> gelecek = new java.util.ArrayList<>(hepsi.stream()
                .filter(r -> r.durum() == RandevuDurum.AKTIF && !r.baslangicZamani().isBefore(simdi))
                .map(r -> {
                    boolean iptalSuresi = !simdi.plusHours(kurallar.iptalIcinSaat()).isAfter(r.baslangicZamani());
                    return r.iptal(iptalSuresi);
                })
                .toList());
        Collections.reverse(gelecek);

        List<RandevuOzet> gecmis = hepsi.stream()
                .filter(r -> r.durum() != RandevuDurum.AKTIF || r.baslangicZamani().isBefore(simdi))
                .toList();

        return new RandevuPanel(gelecek, gecmis);
    }

    private List<GunSlotlari> gunAraligiSlotlari(long hekimId, LocalDate baslangic, int gunSayisi, LocalDateTime simdi) {
        LocalDate bitis = baslangic.plusDays(gunSayisi - 1);

        return SlotHesaplayici.hesapla(
                baslangic,
                gunSayisi,
                takvimDao.calismaSaat(hekimId),
                takvimDao.tatiller(baslangic, bitis),
                takvimDao.izinler(hekimId, baslangic, bitis),
                randevuDao.doluBaslangiclar(hekimId, baslangic, bitis),
                simdi.plusMinutes(kurallar.onceDakika())
        );
    }

    /**
     * Personel/Hekim ekranı için seçilen hekimin ilgili tarihteki randevularını getirir.
     */
    public List<RandevuOzet> hekimGunlukRandevulari(long hekimId, LocalDate tarih) {
        return randevuDao.hekimGunlukRandevulari(hekimId, tarih);
    }

    /**
     * Personel tarafından hastanın randevuya katılım durumunu (GELDI / GELMEDI) işaretler.
     */
    @Transactional
    public void katilimIsaretle(long randevuId, RandevuDurum durum) {
        if (durum != RandevuDurum.GELDI && durum != RandevuDurum.GELMEDI) {
            throw new IsKuraliException("Geçersiz katılım durumu.");
        }
        int guncellenen = randevuDao.katilimDurumuGuncelle(randevuId, durum);
        if (guncellenen == 0) {
            throw new IsKuraliException("Randevu bulunamadı veya durumu güncellenemez (iptal edilmiş olabilir).");
        }
    }
}
