package com.example.randevu.takvim;

import com.example.randevu.model.HekimCalismaSaatleri;

import java.time.*;
import java.util.*;

/**
 * - Doktorun çalışma saatlerine, resmi tatillere,izin günlerine, dolu randevulara,
 * - Randevu alınabilecek en erken saate bakarak hangi saatlerin uygun olduğunu hesaplıyor
 */
public final class SlotHesaplayici {

    private SlotHesaplayici() {
    }

    /**
     * - Verilen Bilgiler Doğrultusunda Belirtilen Tarih Aralığındaki Uygun Randevu Saatlerini Hesaplar
     */
    public static List<GunSlotlari> hesapla(LocalDate ilkGun, int gunSayisi,
                                            List<HekimCalismaSaatleri> calisma,
                                            Map<LocalDate, String> tatiller,
                                            List<IzinAralik> izinler,
                                            Set<LocalDateTime> dolular,
                                            LocalDateTime enErkenBaslangic) {

        /* Sonuc Listesi Oluşturuldu Geriye Bu Döndürülecek */
        List<GunSlotlari> sonuc = new ArrayList<>();
        /*for döngüsü ile Haftanın 7 günü bulunuyor i 0dan başlayıp gunSayisina gelesiye kadar arttır*/
        for (int i = 0; i < gunSayisi; i++) {
            /**
             - gun adında değişken oluşturulmuştur
             - ilkGun.plusDays(i) ifadesiyle başlangıç tarihine döngünün mevcut değeri kadar gün eklenir
             */
            LocalDate gun = ilkGun.plusDays(i);
            /**
             *haftaGunu değişkeni oluşturuldu
             - gun.getDayOfWeek ile elimizdeki tarihin haftanın hangi günü olduğunu döndürdü
             */
            DayOfWeek haftaGunu = gun.getDayOfWeek();

            /**
             - Doktorun Genel Çalışma Saatlerinden yalnızca hesaplanan güne ait aktif saat bulmaktır
             - calisma.stream() ile doktorun çalışma saatlerini tutan liste üzerinde işlem yapmamızı sağlar
             - .filter() ile belirli koşullara göre seçim yaptırır
             - c koşulunun aktifMi olmasına yani doktor aktifliğine ve çalışma kaydına göre haftanın hangi gün olduğu bulunur
             - c.gun() değeri Çarşambaysa değer 3 olur && işereti ile iki kuralda sağlanmalı
             - .toList() ile filtreleme ile en son çıkan değeri döndürür
             */
            List<HekimCalismaSaatleri> gunCalisma = calisma.stream()
                    .filter(c -> c.aktifMi() && c.gun() == haftaGunu.getValue())
                    .toList();
            /**
             - Doktorun çalışma kaydının olup olmadığına bakar eğer isEmpty() yani boşsa continue
             - der ve sonlandırır diğer güne geçer. O gün doktorun aktif çalışma saati yoktur der.
             */
            if (gunCalisma.isEmpty()) {
                continue;
            }

            /**
             *Tatil Kontrolü. Tatil değişkeni oluşturulmuştur. tatiller.get(gun) önceki hesaplanan gün
             - değişkeni ile ilgili tarih aranır. Eğer o tarih tatil değilse null olur yani tatil değil
             - Eğer tatil bilgisi varsa GunSlotlarina yeni bir record oluşturulur
             - gun -> resmi tatil olan gün, "Resmi Tatil " + tatil tatil olma nedeni,list.of o güne ait boş slot
             - sonuc.add ile oluşturulan gün bilgisi sonuc listesine eklenir
             */
            String tatil = tatiller.get(gun);
            if (tatil != null) {
                sonuc.add(new GunSlotlari(gun, "Resmi Tatil " + tatil, List.of()));
                continue;
            }

            /**
             - Doktorun izinli olup olmadığını kontrol eder. İzin değişkeni oluşturulur
             - izinler.stream() ile o izin listesi üzerinden akış sağlanır
             - .filter ile belirli koşullara göre işlem yapılır. z IzinAralik nesnesini temsil eder
             - z.kapsam(gun) ile her izin kaydı tek tek kontrol edilir. Hesaplanan günün
             - izin başlangıç ve bitiş aralığında olup olmadığını kontrol eder.eğer izin aralığındaysa
             - true değilse false döndürür .findFirst ile filtreleme sonucunda çıkan ilk kaydı listeler
             - .orElse() ile hiçbir kayıt bulunmazsa null döner
             */
            IzinAralik izin = izinler.stream()
                    .filter(z -> z.kapsam(gun)).findFirst().orElse(null);
            /**
             - Değişkenin boş olup olmadığı kontorl edilir eğer null değilse doktor o gün izinlidir
             - neden adında bir değişken oluşturuldu || ile o koşullardan herhangi birinin doğru olması yeterli
             - izin nedeni null yani boşsa veya yalnızca boşluklardan mı oluşuyor
             - ? : ile üçlü koşul oluşturulmuş. İzin nedeni null veya boşsa "" boş metin döndür
             - doluysa izin nedeni parantez içine alınır
             - sonuc.add ile GunSlotlarina yeni bir record oluşur
             */
            if (izin != null) {
                String neden = izin.neden() == null || izin.neden().isBlank()
                        ? "" : "(" + izin.neden() + ")";
                sonuc.add(new GunSlotlari(gun, "Hekim İzinli " + neden, List.of()));
                continue;
            }
            /**
             - slotlar adında boş bir liste oluşturlulmuştur. Amaç uygun randevu saatlerini saklamaktır
             - for-each ile Amaç gunCalisma listesindeki bütün çalışma kayıtlarını tek tek incelemektir.
             - c ile o an incelenen çalışma saati kaydını temsil eder.
             - slotUret() metodu ile görev doktorun uygun çalışma saati ile randevu oluşturmak ve uygunları slotlar listesine eklemek
             - gun slotlarin hangi tarihte oluşturulacağını c doktorun o günki çalışma saatini
             - dolular daha önce alınmış randevuları listeler enErkenBaslangic Randevu alınabilecek en erken tarihi ve saati belirtir.
             - slotlar: Oluşturulan uygun randevu saatlerinin ekleneceği listedir.
             */
            Map<LocalTime, Slot> benzersizSlotlar = new LinkedHashMap<>();
            for (HekimCalismaSaatleri c : gunCalisma) {
                List<Slot> parca = new ArrayList<>();
                slotUret(gun, c, dolular, enErkenBaslangic, parca);
                for (Slot s : parca) {
                    benzersizSlotlar.putIfAbsent(s.baslangic(), s);
                }
            }
            List<Slot> slotlar = new ArrayList<>(benzersizSlotlar.values());
            /*sort belirli bir kurala göre listeleme yapar
- Slot::baslangic Burada Slot sınıfının baslangic() metodu referans olarak verilmiştir.
- Yani slotların başlangıç saatleri karşılaştırılır. saat 10 eklendi sonra 9, 9-10 olarak sıralar
             */
            slotlar.sort(Comparator.comparing(Slot::baslangic));
            /*GunSlotlari recorduna gun->hesaplanan tarih
- null->günün kapalı olma nedeni bulunamadığı için null döner
- slotlar O gün için oluşturulan uygun randevu saatleri
             */
            sonuc.add(new GunSlotlari(gun, null, slotlar));
        }
        return sonuc; // En Son Hesaplanan Sonucun döndürülmesi
    }

