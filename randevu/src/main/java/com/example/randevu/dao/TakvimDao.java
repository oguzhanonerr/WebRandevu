package com.example.randevu.dao;

import com.example.randevu.model.HekimCalismaSaatleri;
import com.example.randevu.takvim.IzinAralik;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Amaç Görev Doktorun hangi günlerde çalıştığını, hangi saatlerde çalıştığını, izin günlerini,resmi tatillerini öğrenmek
 * Neden Gerekli çünkü sistem şunlara cevap vermek zorunda Pazartesi çalışıyor mu çalışıyorsa kaç saat
 * Öğle arasında mı, resmi tatili mi,İzin günü mü bunları öğrenmezsek olmaz
 */
@Repository
public class TakvimDao {

    /*Veritabanından gelen bilgileri geçici olarak tutmak için bu yapıyı recordu oluşturduk*/
    private record Tatil(LocalDate tarih, String aciklama) {
    }

    /*Veritabanıyla iletişim kurmamızı kolaylaştıran sınıftır*/
    private final JdbcTemplate jdbcTemplate;

    /*Dependency Injection*/
    public TakvimDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Amaç Verilen Doktorun Çalışma Saatlerini Veritabanından getirmektir
     * long hekimId ile hangi doktorun çalışma saatlerinin getirileceğini belirler
     * Veritabanına gönderilecek sql sorgusu hazırlanıyor
     * SELECT ile hangi verileri çekeceğimizi yazıyoruz FROM ile Hangi tablodan olacağını belirliyoruz
     * WHERE ile en önemli yer burası HekimId = ? ile sadece Id'si gönderilen Doktor eşit olsun
     * AktifMi = 1 ile de aktif durumda olan gelsin diyoruz
     */
    public List<HekimCalismaSaatleri> calismaSaat(long hekimId) {
        String sql = """
                SELECT CalismaId,HekimId,Gun,BaslangicSaat,BitisSaat,OgleBaslangic,OgleBitis,SlotDakika,AktifMi
                FROM HekimCalismaSaatleri
                WHERE HekimId = ? AND AktifMi = 1
                """;

        /**
         * Veritabanından gelen bilgiler java nesnesine dönüyor
         * Burası tamamen gelen sql'i javaya dönüştürüyor
         * rs ResultSet demek veritabanından gelen satırları temsil eder
         * i sorgusu satır numarası
         */
        return jdbcTemplate.query(sql, (rs, i) -> new HekimCalismaSaatleri(
                rs.getLong("CalismaId"), rs.getLong("HekimId"), rs.getInt("Gun"),
                rs.getObject("BaslangicSaat", LocalTime.class), rs.getObject("BitisSaat", LocalTime.class),
                rs.getObject("OgleBaslangic", LocalTime.class), rs.getObject("OgleBitis", LocalTime.class),
                rs.getInt("SlotDakika"), rs.getBoolean("AktifMi")), hekimId);
    }

    /**
     * Amaç verilen tarihler arasında resmi tatilleri getirmektir
     * Map verileri anahtar değer şeklinde saklayan yapıdır
     * Anahtar tatilin tarihi, Değer açıklama
     * bas başlangıc son bitiş gibi düşün 1 kasım 30 kasım arası gibi
     */
    public Map<LocalDate, String> tatiller(LocalDate bas, LocalDate son) {
        /**
         * liste adında bir List metodu açtık içine sorgu atıyoruz SELECT ile
         * BETWEEN ? AND ? iki değer arasındaki sorguları alıyoruz
         */
        List<Tatil> liste = jdbcTemplate.query(
                "SELECT Tarih,Aciklama FROM ResmiTatil WHERE Tarih BETWEEN ? AND ?",
                (rs, i) -> new Tatil(rs.getObject("Tarih", LocalDate.class), rs.getString("Aciklama")),
                bas, son);
        Map<LocalDate, String> harita = new HashMap<>();
        liste.forEach(t -> harita.put(t.tarih(), t.aciklama()));
        return harita;
    }

    /**
     * Yukarıdaki mantıkla neredeyse aynı sistem vardır
     * Hekimİzin tablosundan Seçilen verilerin WHERE ile komuta bağlanması
     * BaslangicTarihi ve BitisTarihi içerisinde olmalıdır
     */
    public List<IzinAralik> izinler(long hekimId, LocalDate bas, LocalDate son) {
        String sql = """
                SELECT BaslangicTarih,BitisTarih,Neden
                FROM HekimIzin
                WHERE HekimId = ? AND BaslangicTarih <= ? AND BitisTarih >= ?
                """;
        return jdbcTemplate.query(sql, (rs, i) -> new IzinAralik(
                rs.getObject("BaslangicTarih", LocalDate.class),
                rs.getObject("BitisTarih", LocalDate.class),
                rs.getString("Neden")), hekimId, son, bas);
    }
}
