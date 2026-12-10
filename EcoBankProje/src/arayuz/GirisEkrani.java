package arayuz;

import bilesenler.ArkaPlanPaneli;
import bilesenler.ModernButon;
import bilesenler.ModernMetinKutusu;
import bilesenler.ModernSifreKutusu;
import bilesenler.Tema;
import bilesenler.YuvarlakPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Yetkili personel girişini doğrulayan başlangıç ekranı
public class GirisEkrani extends JFrame {
    private ModernMetinKutusu txtKullaniciAdi;
    private ModernSifreKutusu txtSifre;

    public GirisEkrani() {
        setTitle("EcoBank | Yetkili Giriş Ekranı");
        setSize(460, 400);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Gradyan arka plan ve ortalanmış giriş kartı oluşturulur
        ArkaPlanPaneli arkaPlan = new ArkaPlanPaneli(Tema.ARKA_PLAN, Tema.KART_ARKA_PLAN);
        arkaPlan.setLayout(new GridBagLayout());
        arkaPlan.setBorder(new EmptyBorder(24, 24, 24, 24));
        setContentPane(arkaPlan);

        YuvarlakPanel kart = new YuvarlakPanel(18);
        kart.setLayout(new GridBagLayout());
        kart.setBorder(new EmptyBorder(26, 30, 26, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JLabel lblMarka = new JLabel("ECO-BANK", SwingConstants.CENTER);
        lblMarka.setFont(Tema.BASLIK_BUYUK);
        lblMarka.setForeground(Tema.ANA_YESIL);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        kart.add(lblMarka, gbc);

        JLabel lblAlt = new JLabel("Akıllı Yeşil Finans & Bankacılık Otomasyonu", SwingConstants.CENTER);
        lblAlt.setFont(Tema.NORMAL);
        lblAlt.setForeground(Tema.METIN_IKINCIL);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 4, 16, 4);
        kart.add(lblAlt, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 4, 6, 4);

        JLabel lblKullanici = new JLabel("Kullanıcı Adı:");
        lblKullanici.setFont(Tema.KALIN);
        lblKullanici.setForeground(Tema.METIN_IKINCIL);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        kart.add(lblKullanici, gbc);

        txtKullaniciAdi = new ModernMetinKutusu("admin");
        gbc.gridx = 1; gbc.weightx = 0.65;
        kart.add(txtKullaniciAdi, gbc);

        JLabel lblSifre = new JLabel("Şifre:");
        lblSifre.setFont(Tema.KALIN);
        lblSifre.setForeground(Tema.METIN_IKINCIL);
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.35;
        kart.add(lblSifre, gbc);

        txtSifre = new ModernSifreKutusu("admin");
        gbc.gridx = 1; gbc.weightx = 0.65;
        kart.add(txtSifre, gbc);

        JLabel lblIpucu = new JLabel("Varsayılan Giriş: admin / admin", SwingConstants.CENTER);
        lblIpucu.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblIpucu.setForeground(Tema.METIN_IKINCIL);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 4, 4, 4);
        kart.add(lblIpucu, gbc);

        // Giriş butonu ve Enter tuşu kısayolu
        ModernButon btnGiris = new ModernButon("Sisteme Giriş Yap", Tema.ANA_YESIL, Tema.ANA_YESIL_HOVER);
        btnGiris.setPreferredSize(new Dimension(220, 40));
        btnGiris.addActionListener(e -> girisKontrolEt());
        getRootPane().setDefaultButton(btnGiris);

        gbc.gridy = 5;
        gbc.insets = new Insets(12, 4, 0, 4);
        kart.add(btnGiris, gbc);

        arkaPlan.add(kart);
    }

    // Kullanıcı adı ve şifreyi kontrol ederek ana yönetim ekranını açar
    private void girisKontrolEt() {
        String kullanici = txtKullaniciAdi.getText().trim();
        String sifre = new String(txtSifre.getPassword()).trim();

        if (kullanici.equals("admin") && sifre.equals("admin")) {
            dispose();
            AnaPencere anaPencere = new AnaPencere();
            anaPencere.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Hatalı kullanıcı adı veya şifre! (Varsayılan: admin / admin)",
                    "Giriş Başarısız",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
