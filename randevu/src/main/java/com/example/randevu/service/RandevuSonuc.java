package com.example.randevu.service;

import com.example.randevu.model.RandevuOzet;

import java.util.List;

public record RandevuSonuc(List<RandevuOzet> gelecek, List<RandevuOzet> gecmis) {
}
