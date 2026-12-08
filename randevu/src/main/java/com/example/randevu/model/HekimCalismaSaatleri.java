package com.example.randevu.model;

import java.time.LocalTime;

public record HekimCalismaSaatleri(long calismaId, long hekimId, int gun,
                                   LocalTime baslangicSaat, LocalTime bitisSaat,
                                   LocalTime ogleBaslangic, LocalTime ogleBitis,
                                   int slotDakika, boolean aktifMi) {
}
