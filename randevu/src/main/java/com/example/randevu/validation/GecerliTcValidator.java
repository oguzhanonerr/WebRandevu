package com.example.randevu.validation;

import com.example.randevu.util.TcKimlikNo;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class GecerliTcValidator implements ConstraintValidator<GecerliTc, String> {

    /* Anatasyon İle Arka Plandaki Algoritmayı Birbirine Bağlayan Köprüdür  */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        /* false olsaydı hem bo olamaz hem geçersiz tc hatası alırdı  */
        /*Bu yüzden bu sınıf yalnızca 11 haneli bir sayı dizisi geldiğinde matematiksel kontrolü başlatır.*/
        if (value == null || !value.matches("\\d{11}")) {
            return true;
        }

        return TcKimlikNo.gecerliMi(value);
    }
}
