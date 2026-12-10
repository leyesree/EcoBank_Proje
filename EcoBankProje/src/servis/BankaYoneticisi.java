package servis;

import istisnalar.GecersizTutarHatasi;
import istisnalar.HesapBulunamadiHatasi;
import istisnalar.MaksimumBakiyeHatasi;
import istisnalar.MaksimumCekimHatasi;
import model.Hesap;
import model.OgrenciHesabi;
import model.VadeliHesap;
import model.VadesizHesap;
import veri.DosyaIslemleri;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

// Tüm bankacılık işlemlerini, yeşil finans kurallarını ve raporlamayı yöneten servis sınıfı
public class BankaYoneticisi {
    private List<Hesap> hesapListesi;
    private double yesilTasarrufHavuzu = 0.0;
    private Random rastgele = new Random();

    // Başlangıçta kayıtlı verileri dosyadan yükler; kayıt yoksa örnek müşteri hesaplarını oluşturur
    public BankaYoneticisi() {
        this.hesapListesi = DosyaIslemleri.verileriYukle();
        if (this.hesapListesi.isEmpty()) {
            ornekVerileriYukle();
        }
    }

    // Sistem ilk kez çalıştırıldığında test için başlangıç hesaplarını oluşturur
    private void ornekVerileriYukle() {
        try {
            hesapListesi.add(new VadesizHesap(yeniHesapNoUret(), "Ahmet Yılmaz", 28500.0, "TR-348921"));
            hesapListesi.add(new VadeliHesap(yeniHesapNoUret(), "Zeynep Kaya", 64000.0, 25000.0));
            hesapListesi.add(new OgrenciHesabi(yeniHesapNoUret(), "Mehmet Demir", 2450.0, "İstanbul Teknik Üni."));
            hesapListesi.add(new OgrenciHesabi(yeniHesapNoUret(), "Elif Çelik", 115.0, "Boğaziçi Üniversitesi"));
            hesapListesi.add(new VadesizHesap(yeniHesapNoUret(), "Can Öztürk", 5400.0, "TR-904112"));
            DosyaIslemleri.verileriKaydet(hesapListesi);
        } catch (Exception ignored) {
        }
    }

    // do-while döngüsü ile mevcut hesaplarla çakışmayan benzersiz 5 haneli hesap numarası üretir
    public String yeniHesapNoUret() {
        String aday;
        boolean mevcut;
        do {
            int numara = 10000 + rastgele.nextInt(89999);
            aday = String.valueOf(numara);
            final String kontrol = aday;
            mevcut = hesapListesi.stream().anyMatch(h -> h.getHesapNo().equals(kontrol));
        } while (mevcut);
        return aday;
    }

    // Yeni hesabı listeye ekler ve diske kaydeder
    public void hesapEkle(Hesap hesap) {
        hesapListesi.add(hesap);
        DosyaIslemleri.verileriKaydet(hesapListesi);
    }

    // Hesap numarasına göre kaydı siler ve dosyayı günceller
    public boolean hesapSil(String hesapNo) {
        boolean silindi = hesapListesi.removeIf(h -> h.getHesapNo().equals(hesapNo));
        if (silindi) {
            DosyaIslemleri.verileriKaydet(hesapListesi);
        }
        return silindi;
    }

    // Hesap numarasına göre müşteri hesabını bulur; bulunamazsa HesapBulunamadiHatasi fırlatır
    public Hesap hesapBul(String hesapNo) throws HesapBulunamadiHatasi {
        if (hesapNo == null || hesapNo.trim().isEmpty()) {
            throw new HesapBulunamadiHatasi("Lütfen geçerli bir hesap numarası giriniz!");
        }
        for (Hesap h : hesapListesi) {
            if (h.getHesapNo().equals(hesapNo.trim())) {
                return h;
            }
        }
        throw new HesapBulunamadiHatasi("'" + hesapNo.trim() + "' numaralı hesap sistemde bulunamadı!");
    }

    // İlgili hesaba para yatırır ve değişikliği dosyaya kaydeder
    public void paraYatir(String hesapNo, double tutar) throws HesapBulunamadiHatasi, GecersizTutarHatasi {
        Hesap hesap = hesapBul(hesapNo);
        hesap.paraYatir(tutar);
        DosyaIslemleri.verileriKaydet(hesapListesi);
    }

