package com.example.randevu.model;

import java.util.List;

public record RandevuPanel(List<RandevuOzet> gelecek, List<RandevuOzet> gecmis) {
}
