package com.example.randevu.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record RandevuModel(long randevuId, long hastaId, long hekimId, long klinikId, long kurumId,
                           LocalDate randevuTarihi, LocalTime baslangicSaat, LocalTime bitisSaat,
                           RandevuDurum durum) {
}