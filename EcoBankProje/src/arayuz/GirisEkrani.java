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

// Yetkili personel girişini doğrulayan açık renkli kurumsal başlangıç ekranı
public class GirisEkrani extends JFrame {
    private ModernMetinKutusu txtKullaniciAdi;
    private ModernSifreKutusu txtSifre;

    public GirisEkrani() {
        setTitle("EcoBank | Yetkili Giriş Ekranı");
        setSize(470, 440);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Açık arka plan ve üst vurgulu merkezi giriş kartı oluşturulur
        ArkaPlanPaneli arkaPlan = new ArkaPlanPaneli(Tema.ARKA_PLAN, Tema.UST_SERIT_ARKA_PLAN);
        arkaPlan.setLayout(new GridBagLayout());
        arkaPlan.setBorder(new EmptyBorder(24, 24, 24, 24));
        setContentPane(arkaPlan);

        YuvarlakPanel kart = new YuvarlakPanel(10, Tema.KART_ARKA_PLAN, Tema.KART_KENARLIK, Tema.BUTON_ANA);
        kart.setLayout(new GridBagLayout());
        kart.setBorder(new EmptyBorder(28, 32, 28, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 2, 5, 2);

        // Kurumsal amblem rozeti
        JPanel rozetKapsayici = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        rozetKapsayici.setOpaque(false);
        JLabel lblRozet = new JLabel("EB", SwingConstants.CENTER);
        lblRozet.setOpaque(true);
        lblRozet.setBackground(Tema.BUTON_ANA);
        lblRozet.setForeground(Tema.BUTON_METIN);
        lblRozet.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblRozet.setPreferredSize(new Dimension(44, 44));
        rozetKapsayici.add(lblRozet);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 2, 10, 2);
        kart.add(rozetKapsayici, gbc);

        JLabel lblMarka = new JLabel("ECO-BANK", SwingConstants.CENTER);
        lblMarka.setFont(Tema.BASLIK_BUYUK);
        lblMarka.setForeground(Tema.METIN_ANA);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 2, 2, 2);
        kart.add(lblMarka, gbc);

        JLabel lblAlt = new JLabel("Akıllı Yeşil Finans & Bankacılık Otomasyonu", SwingConstants.CENTER);
        lblAlt.setFont(Tema.NORMAL);
        lblAlt.setForeground(Tema.METIN_IKINCIL);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 2, 18, 2);
        kart.add(lblAlt, gbc);

        JLabel lblKullanici = new JLabel("Kullanıcı Adı");
        lblKullanici.setFont(Tema.KALIN);
        lblKullanici.setForeground(Tema.METIN_ANA);
        gbc.gridy = 3;
        gbc.insets = new Insets(2, 2, 4, 2);
        kart.add(lblKullanici, gbc);

        txtKullaniciAdi = new ModernMetinKutusu("admin");
        txtKullaniciAdi.setPreferredSize(new Dimension(320, 36));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 2, 10, 2);
        kart.add(txtKullaniciAdi, gbc);

        JLabel lblSifre = new JLabel("Şifre");
        lblSifre.setFont(Tema.KALIN);
        lblSifre.setForeground(Tema.METIN_ANA);
        gbc.gridy = 5;
        gbc.insets = new Insets(2, 2, 4, 2);
        kart.add(lblSifre, gbc);

        txtSifre = new ModernSifreKutusu("admin");
        txtSifre.setPreferredSize(new Dimension(320, 36));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 2, 8, 2);
        kart.add(txtSifre, gbc);

        JLabel lblIpucu = new JLabel("Varsayılan Giriş: admin / admin", SwingConstants.CENTER);
        lblIpucu.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblIpucu.setForeground(Tema.METIN_IKINCIL);
        gbc.gridy = 7;
        gbc.insets = new Insets(4, 2, 6, 2);
        kart.add(lblIpucu, gbc);

        // Tek renk kurumsal giriş butonu ve Enter tuşu kısayolu
        ModernButon btnGiris = new ModernButon("Sisteme Giriş Yap");
        btnGiris.setPreferredSize(new Dimension(320, 40));
        btnGiris.addActionListener(e -> girisKontrolEt());
        getRootPane().setDefaultButton(btnGiris);

        gbc.gridy = 8;
        gbc.insets = new Insets(8, 2, 0, 2);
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
