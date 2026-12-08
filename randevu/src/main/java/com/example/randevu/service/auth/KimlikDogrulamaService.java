package com.example.randevu.service.auth;

import com.example.randevu.model.HastaModel;

import java.util.Optional;

/**
 * KPS'nin Olacağı Yer
 * KPS/SBS Geldiğinde Buraya Yazılacak
 *
 */
public interface KimlikDogrulamaService {

    Optional<HastaModel> dogrulama(KimlikBilgisi kimlikBilgisi);
}
