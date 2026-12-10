package arayuz;

import bilesenler.ModernButon;
import bilesenler.ModernMetinKutusu;
import bilesenler.Tema;
import bilesenler.YuvarlakPanel;
import model.Hesap;
import servis.BankaYoneticisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

// Müşteri hesaplarının, KPI kartlarının ve yeşil finans işlemlerinin yönetildiği açık temalı ana kontrol ekranı
public class AnaPencere extends JFrame {
    private BankaYoneticisi yonetici;

    private JLabel lblKpiToplamHesap, lblKpiToplamBakiye, lblKpiKritik, lblKpiKarbon;
    private JLabel lblDurumCubugu;
    private ModernMetinKutusu txtArama;
    private JComboBox<String> cmbFiltre;
    private JTable tablo;
    private DefaultTableModel tabloModeli;

    private Timer otomatikZamanlayici;
    private ModernButon btnOtomatikSimulasyon;

    public AnaPencere() {
        this.yonetici = new BankaYoneticisi();

        setTitle("EcoBank | Akıllı Yeşil Finans & Bankacılık Otomasyonu");
        setSize(1260, 760);
        setMinimumSize(new Dimension(1080, 660));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tema.ARKA_PLAN);
        setLayout(new BorderLayout());

        // Pencere kapatma tuşuna basıldığında verileri kaydederek güvenli çıkış yapar
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guvenliCikis();
            }
        });

        add(ustBaslikOlustur(), BorderLayout.NORTH);
        add(anaIcerikOlustur(), BorderLayout.CENTER);
        add(altDurumCubuguOlustur(), BorderLayout.SOUTH);

        verileriYenile();

        // Her 4 saniyede bir dönem getirisi ve yeşil puan simülasyonu
        otomatikZamanlayici = new Timer(4000, e -> {
            yonetici.donemSimulasyonuCalistir();
            verileriYenile();
            durumGuncelle("Canlı dönem getirisi ve yeşil karbon puanları güncellendi.");
        });
    }

    // Üst kurumsal başlık şeridi ile canlı arama ve filtreleme alanını oluşturur
    private JPanel ustBaslikOlustur() {
        JPanel ustBar = new JPanel(new BorderLayout(16, 0));
        ustBar.setBackground(Tema.ARKA_PLAN);
        ustBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.KART_KENARLIK),
                new EmptyBorder(14, 24, 14, 24)
        ));

        // Sol marka kimliği alanı
        JPanel markaPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        markaPaneli.setOpaque(false);

        JLabel lblLogo = new JLabel("EB", SwingConstants.CENTER);
        lblLogo.setOpaque(true);
        lblLogo.setBackground(Tema.BUTON_ANA);
        lblLogo.setForeground(Tema.BUTON_METIN);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblLogo.setPreferredSize(new Dimension(40, 40));

        JPanel baslikMetinleri = new JPanel();
        baslikMetinleri.setOpaque(false);
        baslikMetinleri.setLayout(new BoxLayout(baslikMetinleri, BoxLayout.Y_AXIS));

        JLabel lblMarka = new JLabel("ECO-BANK");
        lblMarka.setFont(Tema.BASLIK_BUYUK);
        lblMarka.setForeground(Tema.METIN_ANA);

        JLabel lblAltMarka = new JLabel("Müşteri Hesapları ve Yeşil Finans Yönetim Paneli");
        lblAltMarka.setFont(Tema.NORMAL);
        lblAltMarka.setForeground(Tema.METIN_IKINCIL);

        baslikMetinleri.add(lblMarka);
        baslikMetinleri.add(lblAltMarka);

        markaPaneli.add(lblLogo);
        markaPaneli.add(baslikMetinleri);

        // Sağ arama ve hesap türü filtreleme alanı
        JPanel filtrePaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        filtrePaneli.setOpaque(false);

        JLabel lblAra = new JLabel("Hızlı Ara:");
        lblAra.setForeground(Tema.METIN_ANA);
        lblAra.setFont(Tema.KALIN);

        // Arama kutusuna her harf yazıldığında tabloyu anlık filtreler
        txtArama = new ModernMetinKutusu(17);
        txtArama.setToolTipText("Hesap no veya müşteri adına göre canlı ara...");
        txtArama.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { tabloyuDoldur(); }
            public void removeUpdate(DocumentEvent e) { tabloyuDoldur(); }
            public void changedUpdate(DocumentEvent e) { tabloyuDoldur(); }
        });

        cmbFiltre = new JComboBox<>(new String[]{"Tüm Hesaplar", "Vadesiz Hesap", "Vadeli Hesap", "Öğrenci Hesabı"});
        cmbFiltre.setBackground(Tema.ARKA_PLAN);
        cmbFiltre.setForeground(Tema.METIN_ANA);
        cmbFiltre.setFont(Tema.NORMAL);
        cmbFiltre.setPreferredSize(new Dimension(155, 34));
        cmbFiltre.addActionListener(e -> tabloyuDoldur());

        filtrePaneli.add(lblAra);
        filtrePaneli.add(txtArama);
        filtrePaneli.add(cmbFiltre);

        ustBar.add(markaPaneli, BorderLayout.WEST);
        ustBar.add(filtrePaneli, BorderLayout.EAST);

        return ustBar;
    }

    // 4 KPI kartı, tek renkli işlem araç çubuğu ve geniş müşteri hesap tablosunu oluşturur
    private JPanel anaIcerikOlustur() {
        JPanel icerik = new JPanel(new BorderLayout(0, 16));
        icerik.setBackground(Tema.ARKA_PLAN);
        icerik.setBorder(new EmptyBorder(18, 24, 14, 24));

        JPanel ustBolum = new JPanel(new BorderLayout(0, 14));
        ustBolum.setOpaque(false);

        // 4 adet üst renk şeritli özet gösterge (KPI) kartı
        JPanel kpiPaneli = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiPaneli.setOpaque(false);

        lblKpiToplamHesap = new JLabel("0");
        lblKpiToplamBakiye = new JLabel("0,00 TL");
        lblKpiKritik = new JLabel("0");
        lblKpiKarbon = new JLabel("0 KP");

        kpiPaneli.add(kpiKartiOlustur("TOPLAM HESAP", lblKpiToplamHesap, Tema.ANA_YESIL));
        kpiPaneli.add(kpiKartiOlustur("TOPLAM BANKA MEVDUATI", lblKpiToplamBakiye, Tema.MAVI_VURGU));
        kpiPaneli.add(kpiKartiOlustur("KRİTİK LİMİT HESAP", lblKpiKritik, Tema.KIRMIZI_KRITIK));
        kpiPaneli.add(kpiKartiOlustur("YEŞİL KARBON PUANI", lblKpiKarbon, Tema.TURUNCU_UYARI));

        ustBolum.add(kpiPaneli, BorderLayout.NORTH);
        ustBolum.add(islemAracCubuguOlustur(), BorderLayout.CENTER);

        icerik.add(ustBolum, BorderLayout.NORTH);

        // Tam genişlikte açık renkli müşteri hesap tablosu kartı
        YuvarlakPanel tabloKarti = new YuvarlakPanel(8, Tema.KART_ARKA_PLAN, Tema.KART_KENARLIK, Tema.BUTON_ANA);
        tabloKarti.setLayout(new BorderLayout());
        tabloKarti.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Müşteri hesap tablosu sütunları (hücrelerin doğrudan düzenlenmesi kapalıdır)
        String[] sutunlar = {"Hesap No", "Hesap Sahibi", "Hesap Türü", "Mevcut Bakiye", "Min. Limit", "Karbon Puanı", "Özel Bilgi", "Durum"};
        tabloModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(tabloModeli);
        tabloStiliniAyarla();

        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.getViewport().setBackground(Tema.ARKA_PLAN);
        tabloKarti.add(kaydirma, BorderLayout.CENTER);

        icerik.add(tabloKarti, BorderLayout.CENTER);

        return icerik;
    }

    // Tüm işlem butonlarını tek renk kurumsal paletle iki satırlı araç çubuğunda düzenler
    private YuvarlakPanel islemAracCubuguOlustur() {
        YuvarlakPanel aracPaneli = new YuvarlakPanel(8, Tema.UST_SERIT_ARKA_PLAN, Tema.KART_KENARLIK);
        aracPaneli.setLayout(new GridLayout(2, 1, 0, 8));
        aracPaneli.setBorder(new EmptyBorder(12, 14, 12, 14));

        // 1. Satır: Hesap ve Bakiye İşlemleri
        JPanel birinciSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        birinciSatir.setOpaque(false);

        JLabel lblGrup1 = new JLabel("HESAP İŞLEMLERİ:");
        lblGrup1.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblGrup1.setForeground(Tema.METIN_IKINCIL);
        lblGrup1.setPreferredSize(new Dimension(122, 34));

        ModernButon btnHesapAc = aracButonu("+ Yeni Hesap Aç");
        btnHesapAc.addActionListener(e -> yeniHesapPenceresiAc());

        ModernButon btnParaYatir = aracButonu("Para Yatır");
        btnParaYatir.addActionListener(e -> islemPenceresiAc(true));

        ModernButon btnParaCek = aracButonu("Para Çek / Mikro-Tasarruf");
        btnParaCek.addActionListener(e -> islemPenceresiAc(false));

        ModernButon btnKritikDestek = aracButonu("Kritik Hesapları Destekle");
        btnKritikDestek.addActionListener(e -> {
            int adet = yonetici.kritikHesaplariDestekle();
            verileriYenile();
            if (adet > 0) {
                durumGuncelle(adet + " adet kritik hesap yeşil destek fonu ile güçlendirildi (+500 TL).");
            } else {
                durumGuncelle("Kritik bakiye sınırında hesap bulunmuyor.");
            }
        });

        ModernButon btnHesapSil = aracButonu("Seçili Hesabı Kapat");
        btnHesapSil.addActionListener(e -> seciliHesabiSil());

        birinciSatir.add(lblGrup1);
        birinciSatir.add(btnHesapAc);
        birinciSatir.add(btnParaYatir);
        birinciSatir.add(btnParaCek);
        birinciSatir.add(btnKritikDestek);
        birinciSatir.add(btnHesapSil);

        // 2. Satır: Simülasyon, Raporlama ve Sistem İşlemleri
        JPanel ikinciSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        ikinciSatir.setOpaque(false);

        JLabel lblGrup2 = new JLabel("SİSTEM & RAPOR:");
        lblGrup2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblGrup2.setForeground(Tema.METIN_IKINCIL);
        lblGrup2.setPreferredSize(new Dimension(122, 34));

        ModernButon btnGetiriUygula = aracButonu("Dönem Getirisi Uygula");
        btnGetiriUygula.addActionListener(e -> {
            yonetici.donemSimulasyonuCalistir();
            verileriYenile();
            durumGuncelle("Vadeli hesaplara dönem getirisi ve yeşil puan eklendi.");
        });

        btnOtomatikSimulasyon = aracButonu("▶ Otomatik Akış: KAPALI");
        btnOtomatikSimulasyon.addActionListener(e -> otomatikSimulasyonDegistir());

        ModernButon btnCsvRapor = aracButonu("CSV Raporu Dışa Aktar");
        btnCsvRapor.addActionListener(e -> csvRaporDisaAktar());

        ModernButon btnCikis = aracButonu("Kaydet ve Çıkış Yap");
        btnCikis.addActionListener(e -> guvenliCikis());

        ikinciSatir.add(lblGrup2);
        ikinciSatir.add(btnGetiriUygula);
        ikinciSatir.add(btnOtomatikSimulasyon);
        ikinciSatir.add(btnCsvRapor);
        ikinciSatir.add(btnCikis);

        aracPaneli.add(birinciSatir);
        aracPaneli.add(ikinciSatir);

        return aracPaneli;
    }

    private ModernButon aracButonu(String metin) {
        ModernButon btn = new ModernButon(metin);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 12, 35));
        return btn;
    }

    // Alt durum ve sürüm bilgisi çubuğunu oluşturur
    private JPanel altDurumCubuguOlustur() {
        JPanel altBar = new JPanel(new BorderLayout());
        altBar.setBackground(Tema.UST_SERIT_ARKA_PLAN);
        altBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.KART_KENARLIK),
                new EmptyBorder(9, 24, 9, 24)
        ));

        lblDurumCubugu = new JLabel("Sistem hazır. Veriler 'ecobank_veriler.dat' dosyasından yüklendi.");
        lblDurumCubugu.setFont(Tema.NORMAL);
        lblDurumCubugu.setForeground(Tema.METIN_ANA);

        JLabel lblVersiyon = new JLabel("v2.0 • Lila Kurumsal Tema • Katmanlı OOP Java Swing");
        lblVersiyon.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblVersiyon.setForeground(Tema.METIN_IKINCIL);

        altBar.add(lblDurumCubugu, BorderLayout.WEST);
        altBar.add(lblVersiyon, BorderLayout.EAST);

        return altBar;
    }

    private YuvarlakPanel kpiKartiOlustur(String baslik, JLabel degerEtiketi, Color vurguRengi) {
        YuvarlakPanel kart = new YuvarlakPanel(8, Tema.KART_ARKA_PLAN, Tema.KART_KENARLIK, vurguRengi);
        kart.setLayout(new BorderLayout(0, 6));
        kart.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBaslik.setForeground(Tema.METIN_IKINCIL);

        degerEtiketi.setFont(Tema.KPI_SAYI);
        degerEtiketi.setForeground(vurguRengi);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(degerEtiketi, BorderLayout.CENTER);
        return kart;
    }

    // Açık zeminli tablo renklerini ve durum sütunundaki özel renklendirmeleri ayarlar
    private void tabloStiliniAyarla() {
        tablo.setBackground(Tema.ARKA_PLAN);
        tablo.setForeground(Tema.METIN_ANA);
        tablo.setFont(Tema.NORMAL);
        tablo.setRowHeight(38);
        tablo.setShowVerticalLines(false);
        tablo.setGridColor(Tema.KART_KENARLIK);
        tablo.setSelectionBackground(Tema.TABLO_SECIM);
        tablo.setSelectionForeground(Tema.METIN_ANA);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader baslik = tablo.getTableHeader();
        baslik.setBackground(Tema.TABLO_BASLIK);
        baslik.setForeground(Tema.METIN_ANA);
        baslik.setFont(Tema.KALIN);
        baslik.setPreferredSize(new Dimension(0, 40));
        baslik.setReorderingAllowed(false);

        DefaultTableCellRenderer ozelCizici = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Tema.ARKA_PLAN : Tema.KART_YUZEY_IKINCIL);
                }
                c.setForeground(Tema.METIN_ANA);
                setFont(Tema.NORMAL);

                String metin = value != null ? value.toString() : "";
                if (column == 7) {
                    setFont(Tema.KALIN);
                    if (metin.equals("Yeşil Lider") || metin.equals("Yeşil Kampüs") || metin.equals("Yüksek Getiri")) {
                        c.setForeground(Tema.ANA_YESIL);
                    } else if (metin.equals("Kritik Bakiye!")) {
                        c.setForeground(Tema.KIRMIZI_KRITIK);
                    } else {
                        c.setForeground(Tema.MAVI_VURGU);
                    }
                } else if (column == 3) {
                    setFont(Tema.KALIN);
                }
                return c;
            }
        };

        for (int i = 0; i < tablo.getColumnCount(); i++) {
            tablo.getColumnModel().getColumn(i).setCellRenderer(ozelCizici);
        }
        tablo.getColumnModel().getColumn(0).setPreferredWidth(85);
        tablo.getColumnModel().getColumn(1).setPreferredWidth(155);
        tablo.getColumnModel().getColumn(6).setPreferredWidth(190);
    }

    // Üst KPI kartlarını ve tabloyu güncel hesap verileriyle yeniler
    private void verileriYenile() {
        lblKpiToplamHesap.setText(String.valueOf(yonetici.toplamHesapSayisi()));
        lblKpiToplamBakiye.setText(String.format("%,.2f TL", yonetici.toplamBakiye()));
        lblKpiKritik.setText(String.valueOf(yonetici.kritikHesapSayisi()));
        lblKpiKarbon.setText(yonetici.toplamKarbonPuani() + " KP");
        tabloyuDoldur();
    }

    // Arama metni ve seçili hesap türü filtresine göre tabloyu doldurur
    private void tabloyuDoldur() {
        tabloModeli.setRowCount(0);
        String arama = txtArama.getText().trim().toLowerCase();
        String seciliTur = (String) cmbFiltre.getSelectedItem();

        List<Hesap> liste = yonetici.tumHesaplariGetir();
        for (Hesap h : liste) {
            boolean isimVeyaNoUygun = h.getSahipAdi().toLowerCase().contains(arama)
                    || h.getHesapNo().toLowerCase().contains(arama);
            boolean turUygun = seciliTur.equals("Tüm Hesaplar") || h.getHesapTuru().equals(seciliTur);

            if (isimVeyaNoUygun && turUygun) {
                tabloModeli.addRow(new Object[]{
                        h.getHesapNo(),
                        h.getSahipAdi(),
                        h.getHesapTuru(),
                        String.format("%,.2f TL", h.getBakiye()),
                        String.format("%,.0f TL", h.getMinimumBakiye()),
                        h.getKarbonPuani() + " KP",
                        h.getEkstraBilgi(),
                        h.getDurumMetni()
                });
            }
        }
    }

    // 4 saniyelik otomatik dönem getirisi zamanlayıcısını başlatır veya durdurur (buton tek renk kalır)
    private void otomatikSimulasyonDegistir() {
        if (otomatikZamanlayici.isRunning()) {
            otomatikZamanlayici.stop();
            btnOtomatikSimulasyon.setText("▶ Otomatik Akış: KAPALI");
            btnOtomatikSimulasyon.renkGuncelle(Tema.BUTON_ANA, Tema.BUTON_HOVER);
            durumGuncelle("Otomatik dönem getirisi akışı durduruldu.");
        } else {
            otomatikZamanlayici.start();
            btnOtomatikSimulasyon.setText("⏸ Otomatik Akış: AÇIK");
            btnOtomatikSimulasyon.renkGuncelle(Tema.BUTON_ANA, Tema.BUTON_HOVER);
            durumGuncelle("Otomatik dönem getirisi akışı başlatıldı (4 sn aralıkla).");
        }
    }

    private void yeniHesapPenceresiAc() {
        HesapEkleDiyalog diyalog = new HesapEkleDiyalog(this, yonetici);
        diyalog.setVisible(true);
        if (diyalog.isEklendiMi()) {
            verileriYenile();
            durumGuncelle("Yeni banka hesabı oluşturuldu ve dosyaya kaydedildi.");
        }
    }

    // Tablodan seçili bir satır varsa hesap numarasını işlem penceresine otomatik aktarır
    private void islemPenceresiAc(boolean paraYatirmaMi) {
        String seciliHesapNo = "";
        int seciliSatir = tablo.getSelectedRow();
        if (seciliSatir != -1) {
            seciliHesapNo = tabloModeli.getValueAt(seciliSatir, 0).toString();
        }

        IslemDiyalog diyalog = new IslemDiyalog(this, yonetici, paraYatirmaMi, seciliHesapNo);
        diyalog.setVisible(true);
        if (diyalog.isIslemBasariliMi()) {
            verileriYenile();
            durumGuncelle(diyalog.getSonucMesaji() + " | Yeşil Tasarruf Havuzu: " + String.format("%.2f TL", yonetici.getYesilTasarrufHavuzu()));
        }
    }

    // Tablodan seçilen hesabı onay alarak sistemden siler
    private void seciliHesabiSil() {
        int seciliSatir = tablo.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen kapatmak istediğiniz hesabı tablodan seçiniz!", "Seçim Yok", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String hesapNo = tabloModeli.getValueAt(seciliSatir, 0).toString();
        String sahip = tabloModeli.getValueAt(seciliSatir, 1).toString();
        int onay = JOptionPane.showConfirmDialog(this,
                hesapNo + " numaralı (" + sahip + ") hesabı kapatmak istediğinize emin misiniz?",
                "Hesap Kapatma Onayı",
                JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            yonetici.hesapSil(hesapNo);
            verileriYenile();
            durumGuncelle(hesapNo + " numaralı hesap kapatıldı ve değişiklikler kaydedildi.");
        }
    }

    // JFileChooser ile kullanıcının seçtiği konuma CSV hesap raporu kaydeder
    private void csvRaporDisaAktar() {
        JFileChooser dosyaSecici = new JFileChooser();
        dosyaSecici.setDialogTitle("EcoBank Hesap Raporunu Kaydet");
        dosyaSecici.setSelectedFile(new File("EcoBank_Hesap_Raporu.csv"));
        dosyaSecici.setFileFilter(new FileNameExtensionFilter("CSV Dosyaları (*.csv)", "csv"));

        if (dosyaSecici.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File secilenDosya = dosyaSecici.getSelectedFile();
            if (!secilenDosya.getName().toLowerCase().endsWith(".csv")) {
                secilenDosya = new File(secilenDosya.getAbsolutePath() + ".csv");
            }
            try {
                yonetici.csvRaporKaydet(secilenDosya);
                durumGuncelle("Rapor dışa aktarıldı: " + secilenDosya.getName());
                JOptionPane.showMessageDialog(this, "Rapor başarıyla kaydedildi:\n" + secilenDosya.getAbsolutePath(), "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Dosya yazma hatası:\n" + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Tüm verileri dosyaya yazıp uygulamayı güvenli şekilde kapatır
    private void guvenliCikis() {
        yonetici.verileriDiskeKaydet();
        JOptionPane.showMessageDialog(this, "Tüm hesap verileri 'ecobank_veriler.dat' dosyasına kaydedildi.\nİyi günler dileriz!", "EcoBank Güvenli Çıkış", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    private void durumGuncelle(String mesaj) {
        lblDurumCubugu.setText("Son İşlem: " + mesaj);
    }
}
