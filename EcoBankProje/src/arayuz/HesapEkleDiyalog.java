package arayuz;

import bilesenler.ModernButon;
import bilesenler.ModernMetinKutusu;
import bilesenler.Tema;
import bilesenler.YuvarlakPanel;
import istisnalar.GecersizTutarHatasi;
import model.Hesap;
import model.OgrenciHesabi;
import model.VadeliHesap;
import model.VadesizHesap;
import servis.BankaYoneticisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Yeni müşteri hesabı oluşturmak için kullanılan açık temalı modal diyalog penceresi
public class HesapEkleDiyalog extends JDialog {
    private BankaYoneticisi yonetici;
    private boolean eklendiMi = false;

    private JComboBox<String> cmbHesapTuru;
    private ModernMetinKutusu txtHesapNo, txtSahipAdi, txtBakiye, txtEkstra;
    private JLabel lblEkstra, lblKuralBilgisi;

    public HesapEkleDiyalog(JFrame ustPencere, BankaYoneticisi yonetici) {
        super(ustPencere, "Yeni Banka Hesabı Aç", true);
        this.yonetici = yonetici;

        setSize(480, 450);
        setLocationRelativeTo(ustPencere);
        setResizable(false);
        getContentPane().setBackground(Tema.ARKA_PLAN);
        setLayout(new BorderLayout(15, 15));

        YuvarlakPanel kart = new YuvarlakPanel(8, Tema.KART_ARKA_PLAN, Tema.KART_KENARLIK, Tema.BUTON_ANA);
        kart.setLayout(new GridBagLayout());
        kart.setBorder(new EmptyBorder(22, 24, 22, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JLabel lblBaslik = new JLabel("Yeni Müşteri Hesabı Oluştur");
        lblBaslik.setFont(Tema.BASLIK_ORTA);
        lblBaslik.setForeground(Tema.METIN_ANA);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        kart.add(lblBaslik, gbc);
        gbc.gridwidth = 1;

        cmbHesapTuru = new JComboBox<>(new String[]{"Vadesiz Hesap", "Vadeli Hesap", "Öğrenci Hesabı"});
        cmbHesapTuru.setBackground(Tema.ARKA_PLAN);
        cmbHesapTuru.setForeground(Tema.METIN_ANA);
        cmbHesapTuru.setFont(Tema.NORMAL);

        // Otomatik üretilen hesap numarası kullanıcı tarafından değiştirilemez
        txtHesapNo = new ModernMetinKutusu(yonetici.yeniHesapNoUret());
        txtHesapNo.setEditable(false);
        txtHesapNo.setBackground(Tema.UST_SERIT_ARKA_PLAN);
        txtHesapNo.setForeground(Tema.BUTON_ANA);
        txtHesapNo.setFont(Tema.KALIN);

        txtSahipAdi = new ModernMetinKutusu("");
        txtBakiye = new ModernMetinKutusu("6000");
        txtEkstra = new ModernMetinKutusu("TR-100245");

        satirEkle(kart, gbc, 1, "Hesap Türü:", cmbHesapTuru);
        satirEkle(kart, gbc, 2, "Otomatik Hesap No:", txtHesapNo);
        satirEkle(kart, gbc, 3, "Hesap Sahibi Adı:", txtSahipAdi);
        satirEkle(kart, gbc, 4, "Başlangıç Bakiyesi (TL):", txtBakiye);

        lblEkstra = etiketOlustur("Ticaret Sicil No:");
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.42;
        kart.add(lblEkstra, gbc);
        gbc.gridx = 1; gbc.weightx = 0.58;
        kart.add(txtEkstra, gbc);

        lblKuralBilgisi = new JLabel("Kural: Vadesiz hesap için minimum bakiye 5.000 TL'dir.");
        lblKuralBilgisi.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblKuralBilgisi.setForeground(Tema.METIN_IKINCIL);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        kart.add(lblKuralBilgisi, gbc);

        // Hesap türü değiştikçe ilgili kural ve alan etiketlerini günceller
        cmbHesapTuru.addActionListener(e -> alanlariGuncelle());

        JPanel pnlButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlButonlar.setOpaque(false);

        // Tek renk kurumsal buton stili
        ModernButon btnIptal = new ModernButon("İptal");
        btnIptal.setPreferredSize(new Dimension(105, 36));
        btnIptal.addActionListener(e -> dispose());

        ModernButon btnKaydet = new ModernButon("Hesabı Aç");
        btnKaydet.setPreferredSize(new Dimension(135, 36));
        btnKaydet.addActionListener(e -> kaydet());

        pnlButonlar.add(btnIptal);
        pnlButonlar.add(btnKaydet);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 4, 0, 4);
        kart.add(pnlButonlar, gbc);

        JPanel disSarmalayici = new JPanel(new BorderLayout());
        disSarmalayici.setBackground(Tema.ARKA_PLAN);
        disSarmalayici.setBorder(new EmptyBorder(15, 15, 15, 15));
        disSarmalayici.add(kart, BorderLayout.CENTER);

        add(disSarmalayici, BorderLayout.CENTER);
    }

    // Seçilen hesap türüne göre özel bilgi alanını ve kural açıklamasını günceller
    private void alanlariGuncelle() {
        int secim = cmbHesapTuru.getSelectedIndex();
        if (secim == 0) {
            lblEkstra.setText("Ticaret Sicil No:");
            txtEkstra.setText("TR-100245");
            txtBakiye.setText("6000");
            lblKuralBilgisi.setText("Kural: Vadesiz hesap için minimum bakiye 5.000 TL'dir.");
        } else if (secim == 1) {
            lblEkstra.setText("Maks. Çekim Limiti (TL):");
            txtEkstra.setText("15000");
            txtBakiye.setText("3000");
            lblKuralBilgisi.setText("Kural: Vadeli hesap min. bakiye 2.000 TL, dönem getirisi %5'tir.");
        } else {
            lblEkstra.setText("Üniversite / Okul Adı:");
            txtEkstra.setText("İstanbul Teknik Üniversitesi");
            txtBakiye.setText("500");
            lblKuralBilgisi.setText("Kural: Öğrenci hesabı min. bakiye 100 TL, çekimlerde %2 yeşil iade!");
        }
    }

    // Form verilerini doğrular, uygun alt sınıf nesnesini oluşturur ve yöneticiye ekler
    private void kaydet() {
        try {
            String hesapNo = txtHesapNo.getText().trim();
            String sahip = txtSahipAdi.getText();
            double bakiye = Double.parseDouble(txtBakiye.getText().trim().replace(",", "."));
            String ekstra = txtEkstra.getText().trim();

            Hesap yeniHesap;
            int secim = cmbHesapTuru.getSelectedIndex();
            if (secim == 0) {
                yeniHesap = new VadesizHesap(hesapNo, sahip, bakiye, ekstra);
            } else if (secim == 1) {
                double maksCekim = Double.parseDouble(ekstra.replace(",", "."));
                yeniHesap = new VadeliHesap(hesapNo, sahip, bakiye, maksCekim);
            } else {
                yeniHesap = new OgrenciHesabi(hesapNo, sahip, bakiye, ekstra);
            }

            yonetici.hesapEkle(yeniHesap);
            eklendiMi = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lütfen bakiye ve limit alanlarına geçerli sayısal değer giriniz!", "Format Hatası", JOptionPane.ERROR_MESSAGE);
        } catch (GecersizTutarHatasi | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hesap Kuralı Uyarısı", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isEklendiMi() {
        return eklendiMi;
    }

    private void satirEkle(JPanel panel, GridBagConstraints gbc, int satir, String etiket, JComponent bilesen) {
        gbc.gridx = 0; gbc.gridy = satir; gbc.weightx = 0.42;
        panel.add(etiketOlustur(etiket), gbc);
        gbc.gridx = 1; gbc.weightx = 0.58;
        panel.add(bilesen, gbc);
    }

    private JLabel etiketOlustur(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setForeground(Tema.METIN_ANA);
        lbl.setFont(Tema.KALIN);
        return lbl;
    }
}
