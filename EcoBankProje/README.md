# EcoBank — Akıllı Yeşil Finans & Bankacılık Otomasyonu

Bu proje, katmanlı **Nesne Yönelimli Programlama (OOP)** prensipleri ve modern **Java Swing** arayüz mimarisi kullanılarak geliştirilmiş bir bankacılık ve sürdürülebilir finans yönetim sistemidir.

## Giriş Bilgileri
- **Kullanıcı Adı:** `admin`
- **Şifre:** `admin`

## Paket Mimarisi ve 4 Kişilik Modüler Görev Dağılımı
1. **`model` Paketi (Çekirdek OOP & Kalıtım Mimarisi):**
   - `Hesap` (Soyut / `abstract` ana sınıf, `Serializable`, kapsülleme)
   - `VadesizHesap` (`Hesap` sınıfından kalıtım; minimum 5.000 TL bakiye ve ticaret sicil no)
   - `VadeliHesap` (`Hesap` sınıfından kalıtım; minimum 2.000 TL bakiye, %5 getiri oranı ve günlük çekim limiti)
   - `OgrenciHesabi` (`VadeliHesap` sınıfından çok seviyeli kalıtım; minimum 100 TL bakiye, okul/kurum bilgisi ve %2 yeşil kampüs iadesi)
2. **`servis` & `veri` Paketleri (İş Kuralları & Kalıcı Dosya Kaydı):**
   - `BankaYoneticisi`: Hesap açma/silme, para yatırma/çekme, otomatik mikro-tasarruf yuvarlama algoritması, gün sonu getiri simülasyonu ve UTF-8 BOM destekli CSV raporlama.
   - `DosyaIslemleri`: Verilerin `ecobank_veriler.dat` dosyasına serileştirilerek (`ObjectOutputStream`) kalıcı olarak kaydedilmesi ve açılışta geri yüklenmesi.
3. **`istisnalar` Paketi (Özel Hata Yönetimi):**
   - `HesapBulunamadiHatasi`, `GecersizTutarHatasi`, `MaksimumBakiyeHatasi`, `MaksimumCekimHatasi`
4. **`arayuz` & `bilesenler` Paketleri (Modern Koyu Tema Swing UI):**
   - `GirisEkrani`, `AnaPencere`, `HesapEkleDiyalog`, `IslemDiyalog`
   - `Tema`, `ModernButon`, `YuvarlakPanel`, `ArkaPlanPaneli`, `ModernMetinKutusu`, `ModernSifreKutusu`
