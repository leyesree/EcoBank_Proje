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

// Müşteri hesaplarının, KPI kartlarının ve yeşil finans işlemlerinin yönetildiği ana kontrol ekranı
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
        setSize(1240, 740);
        setMinimumSize(new Dimension(1040, 650));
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

        add(solMenuOlustur(), BorderLayout.WEST);
        add(anaIcerikOlustur(), BorderLayout.CENTER);

        verileriYenile();

        // Her 4 saniyede bir dönem getirisi ve yeşil puan simülasyonu
        otomatikZamanlayici = new Timer(4000, e -> {
            yonetici.donemSimulasyonuCalistir();
            verileriYenile();
            durumGuncelle("Canlı dönem getirisi ve yeşil karbon puanları güncellendi.");
        });
    }

    // Sol taraftaki işlem butonları menüsünü oluşturur
    private JPanel solMenuOlustur() {
        JPanel solMenu = new JPanel();
        solMenu.setPreferredSize(new Dimension(250, 0));
        solMenu.setBackground(Tema.SOL_MENU);
        solMenu.setLayout(new BoxLayout(solMenu, BoxLayout.Y_AXIS));
        solMenu.setBorder(new EmptyBorder(25, 18, 25, 18));

        JLabel lblMarka = new JLabel("ECO-BANK");
        lblMarka.setFont(Tema.BASLIK_BUYUK);
        lblMarka.setForeground(Tema.ANA_YESIL);
        lblMarka.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAltMarka = new JLabel("Akıllı Finans Kontrol Paneli");
        lblAltMarka.setFont(Tema.NORMAL);
        lblAltMarka.setForeground(Tema.METIN_IKINCIL);
        lblAltMarka.setAlignmentX(Component.LEFT_ALIGNMENT);

        solMenu.add(lblMarka);
        solMenu.add(Box.createVerticalStrut(4));
        solMenu.add(lblAltMarka);
        solMenu.add(Box.createVerticalStrut(26));

        ModernButon btnHesapAc = menuButonu("+ Yeni Hesap Aç", Tema.ANA_YESIL, Tema.ANA_YESIL_HOVER);
        btnHesapAc.addActionListener(e -> yeniHesapPenceresiAc());

        ModernButon btnParaYatir = menuButonu("Para Yatır", Tema.MAVI_VURGU, Tema.MAVI_HOVER);
        btnParaYatir.addActionListener(e -> islemPenceresiAc(true));

        ModernButon btnParaCek = menuButonu("Para Çek / Mikro-Tasarruf", Tema.MAVI_VURGU, Tema.MAVI_HOVER);
        btnParaCek.addActionListener(e -> islemPenceresiAc(false));

        ModernButon btnGetiriUygula = menuButonu("Dönem Getirisi Uygula", Tema.KART_KENARLIK, Tema.MAVI_VURGU);
        btnGetiriUygula.addActionListener(e -> {
            yonetici.donemSimulasyonuCalistir();
            verileriYenile();
            durumGuncelle("Vadeli hesaplara dönem getirisi ve yeşil puan eklendi.");
        });

        btnOtomatikSimulasyon = menuButonu("▶ Otomatik Akış: KAPALI", Tema.KART_KENARLIK, Tema.MAVI_HOVER);
        btnOtomatikSimulasyon.addActionListener(e -> otomatikSimulasyonDegistir());

        ModernButon btnKritikDestek = menuButonu("Kritik Hesapları Destekle", Tema.TURUNCU_UYARI, Tema.TURUNCU_HOVER);
        btnKritikDestek.addActionListener(e -> {
            int adet = yonetici.kritikHesaplariDestekle();
            verileriYenile();
            if (adet > 0) {
                durumGuncelle(adet + " adet kritik hesap yeşil destek fonu ile güçlendirildi (+500 TL).");
            } else {
                durumGuncelle("Kritik bakiye sınırında hesap bulunmuyor.");
            }
        });

        ModernButon btnHesapSil = menuButonu("Seçili Hesabı Kapat", Tema.KIRMIZI_KRITIK, Tema.KIRMIZI_HOVER);
        btnHesapSil.addActionListener(e -> seciliHesabiSil());

        ModernButon btnCsvRapor = menuButonu("CSV Raporu Dışa Aktar", Tema.KART_KENARLIK, Tema.ANA_YESIL);
        btnCsvRapor.addActionListener(e -> csvRaporDisaAktar());

        ModernButon btnCikis = menuButonu("Kaydet ve Çıkış Yap", Tema.KART_ARKA_PLAN, Tema.KIRMIZI_KRITIK);
        btnCikis.addActionListener(e -> guvenliCikis());

        solMenu.add(btnHesapAc);
        solMenu.add(Box.createVerticalStrut(10));
        solMenu.add(btnParaYatir);
        solMenu.add(Box.createVerticalStrut(10));
        solMenu.add(btnParaCek);
        solMenu.add(Box.createVerticalStrut(18));
        solMenu.add(btnGetiriUygula);
        solMenu.add(Box.createVerticalStrut(10));
        solMenu.add(btnOtomatikSimulasyon);
        solMenu.add(Box.createVerticalStrut(10));
        solMenu.add(btnKritikDestek);
        solMenu.add(Box.createVerticalStrut(18));
        solMenu.add(btnHesapSil);
        solMenu.add(Box.createVerticalStrut(10));
        solMenu.add(btnCsvRapor);
        solMenu.add(Box.createVerticalStrut(10));
        solMenu.add(btnCikis);

        solMenu.add(Box.createVerticalGlue());

        JLabel lblVersiyon = new JLabel("v2.0 • Katmanlı OOP Java Swing");
        lblVersiyon.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblVersiyon.setForeground(Tema.METIN_IKINCIL);
        lblVersiyon.setAlignmentX(Component.LEFT_ALIGNMENT);
        solMenu.add(lblVersiyon);

        return solMenu;
    }

    private ModernButon menuButonu(String metin, Color normal, Color hover) {
        ModernButon btn = new ModernButon(metin, normal, hover);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    // Üst arama/filtre alanı, 4 KPI kartı, müşteri tablosu ve alt durum çubuğunu oluşturur
    private JPanel anaIcerikOlustur() {
        JPanel icerik = new JPanel(new BorderLayout(0, 18));
        icerik.setBackground(Tema.ARKA_PLAN);
        icerik.setBorder(new EmptyBorder(22, 24, 18, 24));

        JPanel ustBolum = new JPanel(new BorderLayout(0, 16));
        ustBolum.setOpaque(false);

        JPanel baslikSatiri = new JPanel(new BorderLayout());
        baslikSatiri.setOpaque(false);

        JLabel lblBaslik = new JLabel("Müşteri Hesapları ve Yeşil Finans Yönetimi");
        lblBaslik.setFont(Tema.BASLIK_BUYUK);
        lblBaslik.setForeground(Tema.METIN_ANA);
        baslikSatiri.add(lblBaslik, BorderLayout.WEST);

        JPanel filtrePaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filtrePaneli.setOpaque(false);

        // Arama kutusuna her harf yazıldığında tabloyu anlık filtreler
        txtArama = new ModernMetinKutusu(16);
        txtArama.setToolTipText("Hesap no veya müşteri adına göre canlı ara...");
        txtArama.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { tabloyuDoldur(); }
            public void removeUpdate(DocumentEvent e) { tabloyuDoldur(); }
            public void changedUpdate(DocumentEvent e) { tabloyuDoldur(); }
        });

        cmbFiltre = new JComboBox<>(new String[]{"Tüm Hesaplar", "Vadesiz Hesap", "Vadeli Hesap", "Öğrenci Hesabı"});
        cmbFiltre.setBackground(Tema.KART_ARKA_PLAN);
        cmbFiltre.setForeground(Tema.METIN_ANA);
        cmbFiltre.setFont(Tema.NORMAL);
        cmbFiltre.addActionListener(e -> tabloyuDoldur());

        JLabel lblAra = new JLabel("Ara:");
        lblAra.setForeground(Tema.METIN_IKINCIL);
        lblAra.setFont(Tema.KALIN);

        filtrePaneli.add(lblAra);
        filtrePaneli.add(txtArama);
        filtrePaneli.add(cmbFiltre);

        baslikSatiri.add(filtrePaneli, BorderLayout.EAST);
        ustBolum.add(baslikSatiri, BorderLayout.NORTH);

        // 4 adet özet gösterge (KPI) kartı
        JPanel kpiPaneli = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiPaneli.setOpaque(false);

        lblKpiToplamHesap = new JLabel("0");
        lblKpiToplamBakiye = new JLabel("0,00 TL");
        lblKpiKritik = new JLabel("0");
        lblKpiKarbon = new JLabel("0 Puan");

        kpiPaneli.add(kpiKartiOlustur("TOPLAM HESAP", lblKpiToplamHesap, Tema.METIN_ANA));
        kpiPaneli.add(kpiKartiOlustur("TOPLAM BANKA MEVDUATI", lblKpiToplamBakiye, Tema.MAVI_VURGU));
        kpiPaneli.add(kpiKartiOlustur("KRİTİK LİMİT HESAP", lblKpiKritik, Tema.KIRMIZI_KRITIK));
        kpiPaneli.add(kpiKartiOlustur("YEŞİL KARBON PUANI", lblKpiKarbon, Tema.ANA_YESIL));

        ustBolum.add(kpiPaneli, BorderLayout.CENTER);
        icerik.add(ustBolum, BorderLayout.NORTH);

        YuvarlakPanel tabloKarti = new YuvarlakPanel(16);
        tabloKarti.setLayout(new BorderLayout());
        tabloKarti.setBorder(new EmptyBorder(14, 14, 14, 14));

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
        kaydirma.getViewport().setBackground(Tema.KART_ARKA_PLAN);
        tabloKarti.add(kaydirma, BorderLayout.CENTER);

        icerik.add(tabloKarti, BorderLayout.CENTER);

        lblDurumCubugu = new JLabel("Sistem hazır. Veriler 'ecobank_veriler.dat' dosyasından yüklendi.");
        lblDurumCubugu.setFont(Tema.NORMAL);
        lblDurumCubugu.setForeground(Tema.METIN_IKINCIL);
        icerik.add(lblDurumCubugu, BorderLayout.SOUTH);

        return icerik;
    }

    private YuvarlakPanel kpiKartiOlustur(String baslik, JLabel degerEtiketi, Color vurguRengi) {
        YuvarlakPanel kart = new YuvarlakPanel(14);
        kart.setLayout(new BorderLayout(0, 6));
        kart.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBaslik.setForeground(Tema.METIN_IKINCIL);

        degerEtiketi.setFont(Tema.KPI_SAYI);
        degerEtiketi.setForeground(vurguRengi);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(degerEtiketi, BorderLayout.CENTER);
        return kart;
    }

    // Tablo renklerini ve durum sütunundaki özel uyarı renklendirmelerini ayarlar
    private void tabloStiliniAyarla() {
        tablo.setBackground(Tema.KART_ARKA_PLAN);
        tablo.setForeground(Tema.METIN_ANA);
        tablo.setFont(Tema.NORMAL);
        tablo.setRowHeight(38);
        tablo.setShowVerticalLines(false);
        tablo.setGridColor(Tema.KART_KENARLIK);
        tablo.setSelectionBackground(new Color(51, 65, 85));
        tablo.setSelectionForeground(Tema.METIN_ANA);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader baslik = tablo.getTableHeader();
        baslik.setBackground(Tema.ARKA_PLAN);
        baslik.setForeground(Tema.METIN_IKINCIL);
        baslik.setFont(Tema.KALIN);
        baslik.setPreferredSize(new Dimension(0, 40));
        baslik.setReorderingAllowed(false);

        DefaultTableCellRenderer ozelCizici = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Tema.KART_ARKA_PLAN : new Color(25, 35, 52));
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
        tablo.getColumnModel().getColumn(1).setPreferredWidth(150);
        tablo.getColumnModel().getColumn(6).setPreferredWidth(185);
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

    // 4 saniyelik otomatik dönem getirisi zamanlayıcısını başlatır veya durdurur
    private void otomatikSimulasyonDegistir() {
        if (otomatikZamanlayici.isRunning()) {
            otomatikZamanlayici.stop();
            btnOtomatikSimulasyon.setText("▶ Otomatik Akış: KAPALI");
            btnOtomatikSimulasyon.renkGuncelle(Tema.KART_KENARLIK, Tema.MAVI_HOVER);
            durumGuncelle("Otomatik dönem getirisi akışı durduruldu.");
        } else {
            otomatikZamanlayici.start();
            btnOtomatikSimulasyon.setText("⏸ Otomatik Akış: AÇIK");
            btnOtomatikSimulasyon.renkGuncelle(Tema.KIRMIZI_KRITIK, Tema.KIRMIZI_HOVER);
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