    /**
     * - slotUret metodu tanımlandı
     * - gun Slotların oluşturulacağı tarih belirtildi
     * - c doktorun çalışma saatleri
     * - dolu ile önceden alınmış randevu saatlerini tutar
     * - enErken randevu alınabilecek en erken saati belirtir
     * - hedef oluşturulan uygun slotların ekleneceği listedir
     */
    private static void slotUret(LocalDate gun, HekimCalismaSaatleri c,
                                 Set<LocalDateTime> dolu, LocalDateTime enErken, List<Slot> hedef) {
        /**
         - Randevuların ne kadar süreceği hesaplanır
         - randevu 0 veya sıfırdan küçükse randevu oluşturulmaz
         */
        if (c.slotDakika() <= 0) {
            return;
        }
        /**
         - sure adında bir Durat,on Oluşturuldu.
         *Duration iki süre arasındaki değişkeni temsil eder
         - Duration.ofMinutes() doktorun randevu süresi dakika cinsinden alınır nesneye dönüşür
         - LocalTime baslangic = c.baslangicSaat(); ile ilk çalışma saati alındı
         */
        Duration sure = Duration.ofMinutes(c.slotDakika());
        LocalTime baslangic = c.baslangicSaat();

        /**
         - Slot oluşturulma döngüsü başlatılması
         - Amaç Doktorun çalışma saatinden başlayarak çalışma bitiş saatine kadar randevu aralıkları oluşturmak
         */
        while (true) {
            /*bitis adında değişken oluşturulur bu değişkene randevu bitiş saati aktarılır
             *baslangic.plus(sure) ifadesiyle mevcut başlangıç saatine randevu süresi eklenir.
             *  - Başlangıç 09.00 süre 20 dakika Bitiş 09.20 şeklinde
             */
            LocalTime bitis = baslangic.plus(sure);
            /*Çalışma saatinin dışına çıkılıp çıkılmadığı kontrol ediliyor */
            if (bitis.isBefore(baslangic) || bitis.isAfter(c.bitisSaat())) {
                break;
            }
            /*Öğle Arasına Denk Gelen Saati Kontrol Etme*/
            boolean ogleSaat = c.ogleBaslangic() != null && c.ogleBitis() != null
                    && baslangic.isBefore(c.ogleBitis()) && bitis.isAfter(c.ogleBaslangic());

            /*zaman adındaki değişken ile gun.atTime(baslangic) ifadesiyle bu iki bilgi birleştirilir.
             *Tarih 4 Kasım 2026 Saat 09.00 ise birleşiminde bu değer elde edilir 2026-11-03T09:00
             */
            LocalDateTime zaman = gun.atTime(baslangic);

            /*En erken randevu saatinin kontrol edilmesi*/
            boolean yakin = zaman.isBefore(enErken);

            /**
             *Randevu saatinin uygun olup olmadığı kontrol edilir
             - !ogleSaat ve diğer ünlemler tam tersi demek yani olmamalı false
             - Yani Koşullar şöyle öğle arasına denk gelmeyecek
             - en erken randevu saati olmaycak daha önceden alınmış bir randevu olmayacak
             */
            if (!ogleSaat && !yakin && !dolu.contains(zaman)) {
                /**
                 - Koşul sağlanıyorsa satır çalışır ve Slot adında yeni bir nesne oluşturulur
                 - Randevu günü başlangıç saati ve bitiş saati hedef listesine eklenir
                 */
                hedef.add(new Slot(gun, baslangic, bitis));
            }
            /*baslangic = bitis; ile bir sonraki randevu saatine geçilir*/
            baslangic = bitis;
        }
    }
}