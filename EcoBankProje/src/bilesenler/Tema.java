package bilesenler;

import java.awt.Color;
import java.awt.Font;

// Uygulama genelinde kullanılan açık mor-beyaz kurumsal tema renk paleti ve tek renk buton sabitleri
public class Tema {
    // Beyaz ve Hafif Lila Yüzey Renkleri
    public static final Color ARKA_PLAN = new Color(255, 255, 255);
    public static final Color UST_SERIT_ARKA_PLAN = new Color(246, 243, 253);
    public static final Color SOL_MENU = new Color(246, 243, 253);
    public static final Color KART_ARKA_PLAN = new Color(255, 255, 255);
    public static final Color KART_YUZEY_IKINCIL = new Color(249, 247, 254);
    public static final Color KART_KENARLIK = new Color(226, 219, 245);
    public static final Color KUTU_KENARLIK = new Color(200, 190, 230);

    // Tablo seçili satır ve başlık renkleri
    public static final Color TABLO_SECIM = new Color(231, 222, 251);
    public static final Color TABLO_BASLIK = new Color(240, 235, 252);

    // Tek Renk Buton Sistemi (Tüm uygulama butonları için ortak yumuşak mor)
    public static final Color BUTON_ANA = new Color(124, 93, 209);
    public static final Color BUTON_HOVER = new Color(108, 77, 196);
    public static final Color BUTON_BASILI = new Color(92, 62, 177);
    public static final Color BUTON_KENARLIK = new Color(110, 80, 190);
    public static final Color BUTON_ALT_GOLGE = new Color(84, 56, 160);
    public static final Color BUTON_METIN = new Color(255, 255, 255);

    // Durum ve Gösterge Vurgu Renkleri (Kart şeritleri, KPI değerleri ve tablo durumları için)
    public static final Color ANA_YESIL = new Color(18, 109, 62);
    public static final Color ANA_YESIL_HOVER = new Color(16, 88, 50);
    public static final Color MAVI_VURGU = new Color(37, 99, 235);
    public static final Color MAVI_HOVER = new Color(29, 78, 216);
    public static final Color TURUNCU_UYARI = new Color(180, 83, 9);
    public static final Color TURUNCU_HOVER = new Color(146, 64, 14);
    public static final Color KIRMIZI_KRITIK = new Color(185, 28, 28);
    public static final Color KIRMIZI_HOVER = new Color(153, 27, 27);

    // Yüksek Kontrastlı Koyu Mor-Lacivert Metin Renkleri
    public static final Color METIN_ANA = new Color(38, 30, 66);
    public static final Color METIN_IKINCIL = new Color(112, 102, 142);

    // Yazı Tipleri
    public static final Font BASLIK_BUYUK = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font BASLIK_ORTA = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font KALIN = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font KPI_SAYI = new Font("Segoe UI", Font.BOLD, 24);
}
