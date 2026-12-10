package model;

import istisnalar.GecersizTutarHatasi;

public class VadeliHesap extends Hesap {
    private static final long serialVersionUID = 1L;
    private double faizOrani = 0.05; // Orijinal SavingsAccount %5 getiri oranı
    private double maksimumCekimLimiti;

    // Orijinal SavingsAccount kuralı: Minimum bakiye 2000 TL ve özel maksimum çekim limiti
    public VadeliHesap(String hesapNo, String sahipAdi, double baslangicBakiyesi, double maksimumCekimLimiti) throws GecersizTutarHatasi {
        super(hesapNo, sahipAdi, baslangicBakiyesi, 2000.0);
        setMaksimumCekimLimiti(maksimumCekimLimiti);
    }

    protected VadeliHesap(String hesapNo, String sahipAdi, double baslangicBakiyesi, double minimumBakiye, double maksimumCekimLimiti) throws GecersizTutarHatasi {
        super(hesapNo, sahipAdi, baslangicBakiyesi, minimumBakiye);
        setMaksimumCekimLimiti(maksimumCekimLimiti);
    }

    public double getFaizOrani() {
        return faizOrani;
    }

    public double getNetBakiye() {
        return Math.round((getBakiye() + (getBakiye() * faizOrani)) * 100.0) / 100.0;
    }

    public void setMaksimumCekimLimiti(double maksimumCekimLimiti) {
        if (maksimumCekimLimiti <= 0) {
            throw new IllegalArgumentException("Maksimum çekim limiti 0 TL'den büyük olmalıdır!");
        }
        this.maksimumCekimLimiti = maksimumCekimLimiti;
    }

    public void donemGetirisiUygula() {
        double kazanc = getBakiye() * (faizOrani / 12.0);
        setBakiye(Math.round((getBakiye() + kazanc) * 100.0) / 100.0);
        karbonPuaniEkle(5);
    }

    @Override
    public String getHesapTuru() {
        return "Vadeli Hesap";
    }

    @Override
    public double getMaksimumCekimLimiti() {
        return maksimumCekimLimiti;
    }

    @Override
    public String getEkstraBilgi() {
        return "Çekim Limiti: " + String.format("%,.0f TL", maksimumCekimLimiti);
    }

    @Override
    public String getDurumMetni() {
        if (kritikBakiyeMi()) return "Kritik Bakiye!";
        if (getBakiye() >= 50000) return "Yüksek Getiri";
        return "Aktif";
    }
}
