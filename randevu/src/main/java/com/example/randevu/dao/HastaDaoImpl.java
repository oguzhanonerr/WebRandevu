package com.example.randevu.dao;

import com.example.randevu.model.HastaModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public class HastaDaoImpl implements HastaDao {

    /*Kod Tekrarını Önlemek İçin SECIM Adında Sabit Tuttuk*/
    private static final String SECIM = "SELECT HastaId, Ad,Soyad,Telefon,DogumTarih,AktifMi FROM Hasta ";

    /*RowMapper İle Veritabanından Dönen Ham Veriyi Java Nesnesine Dönüştüren Eşleme Kuralı*/
    /*Her Bir Veri rs.get İle İlgili Veritabanındaki Sütun Adlarıyla Eşleştirilir*/
    private static final RowMapper<HastaModel> MAPPER = (rs, rowNum) -> new HastaModel(
            rs.getLong("HastaId"),
            rs.getString("Ad"),
            rs.getString("Soyad"),
            rs.getString("Telefon"),
            rs.getObject("DogumTarih", LocalDate.class),
            rs.getBoolean("AktifMi")
    );

    /*JdbcTemplate Sorgu Çalıştırma Hata Yakalama İşlemlerini Kolaylaştıran Temel Araçtır*/
    private final JdbcTemplate jdbcTemplate;

    public HastaDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /*Gelen Id Değerine Göre Veritabanından Tek Bir Hasta Arar. Daha Önce Yazdığımız SECIM Sorgusu İle Birleştirilir*/
    /* ? İle Dışarıdan Gelen hastaId Parametresini SQL Injection Engelleyerek Koyar*/
    /*Bulunan Sonuc MAPPER İle HastaModel Nesnesine Çevirilir*/
    /*stream ve findFirst İle Liste Boşsa Bir Optional Veri Döner Veri Varsa Dolusu Döner NullPointerException Riskini Önler*/
    @Override
    public Optional<HastaModel> getByIdHasta(long hastaId) {
        return jdbcTemplate.query(SECIM + "WHERE HastaId = ?", MAPPER, hastaId).stream().findFirst();
    }

    /*Mantık Olarak GetByIdHasta İle Aynıdır. Fark TcHash Sütununu Kullanır*/
    @Override
    public Optional<HastaModel> getTcHash(String tcHash) {
        return jdbcTemplate.query(SECIM + "WHERE TcHash = ?", MAPPER, tcHash).stream().findFirst();
    }

    /*Veritabanına Giriş Yapan Hastayı Kayıt Eder*/
    /*OUTPUT INSERTED İle Eklenen Yeni Kaydın Primary Keyi Geri Döndürür*/
    /*queryForObject İle Dönen Bu Veri Long Tipine Döner. null gelirse 0L döner dönmezse id kendisi döner*/
    /*0L yazılarak dönen değerin long tipinde olduğu garanti edilir.*/
    @Override
    public long kaydet(String ad, String soyad, String telefon, LocalDate dogumTarihi, String tcHash) {
        String sql = """
                INSERT INTO Hasta (Ad,Soyad,Telefon,DogumTarih,TcHash,AktifMi)
                OUTPUT INSERTED.HastaId
                VALUES(?,?,?,?,?,1)
                """;

        Long id = jdbcTemplate.queryForObject(sql, Long.class, ad, soyad, telefon, dogumTarihi, tcHash);
        return id == null ? 0L : id;
    }
}