    // Para çekme işlemini gerçekleştirir; mikro-tasarruf aktifse 10 TL katına yuvarlama farkını havuza ekler
    public double paraCek(String hesapNo, double tutar, boolean mikroTasarrufAktif)
            throws HesapBulunamadiHatasi, GecersizTutarHatasi, MaksimumCekimHatasi, MaksimumBakiyeHatasi {
        Hesap hesap = hesapBul(hesapNo);
        double tasarrufTutari = mikroTasarrufAktif ? hesap.mikroTasarrufHesapla(tutar) : 0.0;

        hesap.paraCek(tutar + tasarrufTutari);
        if (tasarrufTutari > 0) {
            yesilTasarrufHavuzu = Math.round((yesilTasarrufHavuzu + tasarrufTutari) * 100.0) / 100.0;
            hesap.karbonPuaniEkle(5);
        }
        DosyaIslemleri.verileriKaydet(hesapListesi);
        return tasarrufTutari;
    }

    public List<Hesap> tumHesaplariGetir() {
        return hesapListesi;
    }

    // Vadeli hesaplara dönem getirisi ve tüm hesaplara yeşil puan simülasyonu uygular
    public void donemSimulasyonuCalistir() {
        for (Hesap h : hesapListesi) {
            if (h instanceof VadeliHesap) {
                ((VadeliHesap) h).donemGetirisiUygula();
            } else {
                h.karbonPuaniEkle(2);
            }
        }
        DosyaIslemleri.verileriKaydet(hesapListesi);
    }

    // Kritik düşük bakiyeli hesaplara yeşil destek fonu aktarır
    public int kritikHesaplariDestekle() {
        int desteklenen = 0;
        for (Hesap h : hesapListesi) {
            if (h.kritikBakiyeMi()) {
                try {
                    h.paraYatir(500.0);
                    desteklenen++;
                } catch (GecersizTutarHatasi ignored) {
                }
            }
        }
        if (desteklenen > 0) {
            DosyaIslemleri.verileriKaydet(hesapListesi);
        }
        return desteklenen;
    }

    public void verileriDiskeKaydet() {
        DosyaIslemleri.verileriKaydet(hesapListesi);
    }

    // KPI Hesaplama Metotları (Ana ekrandaki üst bilgi kartları için)
    public int toplamHesapSayisi() {
        return hesapListesi.size();
    }

    public double toplamBakiye() {
        double toplam = 0;
        for (Hesap h : hesapListesi) {
            toplam += h.getBakiye();
        }
        return toplam;
    }

    public int kritikHesapSayisi() {
        int sayac = 0;
        for (Hesap h : hesapListesi) {
            if (h.kritikBakiyeMi()) sayac++;
        }
        return sayac;
    }

    public int toplamKarbonPuani() {
        int toplam = 0;
        for (Hesap h : hesapListesi) {
            toplam += h.getKarbonPuani();
        }
        return toplam;
    }

    public double getYesilTasarrufHavuzu() {
        return yesilTasarrufHavuzu;
    }

    // Excel uyumlu UTF-8 BOM + noktalı virgül (;) CSV dışa aktarma
    public void csvRaporKaydet(File dosya) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(dosya);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             BufferedWriter yazici = new BufferedWriter(osw)) {

            yazici.write('\uFEFF');
            yazici.write("Hesap No;Hesap Sahibi;Hesap Türü;Mevcut Bakiye (TL);Min. Limit (TL);Maks. Çekim (TL);Karbon Puanı;Özel Bilgi;Durum");
            yazici.newLine();

            for (Hesap h : hesapListesi) {
                String satir = String.format("%s;%s;%s;%.2f;%.2f;%.2f;%d;%s;%s",
                        h.getHesapNo(),
                        h.getSahipAdi(),
                        h.getHesapTuru(),
                        h.getBakiye(),
                        h.getMinimumBakiye(),
                        h.getMaksimumCekimLimiti(),
                        h.getKarbonPuani(),
                        h.getEkstraBilgi(),
                        h.getDurumMetni()
                );
                yazici.write(satir);
                yazici.newLine();
            }
        }
    }
}
