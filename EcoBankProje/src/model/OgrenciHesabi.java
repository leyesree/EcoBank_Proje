package model;

import istisnalar.GecersizTutarHatasi;
import istisnalar.MaksimumBakiyeHatasi;
import istisnalar.MaksimumCekimHatasi;

// Çok seviyeli kalıtım: Hesap -> VadeliHesap -> OgrenciHesabi
public class OgrenciHesabi extends VadeliHesap {
    private static final long serialVersionUID = 1L;
    private String okulAdi;

    // Öğrenci hesabı kuralı: Minimum bakiye 100 TL, maksimum çekim limiti 20.000 TL
    public OgrenciHesabi(String hesapNo, String sahipAdi, double baslangicBakiyesi, String okulAdi) throws GecersizTutarHatasi {
        super(hesapNo, sahipAdi, baslangicBakiyesi, 100.0, 20000.0);
        setOkulAdi(okulAdi);
    }

    public String getOkulAdi() {
        return okulAdi;
    }

    public void setOkulAdi(String okulAdi) {
        if (okulAdi == null || okulAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Üniversite / Kurum adı boş bırakılamaz!");
        }
        this.okulAdi = okulAdi.trim();
    }

    // Polimorfik para çekme: Çekim işleminden sonra tutarın %2'si yeşil kampüs iadesi olarak bakiyeye eklenir
    @Override
    public void paraCek(double tutar) throws GecersizTutarHatasi, MaksimumCekimHatasi, MaksimumBakiyeHatasi {
        super.paraCek(tutar);
        // Öğrenciye özel %2 yeşil kampüs ulaşım iadesi
        double iade = Math.round((tutar * 0.02) * 100.0) / 100.0;
        setBakiye(Math.round((getBakiye() + iade) * 100.0) / 100.0);
        karbonPuaniEkle(4);
    }

    @Override
    public String getHesapTuru() {
        return "Öğrenci Hesabı";
    }

    @Override
    public String getEkstraBilgi() {
        return "Kurum: " + okulAdi;
    }

    @Override
    public String getDurumMetni() {
        if (kritikBakiyeMi()) return "Kritik Bakiye!";
        if (getKarbonPuani() >= 50) return "Yeşil Kampüs";
        return "Aktif";
    }
}
