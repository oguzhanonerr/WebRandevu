package com.example.randevu.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = GecerliTcValidator.class) //Kontrolü Yapacak Sınıfı Belirtir
@Target({ElementType.FIELD, ElementType.PARAMETER}) //Sadece Değişkenler ve Parametreler Üzerinde Kullanılabilir
@Retention(RetentionPolicy.RUNTIME) //Kod Çalışırken RUNTIME Aktif Olur
public @interface GecerliTc {

    String message() default "Geçerli Bir T.C. Kimlik Numarası Giriniz.";

    /**
     * Jakarta Bean Validation (Hibernate Validator) standartı gereği her özel (custom) anotasyonda
     * bulunması zorunlu olan şablon alanlardır.
     */
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
