package com.example.randevu.dao;

import com.example.randevu.model.RandevuDurum;
import com.example.randevu.model.RandevuModel;
import com.example.randevu.model.RandevuOzet;
import com.example.randevu.service.IsKuraliException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class RandevuDao {

    /**
     * - Randevu Bilgilerini Hekim,Klinik ve Kurum Tablolarıyla Birleştirerek
     * - JOIN ile Anlamlı Bir Özet Çıkarır. Yani RandevuId alsaydık sadece sayısal değerler gelirdi
     * - JOIN yapınca hekimdeki stringler geliyor önümüze
     */
    private static final String OZET_GOVDE = """
            r.RandevuId,r.RandevuTarihi,r.BaslangicSaat,r.BitisSaat,r.Durum,
            k.KlinikAdi,h.Unvan,h.Ad,h.Soyad,u.KurumAdi
            FROM Randevu r
            JOIN Hekim h ON h.HekimId = r.HekimId
            JOIN Klinik k ON k.KlinikId = r.KlinikId
            JOIN Kurum u ON u.KurumId = r.KurumId
            """;

    /**
     * - Veritabanından Gelen Unvanı Ad Soyad İle Birleştirir Tek Metne Çevirir Doç. Dr. Ahmet Yılmaz Gibi
     * - Veritabanından Gelen Bilgileri Alır Tarih Ve Saatleri Kendi Formatına Çevirir Aynı Şekilde Enumda
     * - rs SQL sorgusunda dönen satırlar; i ise O an işlenen satır numarasıdır
     */
    private static final RowMapper<RandevuOzet> OZET = (rs, i) -> {
        String unvan = rs.getString("Unvan");
        String hekim = ((unvan == null ? " " : unvan + " ") + rs.getString("Ad") + " " + rs.getString("Soyad")).trim();
        return new RandevuOzet(
                rs.getLong("RandevuId"),
                rs.getObject("RandevuTarihi", LocalDate.class),
                rs.getObject("BaslangicSaat", LocalTime.class),
                rs.getObject("BitisSaat", LocalTime.class),
                RandevuDurum.valueOf(rs.getString("Durum")),
                rs.getString("KlinikAdi"), hekim, rs.getString("KurumAdi"), false);
    };

    private final JdbcTemplate jdbcTemplate;

    public RandevuDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * - Veritabanına Yeni Bir Randevu Kaydeder
     * - OUTPUT INSERTED ise Kayıt Eklendikten Sonra Oluşan Id Değerini Döndürür
     * - Örneğin yeni randevu eklendi ve veritabanı bu randevuya 125 numarasını verdi.
     */
    public long ekle(RandevuModel m) {
        String sql = """
                INSERT INTO Randevu (HastaId,KurumId,KlinikId,HekimId,RandevuTarihi,BaslangicSaat,BitisSaat,Durum)
                OUTPUT INSERTED.RandevuId
                VALUES (?,?,?,?,?,?,?,?)
                """;

        Long id = jdbcTemplate.queryForObject(sql, Long.class, m.hastaId(), m.kurumId(), m.klinikId(), m.hekimId(),
                m.randevuTarihi(), Time.valueOf(m.baslangicSaat()), Time.valueOf(m.bitisSaat()), m.durum().name());

        return id == null ? 0l : id;
    }

    /**
     * - Hekimin Aktif Randevularının Başlangıcı
     * - HekimId = ? Sadece Seçilen Hekimin Randevularını Getirir
     * - Durum = 'Aktif' Sadece Aktif Olan Randevular Gelir
     * - BETWEEN ? AND ? Belirtilen Tarihler Arasında Getirir
     */
    public Set<LocalDateTime> doluBaslangiclar(long hekimId, LocalDate bas, LocalDate son) {
        String sql = """
                SELECT RandevuTarihi,BaslangicSaat FROM Randevu
                WHERE HekimId = ? AND Durum = 'AKTIF' AND RandevuTarihi BETWEEN ? AND ?
                """;

        /**
         - query-> Birden Fazla Satır Dönebilir
         - queryForObject-> Sadece Tek Bir Satır Döner
         */
        List<LocalDateTime> liste = jdbcTemplate.query(sql, (rs, i) ->
                        rs.getObject("RandevuTarihi", LocalDate.class).atTime(rs.getObject("BaslangicSaat", LocalTime.class)),
                hekimId, bas, son);

        return new HashSet<>(liste);
    }

    /**
     * - Hastanın Randevularını Listeler En Yenisi En Üstte
     */
    public List<RandevuOzet> hastaRandevulari(long hastaId) {
        return jdbcTemplate.query("SELECT TOP 300 " + OZET_GOVDE
                + "WHERE r.HastaId = ? ORDER BY r.RandevuTarihi DESC,r.BaslangicSaat DESC", OZET, hastaId);
    }

    /**
     * - Belirli Bir Randevuyu Bulmak
     * - Başkasının Randevusu Bulunamaz WHERE HastaId = ?
     * - .stream().findFirst(); kullanılırsa ilk eleman bulunur
     * - Eğer Kayıt Varsa Optional<RandevuOzet> İçerisinde Kayıt Bulur
     */
    public Optional<RandevuOzet> bul(long randevuId, long hastaId) {
        return jdbcTemplate.query("SELECT " + OZET_GOVDE + "WHERE r.randevuId = ? AND r.hastaId = ?", OZET, randevuId, hastaId)
                .stream().findFirst();
    }

    /**
     * - Randevuyu İptal Eder. Update Randevu Set Durum ile durum güncellemesi yaparak iptal eder
     * - SYSDATETIME İle Sql O an ki tarih ve zamanı otomatik kayıt eder
     * - WHERE RandevuId = ? ile Sadece Belirtilen Randevuyu Al
     * - HastaId = ? Randevunun Sahibi Olan Hastanın İşlem Yapmasına İzin Ver
     * - Durum = 'AKTIF' ve Sadece Aktif Randevunun İptal Edilmesine İzin Ver
     * - int olması sebebi etkilenen satır sayısını döndüreceğiz
     */
    public int iptalEt(long randevuId, long hastaId) {
        return jdbcTemplate.update("""
                UPDATE Randevu SET Durum='IPTAL',IptalZamani=SYSDATETIME()
                WHERE RandevuId = ? AND HastaId = ? AND Durum = 'AKTIF'
                """, randevuId, hastaId);
    }

    /**
     * - Hastanın Bugünden İtibaren Kaç Tane Aktif Randevusu Olduğunu Bulmaktır
     * - COUNT(*) İle Kayıt Sayısını Bulmak İçin Kullanılır
     * - queryForObject Tek Bir Kayıt Dönecek
     * - Integer.class İle Dönen Değerin Integer Türünde Olacağını Belirtir
     * - n değeri boşsa 0 dön doluysa n değerini döndür
     */
    public int aktifGelecekSayisi(long hastaId, LocalDateTime simdi) {
        Integer n = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM Randevu
                WHERE HastaId = ? AND Durum = 'AKTIF'
                  AND (RandevuTarihi > ?
                       OR (RandevuTarihi = ? AND BaslangicSaat >= CAST(? AS TIME)))
                """, Integer.class, hastaId, simdi.toLocalDate(), simdi.toLocalDate(), simdi.toLocalTime().withNano(0));

        return n == null ? 0 : n;
    }

    /**
     * - Hastanın Aynı Klinikte Gelecekte Aktif Bir Randevusu Olup Olmadığını Kontrol Eder
     * - 4 Koşul Vardır HastaId, KlinikId, Durumun Aktif olması ve Randevu Tarihinin Bugün ve Gelecek Tarihli olması
     * - sonuc yani n boş olmamalı ve en az bir kayıt olmalı n > 0
     */
    public boolean ayniKlinikteGelecekVarMi(long hastaId, long klinikId, LocalDateTime simdi) {
        Integer n = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM Randevu
                WHERE HastaId = ? AND KlinikId = ? AND Durum = 'AKTIF'
                  AND (RandevuTarihi > ?
                       OR (RandevuTarihi = ? AND BaslangicSaat >= CAST(? AS TIME)))
                """, Integer.class, hastaId, klinikId, simdi.toLocalDate(), simdi.toLocalDate(), simdi.toLocalTime().withNano(0));

        return n != null && n > 0;
    }

    /**
     * - Hastanın Aynı Gün ve Aynı Saatte Aktif Bir Randevusunun Bulunup Bulunamadığnı Kontrol Eder
     * - Sonuç Integer Türünde Dönecek
     * - HastaId, RandevuTarihi,Başlangıç Saati ve Durumunun Aktif Olması Gerekiyor
     * - n değeri boş olmamalı ve en az bir kayıt olmalıdır
     */
    public boolean ayniSaatVarMi(long hastaId, LocalDate tarih, LocalTime saat) {
        Integer n = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM Randevu
                WHERE HastaId = ? AND RandevuTarihi = ? AND BaslangicSaat = CAST(? AS TIME) AND Durum = 'AKTIF'
                """, Integer.class, hastaId, tarih, saat.withNano(0));

        return n != null && n > 0;
    }

    /**
     * - Hastanın Kaç Adet Gelmedi Durumunda Randevusu Olduğunu Bulmaktır
     * - Koşullar Hastanın bulunması Randevu Tarihinin Bugun ve İleri Tarih olması ve Durumun Gelmedi olması
     */
    public int sonGelmedi(long hastaId, LocalDate gelmedi) {
        Integer n = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM Randevu
                WHERE HastaId = ? AND Durum = 'GELMEDI' AND RandevuTarihi >= ?
                """, Integer.class, hastaId, gelmedi);

        return n == null ? 0 : n;
    }

    /**
     * Bitiş zamanının üzerinden 24 saat geçmiş ve hâlâ AKTIF kalmış (işaretlenmemiş)
     * randevuları GECMIS yapar. Personelin GELDI / GELMEDI olarak işaretlediği kayıtlara dokunmaz.
     */
    public int suresiGecenleriGuncelle(LocalDateTime simdi) {
        LocalDateTime sinirZaman = simdi.minusHours(24);
        return jdbcTemplate.update("""
                UPDATE Randevu
                SET Durum = 'GECMIS'
                WHERE Durum = 'AKTIF'
                  AND (RandevuTarihi < ?
                       OR (RandevuTarihi = ? AND BitisSaat <= CAST(? AS TIME)))
                """, sinirZaman.toLocalDate(), sinirZaman.toLocalDate(), sinirZaman.toLocalTime().withNano(0));
    }

    /**
     * - Aynı hastanın eşzamanlı (iki sekmeden aynı anda) randevu alma isteklerini sıraya sokar.
     * - Transaction bittiğinde (commit/rollback) kilit otomatik serbest kalır.
     */
    public void hastaKilitle(long hastaId) {
        org.springframework.jdbc.core.simple.SimpleJdbcCall call =
                new org.springframework.jdbc.core.simple.SimpleJdbcCall(jdbcTemplate)
                        .withProcedureName("sp_getapplock")
                        .withReturnValue();

        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("Resource", "randevu_hasta_" + hastaId);
        params.put("LockMode", "Exclusive");
        params.put("LockOwner", "Transaction");
        params.put("LockTimeout", 5000);
        params.put("DbPrincipal", "public");

        java.util.Map<String, Object> out = call.execute(params);
        Integer sonuc = (Integer) out.get("RETURN_VALUE");

        if (sonuc == null || sonuc < 0) {
            throw new IsKuraliException("Şu an başka bir randevu işleminiz devam ediyor, lütfen tekrar deneyin. (Kod: " + sonuc + ")");
        }
    }

    public int katilimDurumuGuncelle(long randevuId, RandevuDurum yeniDurum) {
        if (yeniDurum != RandevuDurum.GELDI && yeniDurum != RandevuDurum.GELMEDI) {
            throw new IllegalArgumentException("Sadece GELDI veya GELMEDI Durumu Atanabilir.");
        }

        return jdbcTemplate.update("""
                UPDATE Randevu
                SET Durum = ?
                WHERE RandevuId = ? AND Durum IN ('AKTIF','GECMIS')
                """, yeniDurum.name(), randevuId);
    }

    public List<RandevuOzet> hekimGunlukRandevulari(long hekimId, LocalDate tarih) {
        return jdbcTemplate.query("SELECT " + OZET_GOVDE
                + "WHERE r.HekimId = ? AND r.RandevuTarihi = ? ORDER BY r.BaslangicSaat ASC", OZET, hekimId, tarih);
    }
}