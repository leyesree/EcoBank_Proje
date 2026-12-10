package model;

import istisnalar.GecersizTutarHatasi;

public class VadesizHesap extends Hesap {
    private static final long serialVersionUID = 1L;
    private String ticaretSicilNo;

    // Orijinal CurrentAccount kuralı: Minimum bakiye 5000 TL
    public VadesizHesap(String hesapNo, String sahipAdi, double baslangicBakiyesi, String ticaretSicilNo) throws GecersizTutarHatasi {
        super(hesapNo, sahipAdi, baslangicBakiyesi, 5000.0);
        setTicaretSicilNo(ticaretSicilNo);
    }

    public String getTicaretSicilNo() {
        return ticaretSicilNo;
    }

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

    @Override
    public String getDurumMetni() {
        if (kritikBakiyeMi()) return "Kritik Bakiye!";
        if (getKarbonPuani() >= 100) return "Yeşil Lider";
        return "Aktif";
    }
}
