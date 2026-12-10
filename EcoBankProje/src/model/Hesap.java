package model;

import istisnalar.GecersizTutarHatasi;
import istisnalar.MaksimumBakiyeHatasi;
import istisnalar.MaksimumCekimHatasi;

import java.io.Serializable;

// Tüm hesap türleri için ortak özellikleri ve temel kuralları tanımlayan soyut (abstract) ana sınıf
public abstract class Hesap implements Serializable {
    private static final long serialVersionUID = 1L;

    // Kapsülleme (Encapsulation) gereği sınıf değişkenleri private tanımlanmıştır
    private String hesapNo;
    private String sahipAdi;
    private double bakiye;
    private double minimumBakiye;
    private int karbonPuani;

    // Kurucu metot: Hesap numarası ve minimum bakiye doğrulaması yaparak hesabı başlatır
    public Hesap(String hesapNo, String sahipAdi, double baslangicBakiyesi, double minimumBakiye) throws GecersizTutarHatasi {
        if (hesapNo == null || hesapNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Hesap numarası boş bırakılamaz!");
        }
        if (baslangicBakiyesi < minimumBakiye) {
            throw new GecersizTutarHatasi("Başlangıç bakiyesi minimum limit olan " + String.format("%.2f TL", minimumBakiye) + " altında olamaz!");
        }
        this.hesapNo = hesapNo.trim();
        setSahipAdi(sahipAdi);
        this.bakiye = baslangicBakiyesi;
        this.minimumBakiye = minimumBakiye;
        this.karbonPuani = 15; // Kağıtsız dijital hesap açılış bonusu
    }

    // Polimorfizm: Alt sınıfların kendi kurallarına göre dolduracağı soyut metotlar
    public abstract String getHesapTuru();
    public abstract double getMaksimumCekimLimiti();
    public abstract String getEkstraBilgi();
    public abstract String getDurumMetni();

    // Hesaba para yatırır ve tutara göre yeşil karbon puanı kazandırır
    public void paraYatir(double tutar) throws GecersizTutarHatasi {
        if (tutar <= 0) {
            throw new GecersizTutarHatasi("Yatırılacak tutar 0 TL'den büyük olmalıdır!");
        }
        this.bakiye = Math.round((this.bakiye + tutar) * 100.0) / 100.0;
        this.karbonPuani += (int) Math.max(1, tutar / 150);
    }

    // Çekim limiti ve minimum bakiye kurallarını kontrol ederek hesaptan para çeker
    public void paraCek(double tutar) throws GecersizTutarHatasi, MaksimumCekimHatasi, MaksimumBakiyeHatasi {
        if (tutar <= 0) {
            throw new GecersizTutarHatasi("Çekilecek tutar 0 TL'den büyük olmalıdır!");
        }
        if (tutar > getMaksimumCekimLimiti()) {
            throw new MaksimumCekimHatasi("Tek seferde maksimum çekim limiti (" + String.format("%.2f TL", getMaksimumCekimLimiti()) + ") aşıldı!");
        }
        if ((this.bakiye - tutar) < this.minimumBakiye) {
            throw new MaksimumBakiyeHatasi("Yetersiz bakiye! Hesapta en az " + String.format("%.2f TL", this.minimumBakiye) + " minimum bakiye kalmalıdır.");
        }
        this.bakiye = Math.round((this.bakiye - tutar) * 100.0) / 100.0;
    }

    // Sürdürülebilirlik Özelliği: Küsuratları en yakın 10 TL katına yuvarlayarak yeşil tasarruf hesaplar
    public double mikroTasarrufHesapla(double islemTutari) {
        double kalan = islemTutari % 10.0;
        if (kalan == 0) return 0.0;
        return Math.round((10.0 - kalan) * 100.0) / 100.0;
    }

    // Bakiyenin minimum limitin %25 yakınına veya altına düşüp düşmediğini kontrol eder
    public boolean kritikBakiyeMi() {
        return this.bakiye <= (this.minimumBakiye * 1.25);
    }

    // Hesaba yeşil karbon puanı ekler
    public void karbonPuaniEkle(int puan) {
        if (puan > 0) {
            this.karbonPuani += puan;
        }
    }

    // Kapsülleme: Getter ve Setter metotları
    public String getHesapNo() {
        return hesapNo;
    }

    public String getSahipAdi() {
        return sahipAdi;
    }

    public void setSahipAdi(String sahipAdi) {
        if (sahipAdi == null || sahipAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Hesap sahibi adı boş bırakılamaz!");
        }
        this.sahipAdi = sahipAdi.trim();
    }

    public double getBakiye() {
        return bakiye;
    }

    protected void setBakiye(double bakiye) {
        this.bakiye = bakiye;
    }

    public double getMinimumBakiye() {
        return minimumBakiye;
    }

    protected void setMinimumBakiye(double minimumBakiye) {
        this.minimumBakiye = minimumBakiye;
    }

    public int getKarbonPuani() {
        return karbonPuani;
    }
}
