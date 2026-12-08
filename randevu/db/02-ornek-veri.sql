/* =====================================================================
   ÖRNEK VERİ  (01-schema.sql çalıştıktan sonra)
   ===================================================================== */
USE
RandevuDB;
GO

INSERT INTO Kurum (KurumAdi, Adres, Telefon) VALUES
 (N'Merkez Devlet Hastanesi',        N'Cumhuriyet Cad. No:1',  N'02120000001'),
 (N'Bahçelievler Aile Sağlığı Merkezi', N'Çınar Sok. No:12',   N'02120000002');

INSERT INTO Klinik (KurumId, KlinikAdi, Aciklama)
VALUES (1, N'Dahiliye', N'İç hastalıkları'),
       (1, N'Kardiyoloji', N'Kalp ve damar hastalıkları'),
       (1, N'Göz Hastalıkları', N'Göz muayenesi ve tedavisi'),
       (2, N'Aile Hekimliği', N'Genel muayene');

INSERT INTO Hekim (KlinikId, Ad, Soyad, Unvan)
VALUES (1, N'Ayşe', N'Yılmaz', N'Uzm. Dr.'),   -- 1  Dahiliye
       (1, N'Mehmet', N'Kaya', N'Dr.'),        -- 2  Dahiliye
       (2, N'Zeynep', N'Demir', N'Prof. Dr.'), -- 3  Kardiyoloji
       (3, N'Can', N'Arslan', N'Op. Dr.'),     -- 4  Göz
       (4, N'Elif', N'Şahin', N'Dr.');
-- 5  Aile

/* Hekim 1: Pzt-Cum 09:00-17:00, öğle 12:00-13:00, 10 dk */
INSERT INTO HekimCalismaSaatleri (HekimId, Gun, BaslangicSaat, BitisSaat, OgleBaslangic, OgleBitis, SlotDakika)
SELECT 1, g.Gun, '09:00', '17:00', '12:00', '13:00', 10
FROM (VALUES (1), (2), (3), (4), (5)) g(Gun);

/* Hekim 2: Pzt-Cum 09:00-17:00, öğle 12:00-13:00, 10 dk */
INSERT INTO HekimCalismaSaatleri (HekimId, Gun, BaslangicSaat, BitisSaat, OgleBaslangic, OgleBitis, SlotDakika)
SELECT 2, g.Gun, '09:00', '17:00', '12:00', '13:00', 10
FROM (VALUES (1), (2), (3), (4), (5)) g(Gun);

/* Hekim 3: sadece Pzt-Çar-Cum 09:00-17:00, öğle 12:00-13:00, 10 dk */
INSERT INTO HekimCalismaSaatleri (HekimId, Gun, BaslangicSaat, BitisSaat, OgleBaslangic, OgleBitis, SlotDakika)
SELECT 3, g.Gun, '09:00', '17:00', '12:00', '13:00', 10
FROM (VALUES (1), (3), (5)) g(Gun);

/* Hekim 4 ve 5: Pzt-Cum 09:00-17:00, öğle 12:00-13:00, 10 dk */
INSERT INTO HekimCalismaSaatleri (HekimId, Gun, BaslangicSaat, BitisSaat, OgleBaslangic, OgleBitis, SlotDakika)
SELECT h.HekimId, g.Gun, '09:00', '17:00', '12:00', '13:00', 10
FROM (VALUES (4), (5)) h(HekimId)
         CROSS JOIN (VALUES (1), (2), (3), (4), (5)) g(Gun);

/* Resmî tatiller (dinî bayramlar her yıl değişir; yıllık güncellenmeli) */
INSERT INTO ResmiTatil (Tarih, Aciklama)
VALUES ('2026-10-29', N'Cumhuriyet Bayramı'),
       ('2027-01-01', N'Yılbaşı'),
       ('2027-04-23', N'Ulusal Egemenlik ve Çocuk Bayramı'),
       ('2027-05-01', N'Emek ve Dayanışma Günü'),
       ('2027-05-19', N'Atatürk''ü Anma, Gençlik ve Spor Bayramı'),
       ('2027-07-15', N'Demokrasi ve Milli Birlik Günü'),
       ('2027-08-30', N'Zafer Bayramı'),
       ('2027-10-29', N'Cumhuriyet Bayramı');

/* ---- DEMO: kuralların çalıştığını görmek için bugüne göre dinamik veri ---- */
DECLARE
@t DATE = DATEADD(DAY, 2, CAST(GETDATE() AS DATE));
-- hafta sonuna denk gelirse sonraki Pazartesi'ye kaydır (1900-01-01 Pazartesi'ydi)
WHILE
(DATEDIFF(DAY, '19000101', @t) % 7) >= 5 SET @t = DATEADD(DAY, 1, @t);

IF
NOT EXISTS (SELECT 1 FROM ResmiTatil WHERE Tarih = @t)
    INSERT INTO ResmiTatil (Tarih, Aciklama) VALUES (@t, N'DEMO tatil günü');

-- Hekim 1, demo tatilden sonraki 3 gün izinli
INSERT INTO HekimIzin (HekimId, BaslangicTarih, BitisTarih, Neden)
VALUES (1, DATEADD(DAY, 1, @t), DATEADD(DAY, 3, @t), N'Kongre');
GO