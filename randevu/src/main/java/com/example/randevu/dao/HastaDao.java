package com.example.randevu.dao;

import com.example.randevu.model.HastaModel;

import java.time.LocalDate;
import java.util.Optional;

public interface HastaDao {

    Optional<HastaModel> getByIdHasta(long hastaId);

    Optional<HastaModel> getTcHash(String tcHash);

    long kaydet(String ad, String soyad, String telefon, LocalDate dogumTarihi, String tcHash);

}
