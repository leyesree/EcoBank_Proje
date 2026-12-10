package model;

import istisnalar.GecersizTutarHatasi;

// Hesap sınıfından türetilen vadesiz / ticari hesap sınıfı
public class VadesizHesap extends Hesap {
    private static final long serialVersionUID = 1L;
    private String ticaretSicilNo;

    // Vadesiz hesap kuralı: Minimum bakiye 5.000 TL olarak üst sınıfa iletilir
    public VadesizHesap(String hesapNo, String sahipAdi, double baslangicBakiyesi, String ticaretSicilNo) throws GecersizTutarHatasi {
        super(hesapNo, sahipAdi, baslangicBakiyesi, 5000.0);
        setTicaretSicilNo(ticaretSicilNo);
    }

    public String getTicaretSicilNo() {
        return ticaretSicilNo;
    }

    // Ticaret sicil numarasının boş girilmesini engelleyen doğrulama metodu
    public void setTicaretSicilNo(String ticaretSicilNo) {
        if (ticaretSicilNo == null || ticaretSicilNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticaret / Vergi Sicil No boş bırakılamaz!");
        }
        this.ticaretSicilNo = ticaretSicilNo.trim();
    }

    @Override
    public String getHesapTuru() {
        return "Vadesiz Hesap";
    }

    @Override
    public double getMaksimumCekimLimiti() {
        return 75000.0;
    }

    @Override
    public String getEkstraBilgi() {
        return "Sicil No: " + ticaretSicilNo;
    }

    // Bakiye ve karbon puanı durumuna göre tablo durum etiketini döndürür
    @Override
    public String getDurumMetni() {
        if (kritikBakiyeMi()) return "Kritik Bakiye!";
        if (getKarbonPuani() >= 100) return "Yeşil Lider";
        return "Aktif";
    }
}
