package com.example.randevu.security;

import java.io.Serializable;

/*İlerde Serializable yerine REDİS Kullanılır*/
public record HastaPrincipal(long hastaId, String adSoyad) implements Serializable {
}
