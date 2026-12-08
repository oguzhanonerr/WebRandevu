/* =====================================================================
   RANDEVU SİSTEMİ - ŞEMA   (SQL Server)
   SSMS'te çalıştır. RandevuDB adında yeni bir veritabanı açar.
   ===================================================================== */
IF
DB_ID('RandevuDB') IS NULL CREATE
DATABASE RandevuDB;
GO
USE RandevuDB;
GO

SET QUOTED_IDENTIFIER ON;   -- filtered index için gerekli
GO

CREATE TABLE Kurum
(
    KurumId  BIGINT IDENTITY(1,1) PRIMARY KEY,
    KurumAdi NVARCHAR(150) NOT NULL,
    Adres    NVARCHAR(300) NULL,
    Telefon  NVARCHAR(20)  NULL,
    AktifMi  BIT NOT NULL DEFAULT 1
);

CREATE TABLE Klinik
(
    KlinikId  BIGINT IDENTITY(1,1) PRIMARY KEY,
    KurumId   BIGINT NOT NULL REFERENCES Kurum (KurumId),
    KlinikAdi NVARCHAR(100) NOT NULL,
    Aciklama  NVARCHAR(300) NULL,
    AktifMi   BIT    NOT NULL DEFAULT 1
);

CREATE TABLE Hekim
(
    HekimId  BIGINT IDENTITY(1,1) PRIMARY KEY,
    KlinikId BIGINT NOT NULL REFERENCES Klinik (KlinikId),
    Ad       NVARCHAR(50) NOT NULL,
    Soyad    NVARCHAR(50) NOT NULL,
    Unvan    NVARCHAR(30) NULL,
    AktifMi  BIT    NOT NULL DEFAULT 1
);

/* Gun: 1=Pazartesi ... 7=Pazar  (Java DayOfWeek.getValue() ile aynı).
   Aynı gün için birden fazla satır olabilir (sabah/akşam vardiyası). */
CREATE TABLE HekimCalismaSaatleri
(
    CalismaId     BIGINT IDENTITY(1,1) PRIMARY KEY,
    HekimId       BIGINT  NOT NULL REFERENCES Hekim (HekimId),
    Gun           TINYINT NOT NULL CHECK (Gun BETWEEN 1 AND 7),
    BaslangicSaat TIME(0) NOT NULL,
    BitisSaat     TIME(0) NOT NULL,
    OgleBaslangic TIME(0) NULL,
    OgleBitis     TIME(0) NULL,
    SlotDakika    INT     NOT NULL CHECK (SlotDakika BETWEEN 5 AND 120),
    AktifMi       BIT     NOT NULL DEFAULT 1,
    CHECK (BitisSaat > BaslangicSaat)
);

CREATE TABLE HekimIzin
(
    IzinId         BIGINT IDENTITY(1,1) PRIMARY KEY,
    HekimId        BIGINT NOT NULL REFERENCES Hekim (HekimId),
    BaslangicTarih DATE   NOT NULL,
    BitisTarih     DATE   NOT NULL,
    Neden          NVARCHAR(200) NULL,
    CHECK (BitisTarih >= BaslangicTarih)
);

CREATE TABLE ResmiTatil
(
    Tarih    DATE PRIMARY KEY,
    Aciklama NVARCHAR(100) NOT NULL
);

/* TC düz metin saklanmaz: HMAC-SHA256 hash'i tutulur (arama için yeterli).
   NCHAR: JDBC string'leri varsayılan olarak nvarchar gönderir; tip uyuşmazsa
   index kullanılamaz (implicit conversion), o yüzden NCHAR. */
CREATE TABLE Hasta
(
    HastaId         BIGINT IDENTITY(1,1) PRIMARY KEY,
    Ad              NVARCHAR(50) NOT NULL,
    Soyad           NVARCHAR(50) NOT NULL,
    Telefon         NVARCHAR(10) NOT NULL,
    DogumTarih      DATE      NOT NULL,
    TcHash          NCHAR(64) NOT NULL,
    AktifMi         BIT       NOT NULL DEFAULT 1,
    OlusturmaZamani DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
CREATE UNIQUE INDEX UX_Hasta_TcHash ON Hasta (TcHash);

CREATE TABLE Randevu
(
    RandevuId       BIGINT IDENTITY(1,1) PRIMARY KEY,
    HastaId         BIGINT    NOT NULL REFERENCES Hasta (HastaId),
    KurumId         BIGINT    NOT NULL REFERENCES Kurum (KurumId),
    KlinikId        BIGINT    NOT NULL REFERENCES Klinik (KlinikId),
    HekimId         BIGINT    NOT NULL REFERENCES Hekim (HekimId),
    RandevuTarihi   DATE      NOT NULL,
    BaslangicSaat   TIME(0)   NOT NULL,
    BitisSaat       TIME(0)   NOT NULL,
    Durum           NVARCHAR(10) NOT NULL DEFAULT 'AKTIF'
              CONSTRAINT CK_Randevu_Durum
              CHECK (Durum IN ('AKTIF','IPTAL','GELDI','GELMEDI','GECMIS')),
    OlusturmaZamani DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    IptalZamani     DATETIME2 NULL
);

/* ★ ÇİFTE RANDEVUYU ENGELLEYEN ASIL KURAL ★
   Aynı hekim + gün + saatte yalnızca BİR 'AKTIF' randevu olabilir.
   İki kişi aynı anda tıklasa bile ikincisi veritabanından hata alır.
   IPTAL olanlar indexe girmez -> saat tekrar boşalır. */
CREATE UNIQUE INDEX UX_Randevu_Hekim_Slot
    ON Randevu (HekimId, RandevuTarihi, BaslangicSaat) WHERE Durum = 'AKTIF';

/* Hasta aynı saatte iki farklı yerde randevu tutamasın. */
CREATE UNIQUE INDEX UX_Randevu_Hasta_Slot
    ON Randevu (HastaId, RandevuTarihi, BaslangicSaat) WHERE Durum = 'AKTIF';

CREATE INDEX IX_Randevu_Hasta ON Randevu (HastaId, RandevuTarihi DESC);
GO
