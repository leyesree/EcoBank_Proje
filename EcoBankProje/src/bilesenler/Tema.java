package bilesenler;

import java.awt.Color;
import java.awt.Font;

// Uygulama genelinde kullanılan koyu tema renk paleti ve yazı tipi sabitleri
public class Tema {
    // Arka Plan ve Kart Renkleri
    public static final Color ARKA_PLAN = new Color(15, 23, 42);
    public static final Color SOL_MENU = new Color(20, 29, 47);
    public static final Color KART_ARKA_PLAN = new Color(30, 41, 59);
    public static final Color KART_KENARLIK = new Color(51, 65, 85);

    // Durum ve Aksiyon Renkleri
    public static final Color ANA_YESIL = new Color(16, 185, 129);
    public static final Color ANA_YESIL_HOVER = new Color(5, 150, 105);
    public static final Color MAVI_VURGU = new Color(59, 130, 246);
    public static final Color MAVI_HOVER = new Color(37, 99, 235);
    public static final Color TURUNCU_UYARI = new Color(245, 158, 11);
    public static final Color TURUNCU_HOVER = new Color(217, 119, 6);
    public static final Color KIRMIZI_KRITIK = new Color(239, 68, 68);
    public static final Color KIRMIZI_HOVER = new Color(220, 38, 38);

    // Metin Renkleri
    public static final Color METIN_ANA = new Color(248, 250, 252);
    public static final Color METIN_IKINCIL = new Color(148, 163, 184);

    // Yazı Tipleri
    public static final Font BASLIK_BUYUK = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font BASLIK_ORTA = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font KALIN = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font KPI_SAYI = new Font("Segoe UI", Font.BOLD, 25);
}
