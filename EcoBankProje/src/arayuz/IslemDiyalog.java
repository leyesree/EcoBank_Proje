package arayuz;

import bilesenler.ModernButon;
import bilesenler.ModernMetinKutusu;
import bilesenler.Tema;
import bilesenler.YuvarlakPanel;
import istisnalar.GecersizTutarHatasi;
import istisnalar.HesapBulunamadiHatasi;
import istisnalar.MaksimumBakiyeHatasi;
import istisnalar.MaksimumCekimHatasi;
import servis.BankaYoneticisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Hesaba para yatırma ve hesaptan mikro-tasarruflu para çekme işlemlerini yürüten diyalog
public class IslemDiyalog extends JDialog {
    private BankaYoneticisi yonetici;
    private boolean paraYatirmaMi;
    private boolean islemBasariliMi = false;
    private String sonucMesaji = "";

    private ModernMetinKutusu txtHesapNo, txtTutar;
    private JCheckBox chkMikroTasarruf;

    public IslemDiyalog(JFrame ustPencere, BankaYoneticisi yonetici, boolean paraYatirmaMi, String seciliHesapNo) {
        super(ustPencere, paraYatirmaMi ? "Hesaba Para Yatır" : "Hesaptan Para Çek", true);
        this.yonetici = yonetici;
        this.paraYatirmaMi = paraYatirmaMi;

        setSize(440, paraYatirmaMi ? 300 : 340);
        setLocationRelativeTo(ustPencere);
        setResizable(false);
        getContentPane().setBackground(Tema.ARKA_PLAN);
        setLayout(new BorderLayout(15, 15));

        YuvarlakPanel kart = new YuvarlakPanel(16);
        kart.setLayout(new GridBagLayout());
        kart.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 4, 7, 4);

        JLabel lblBaslik = new JLabel(paraYatirmaMi ? "Hesaba Para Yatırma İşlemi" : "Hesaptan Para Çekme İşlemi");
        lblBaslik.setFont(Tema.BASLIK_ORTA);
        lblBaslik.setForeground(paraYatirmaMi ? Tema.ANA_YESIL : Tema.MAVI_VURGU);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        kart.add(lblBaslik, gbc);
        gbc.gridwidth = 1;

        JLabel lblHesapNo = new JLabel("Hesap Numarası:");
        lblHesapNo.setForeground(Tema.METIN_IKINCIL);
        lblHesapNo.setFont(Tema.KALIN);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.4;
        kart.add(lblHesapNo, gbc);

        txtHesapNo = new ModernMetinKutusu(seciliHesapNo);
        gbc.gridx = 1; gbc.weightx = 0.6;
        kart.add(txtHesapNo, gbc);

        JLabel lblTutar = new JLabel("İşlem Tutarı (TL):");
        lblTutar.setForeground(Tema.METIN_IKINCIL);
        lblTutar.setFont(Tema.KALIN);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.4;
        kart.add(lblTutar, gbc);

        txtTutar = new ModernMetinKutusu("");
        gbc.gridx = 1; gbc.weightx = 0.6;
        kart.add(txtTutar, gbc);

        // Para çekme ekranında isteğe bağlı Yeşil Mikro-Tasarruf onay kutusu gösterilir
        int butonSatiri = 3;
        if (!paraYatirmaMi) {
            chkMikroTasarruf = new JCheckBox("Yeşil Mikro-Tasarruf (10 TL katına yuvarla)");
            chkMikroTasarruf.setOpaque(false);
            chkMikroTasarruf.setForeground(Tema.ANA_YESIL);
            chkMikroTasarruf.setFont(new Font("Segoe UI", Font.BOLD, 12));
            chkMikroTasarruf.setSelected(true);
            gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
            kart.add(chkMikroTasarruf, gbc);
            butonSatiri = 4;
        }

        JPanel pnlButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlButonlar.setOpaque(false);

        ModernButon btnIptal = new ModernButon("İptal", Tema.KART_KENARLIK, Tema.METIN_IKINCIL);
        btnIptal.setPreferredSize(new Dimension(100, 36));
        btnIptal.addActionListener(e -> dispose());

        ModernButon btnOnayla = new ModernButon(
                paraYatirmaMi ? "Para Yatır" : "Para Çek",
                paraYatirmaMi ? Tema.ANA_YESIL : Tema.MAVI_VURGU,
                paraYatirmaMi ? Tema.ANA_YESIL_HOVER : Tema.MAVI_HOVER
        );
        btnOnayla.setPreferredSize(new Dimension(130, 36));
        btnOnayla.addActionListener(e -> islemiGerceklestir());

        pnlButonlar.add(btnIptal);
        pnlButonlar.add(btnOnayla);

        gbc.gridx = 0; gbc.gridy = butonSatiri; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 4, 0, 4);
        kart.add(pnlButonlar, gbc);

        JPanel disSarmalayici = new JPanel(new BorderLayout());
        disSarmalayici.setBackground(Tema.ARKA_PLAN);
        disSarmalayici.setBorder(new EmptyBorder(15, 15, 15, 15));
        disSarmalayici.add(kart, BorderLayout.CENTER);

        add(disSarmalayici, BorderLayout.CENTER);
    }

    // Kullanıcıdan onay aldıktan sonra işlemi gerçekleştirir ve özel bankacılık hatalarını yakalar
    private void islemiGerceklestir() {
        try {
            String hesapNo = txtHesapNo.getText().trim();
            double tutar = Double.parseDouble(txtTutar.getText().trim().replace(",", "."));

            int onay = JOptionPane.showConfirmDialog(this,
                    hesapNo + " numaralı hesap için " + String.format("%.2f TL", tutar) +
                            (paraYatirmaMi ? " para yatırma" : " para çekme") + " işlemini onaylıyor musunuz?",
                    "İşlem Onayı",
                    JOptionPane.YES_NO_OPTION);

            if (onay != JOptionPane.YES_OPTION) {
                return;
            }

            if (paraYatirmaMi) {
                yonetici.paraYatir(hesapNo, tutar);
                sonucMesaji = hesapNo + " hesabına " + String.format("%.2f TL", tutar) + " yatırıldı.";
                JOptionPane.showMessageDialog(this, "Para yatırma işlemi başarıyla tamamlandı!", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            } else {
                boolean mikroAktif = chkMikroTasarruf != null && chkMikroTasarruf.isSelected();
                double tasarruf = yonetici.paraCek(hesapNo, tutar, mikroAktif);
                if (tasarruf > 0) {
                    sonucMesaji = hesapNo + " hesabından " + String.format("%.2f TL", tutar) + " çekildi (+" + String.format("%.2f TL", tasarruf) + " Yeşil Mikro-Tasarruf).";
                    JOptionPane.showMessageDialog(this,
                            "Para çekme başarılı!\nYeşil Mikro-Tasarruf Havuzuna " + String.format("%.2f TL", tasarruf) + " aktarıldı (+5 Karbon Puanı).",
                            "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    sonucMesaji = hesapNo + " hesabından " + String.format("%.2f TL", tutar) + " çekildi.";
                    JOptionPane.showMessageDialog(this, "Para çekme işlemi başarıyla tamamlandı!", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                }
            }

            islemBasariliMi = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lütfen tutar alanına geçerli bir sayı giriniz!", "Format Hatası", JOptionPane.ERROR_MESSAGE);
        } catch (HesapBulunamadiHatasi | GecersizTutarHatasi | MaksimumCekimHatasi | MaksimumBakiyeHatasi ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Bankacılık İşlem Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isIslemBasariliMi() {
        return islemBasariliMi;
    }

    public String getSonucMesaji() {
        return sonucMesaji;
    }
}
