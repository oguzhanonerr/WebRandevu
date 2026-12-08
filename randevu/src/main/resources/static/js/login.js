/* =========================================================
   GİRİŞ SAYFASI MANTIĞI
   Spring Boot + Google reCAPTCHA v3
   ========================================================= */

(function () {
    'use strict';

    const form = document.getElementById('girisForm');

    // Form yoksa JavaScript çalışmasın.
    if (!form) return;

    const $ = function (selector) {
        return document.querySelector(selector);
    };

    const siteKey = form.dataset.siteKey || '';

    const alanlar = {};
    const dokunuldu = {};

    ['tc', 'telefon', 'ad', 'soyad', 'dogum'].forEach(function (id) {
        const eleman = document.getElementById(id);

        if (eleman) {
            alanlar[id] = eleman;
        }
    });

    const captcha = document.getElementById('captcha');
    const girisBtn = document.getElementById('girisBtn');
    const hataKutu = document.getElementById('formHata');


    // Doğum tarihi gelecekte olamaz.
    if (alanlar.dogum) {
        const bugun = new Date();
        const yil = bugun.getFullYear();
        const ay = String(bugun.getMonth() + 1).padStart(2, '0');
        const gun = String(bugun.getDate()).padStart(2, '0');

        alanlar.dogum.max = yil + '-' + ay + '-' + gun;
    }

    /* ---------- Hata mesajları ---------- */

    function hataGoster(mesaj) {
        if (!hataKutu) {
            alert(mesaj);
            return;
        }

        hataKutu.textContent = mesaj;
        hataKutu.classList.remove('d-none');
    }

    function hataGizle() {
        if (hataKutu) {
            hataKutu.classList.add('d-none');
        }
    }

    /* ---------- Buton yükleniyor durumu ---------- */

    function butonYukleniyor(yukleniyor) {
        if (!girisBtn) return;

        girisBtn.disabled = yukleniyor;

        if (yukleniyor) {
            girisBtn.dataset.eskiYazi = girisBtn.textContent;
            girisBtn.textContent = 'Giriş yapılıyor...';
        } else {
            girisBtn.textContent =
                girisBtn.dataset.eskiYazi || 'Giriş Yap';
        }
    }

    /* ---------- Alan doğrulama kuralları ---------- */

    const kurallar = {

        tc: function (v) {
            if (!v) {
                return 'T.C. kimlik numarası zorunludur.';
            }

            if (!/^\d{11}$/.test(v)) {
                return 'T.C. kimlik numarası 11 haneli olmalıdır.';
            }

            return '';
        },

        telefon: function (v) {
            const telefon = v.replace(/\s/g, '');

            if (!telefon) {
                return 'Telefon numarası zorunludur.';
            }

            if (!/^05\d{9}$/.test(telefon)) {
                return 'Telefonu 05XX XXX XX XX biçiminde giriniz.';
            }

            return '';
        },

        ad: function (v) {
            v = v.trim();

            if (!v) {
                return 'Ad zorunludur.';
            }

            if (!/^[\p{L}\s'.-]{2,50}$/u.test(v)) {
                return 'Geçerli bir ad giriniz.';
            }

            return '';
        },

        soyad: function (v) {
            v = v.trim();

            if (!v) {
                return 'Soyad zorunludur.';
            }

            if (!/^[\p{L}\s'.-]{2,50}$/u.test(v)) {
                return 'Geçerli bir soyad giriniz.';
            }

            return '';
        },

        dogum: function (v) {
            if (!v) {
                return 'Doğum tarihi zorunludur.';
            }

            const tarih = new Date(v + 'T00:00:00');

            if (isNaN(tarih.getTime())) {
                return 'Geçerli bir tarih giriniz.';
            }

            if (tarih > new Date()) {
                return 'Doğum tarihi gelecekte olamaz.';
            }

            if (tarih < new Date('1900-01-01T00:00:00')) {
                return 'Geçerli bir doğum tarihi giriniz.';
            }

            return '';
        }
    };

    /* ---------- Alan kontrolü ---------- */

    function alanKontrol(ad, goster) {
        const input = alanlar[ad];

        if (!input || !kurallar[ad]) return '';

        const mesaj = kurallar[ad](input.value);

        if (goster) {
            input.classList.toggle('is-invalid', !!mesaj);
            input.classList.toggle('is-valid', !mesaj);

            const geriBildirim =
                input.parentElement.querySelector('.invalid-feedback');

            if (geriBildirim) {
                geriBildirim.textContent = mesaj;
            }
        }

        return mesaj;
    }

    /* ---------- Alan olayları ---------- */

    Object.keys(alanlar).forEach(function (ad) {
        const input = alanlar[ad];

        input.addEventListener('blur', function () {
            dokunuldu[ad] = true;
            alanKontrol(ad, true);
        });

        input.addEventListener('input', function () {
            if (dokunuldu[ad]) {
                alanKontrol(ad, true);
            }
        });
    });

    /* ---------- T.C. kimlik numarası maskesi ---------- */

    if (alanlar.tc) {
        alanlar.tc.addEventListener('input', function () {
            alanlar.tc.value =
                alanlar.tc.value.replace(/\D/g, '').slice(0, 11);
        });
    }

    /* ---------- Telefon maskesi ---------- */

    if (alanlar.telefon) {
        alanlar.telefon.addEventListener('input', function () {
            let rakamlar = alanlar.telefon.value.replace(/\D/g, '');

            if (rakamlar.length > 11) {
                rakamlar = rakamlar.slice(0, 11);
            }

            alanlar.telefon.value = rakamlar;
        });
    }

    /* ---------- Formu temizle ---------- */

    const temizleBtn = document.getElementById('temizleBtn');

    if (temizleBtn) {
        temizleBtn.addEventListener('click', function () {
            Object.keys(alanlar).forEach(function (ad) {
                alanlar[ad].value = ''; // Sunucudan dolu gelse bile kesin olarak temizler
                alanlar[ad].classList.remove('is-invalid', 'is-valid');
                dokunuldu[ad] = false;
            });

            if (captcha) {
                captcha.value = '';
            }

            hataGizle();
        });
    }

    /* ---------- Form gönderimi ---------- */

    form.addEventListener('submit', function (ev) {
        ev.preventDefault();

        hataGizle();

        let ilkHata = null;

        Object.keys(alanlar).forEach(function (ad) {
            dokunuldu[ad] = true;

            if (alanKontrol(ad, true) && !ilkHata) {
                ilkHata = alanlar[ad];
            }
        });

        if (ilkHata) {
            ilkHata.focus();
            return;
        }

        if (!captcha) {
            hataGoster('CAPTCHA alanı bulunamadı.');
            return;
        }

        if (!window.grecaptcha || !siteKey) {
            hataGoster('Google güvenlik doğrulaması yüklenemedi.');
            return;
        }

        butonYukleniyor(true);

        window.grecaptcha.ready(function () {
            window.grecaptcha.execute(siteKey, {
                action: 'login'
            }).then(function (token) {

                if (!token) {
                    throw new Error('Güvenlik doğrulama tokenı alınamadı.');
                }

                // Google reCAPTCHA token'ını gizli alana yaz.
                captcha.value = token;

                // Formu Spring Boot Controller'a gönder.
                form.submit();

            }).catch(function (error) {
                console.error('reCAPTCHA hatası:', error);

                hataGoster(
                    'Güvenlik doğrulaması başarısız oldu. Lütfen tekrar deneyin.'
                );

                butonYukleniyor(false);
            });
        });
    });

})();
