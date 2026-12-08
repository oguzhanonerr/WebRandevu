/* =========================================================
   RANDEVU SAYFASI MANTIĞI (Thymeleaf SSR Uyumlu)
   ========================================================= */
(function () {
    'use strict';

    // 1. Gün Şeridi Yatay Kaydırma Okları
    const gunSeritEl = document.getElementById('gunSerit');
    const gunSolEl = document.getElementById('gunSol');
    const gunSagEl = document.getElementById('gunSag');

    if (gunSeritEl && gunSolEl && gunSagEl) {
        gunSolEl.addEventListener('click', function () {
            gunSeritEl.scrollBy({left: -240, behavior: 'smooth'});
        });
        gunSagEl.addEventListener('click', function () {
            gunSeritEl.scrollBy({left: 240, behavior: 'smooth'});
        });
    }

    // 2. Geçmiş Randevular "Tümünü Göster / Daha Az Göster"
    const gecmisDahaBtn = document.getElementById('gecmisDaha');
    if (gecmisDahaBtn) {
        gecmisDahaBtn.addEventListener('click', function () {
            const kartlar = document.querySelectorAll('#gecmisListe .randevu-kart.gecmis');
            const acikMi = this.dataset.acik === 'true';

            kartlar.forEach(function (kart, index) {
                if (index >= 3) {
                    kart.classList.toggle('d-none', acikMi);
                }
            });

            this.dataset.acik = String(!acikMi);
            this.replaceChildren();
            if (!acikMi) {
                const icon = document.createElement('i');
                icon.className = 'bi bi-chevron-up me-1';
                this.appendChild(icon);
                this.appendChild(document.createTextNode('Daha az göster'));
            } else {
                this.textContent = 'Tümünü göster (' + kartlar.length + ')';
            }
        });
    }

    // Güvenli <dt> / <dd> satırı ekleyici (XSS Korumalı)
    function detaySatirEkle(listeEl, etiket, deger) {
        const dt = document.createElement('dt');
        dt.textContent = etiket;
        const dd = document.createElement('dd');
        dd.textContent = deger || '';
        listeEl.appendChild(dt);
        listeEl.appendChild(dd);
    }

    // 3. Randevu Detay Modalı ve İptal İşlemi
    const modalEl = document.getElementById('detayModal');
    if (modalEl && typeof bootstrap !== 'undefined') {
        if (modalEl.parentElement !== document.body) {
            document.body.appendChild(modalEl);
        }

        const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        const baslik = document.getElementById('detayBaslik');
        const durumEl = document.getElementById('detayDurum');
        const liste = document.getElementById('detayListe');
        const iptalBaslat = document.getElementById('iptalBaslat');
        const iptalOnay = document.getElementById('iptalOnay');
        const iptalVazgec = document.getElementById('iptalVazgec');
        const iptalForm = document.getElementById('iptalForm');

        modalEl.addEventListener('hidden.bs.modal', function () {
            document.querySelectorAll('.modal-backdrop').forEach(function (el) {
                el.remove();
            });
            document.body.classList.remove('modal-open');
            document.body.style.removeProperty('overflow');
            document.body.style.removeProperty('padding-right');
        });

        document.querySelectorAll('.randevu-kart').forEach(function (kart) {
            kart.addEventListener('click', function () {
                const d = this.dataset;

                if (baslik) baslik.textContent = d.klinik || '';
                if (durumEl) {
                    durumEl.textContent = d.durumMetin || '';
                    durumEl.className = 'durum-nokta ' + (
                        d.durum === 'AKTIF' ? 'durum-aktif' :
                            d.durum === 'GELDI' ? 'durum-tamam' :
                                d.durum === 'IPTAL' ? 'durum-iptal' :
                                    d.durum === 'GELMEDI' ? 'durum-gelmedi' : 'durum-tamam'
                    );
                }

                if (liste) {
                    liste.replaceChildren(); // innerHTML = '' yerine güvenli temizleme
                    if (d.kurum) detaySatirEkle(liste, 'Kurum', d.kurum);
                    detaySatirEkle(liste, 'Klinik', d.klinik);
                    detaySatirEkle(liste, 'Doktor', d.doktor);
                    detaySatirEkle(liste, 'Tarih', d.tarih);
                    detaySatirEkle(liste, 'Saat', d.saat);
                }

                iptalOnay?.classList.add('d-none');

                if (d.iptalEdilebilir === 'true' && iptalBaslat && iptalForm) {
                    iptalBaslat.classList.remove('d-none');
                    iptalForm.action = iptalForm.action.replace(/\/randevu\/\d+\/iptal/, '/randevu/' + encodeURIComponent(d.id) + '/iptal');
                } else {
                    iptalBaslat?.classList.add('d-none');
                }

                modal.show();
            });
        });

        iptalBaslat?.addEventListener('click', function () {
            this.classList.add('d-none');
            iptalOnay?.classList.remove('d-none');
        });

        iptalVazgec?.addEventListener('click', function () {
            iptalOnay?.classList.add('d-none');
            iptalBaslat?.classList.remove('d-none');
        });
    }
})();