package com.example.randevu.dao;

import com.example.randevu.model.HekimModel;
import com.example.randevu.model.KlinikModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Sık Değişmeyen Veriler Klinikler ve Hekimler İlerde Redis cache eklemesi buraya
 */

@Repository
public class KatalogDao {

    /*Veritabanındaki RowMapper İle Kolon İsimlerini Alıyoruz*/
    private static final RowMapper<KlinikModel> KLINIK = (rs, i) -> new KlinikModel(
            rs.getLong("KlinikId"), rs.getLong("KurumId"), rs.getString("KlinikAdi"),
            rs.getString("Aciklama"), rs.getString("KurumAdi"), rs.getBoolean("AktifMi"));

    private static final RowMapper<HekimModel> HEKIM = (rs, i) -> new HekimModel(
            rs.getLong("HekimId"), rs.getLong("KlinikId"), rs.getLong("KurumId"),
            rs.getString("Ad"), rs.getString("Soyad"), rs.getString("Unvan"),
            rs.getString("KlinikAdi"), rs.getString("KurumAdi"), rs.getBoolean("AktifMi"));

    /**
     * Listeleme Klinik ve Hekimlerin Listelenmesidir.
     * Listeleme İçin Hem Kliniğin Hem Kurumun Aktif Olması Gerek
     */
    private static final String KLINIK_SQL = """
            SELECT k.KlinikId, k.KurumId, k.KlinikAdi, k.Aciklama, u.KurumAdi, k.AktifMi
            FROM Klinik k 
            JOIN Kurum u ON u.KurumId = k.KurumId
            WHERE k.AktifMi = 1 AND u.AktifMi = 1
            """;

    private static final String HEKIM_SQL = """
            SELECT h.HekimId, h.KlinikId, k.KurumId, h.Ad, h.Soyad, h.Unvan, k.KlinikAdi, u.KurumAdi, h.AktifMi
            FROM Hekim h
            JOIN Klinik k ON k.KlinikId = h.KlinikId
            JOIN Kurum u ON u.KurumId = k.KurumId
            WHERE h.AktifMi = 1 AND k.AktifMi = 1 AND u.AktifMi = 1
            """;

    private final JdbcTemplate jdbcTemplate;

    public KatalogDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Aktif Klinikleri Listeler Id bilinen Kliniği Detaylarını Listeler
     * Kliniğe Atanmış Hekimleri Listeler
     * Belirli Bir Doktorun Profilini Listeler
     */
    public List<KlinikModel> aktifKlinik() {
        return jdbcTemplate.query(KLINIK_SQL + "ORDER BY k.KlinikId, u.KurumId", KLINIK);
    }

    public Optional<KlinikModel> klinik(long klinikId) {
        return jdbcTemplate.query(KLINIK_SQL + "AND k.KlinikId = ?", KLINIK, klinikId).stream().findFirst();
    }

    public List<HekimModel> aktifHekim(long klinikId) {
        return jdbcTemplate.query(HEKIM_SQL + "AND h.KlinikId = ? ORDER BY h.Soyad,h.Ad", HEKIM, klinikId);
    }

    public Optional<HekimModel> hekim(long hekimId) {
        return jdbcTemplate.query(HEKIM_SQL + "AND h.HekimId = ?", HEKIM, hekimId).stream().findFirst();
    }

    public Optional<String> ilkKurumAdi() {
        return jdbcTemplate.query("SELECT TOP 1 KurumAdi FROM Kurum WHERE AktifMi = 1 ORDER BY KurumId",
                (rs, i) -> rs.getString("KurumAdi")).stream().findFirst();
    }
}
