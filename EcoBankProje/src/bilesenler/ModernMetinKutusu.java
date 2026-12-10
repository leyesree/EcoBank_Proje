package bilesenler;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// Odaklanıldığında (Focus) kenarlık rengi değişen özel metin giriş kutusu
public class ModernMetinKutusu extends JTextField {
    private Color pasifKenarlik = Tema.KART_KENARLIK;
    private Color aktifKenarlik = Tema.ANA_YESIL;

    public ModernMetinKutusu(String varsayilanMetin) {
        super(varsayilanMetin);
        stilUygula();
    }

    public ModernMetinKutusu(int sutunSayisi) {
        super(sutunSayisi);
        stilUygula();
    }

    // Koyu tema renklerini ve odaklanma dinleyicisini ayarlar
    private void stilUygula() {
        setBackground(Tema.ARKA_PLAN);
        setForeground(Tema.METIN_ANA);
        setCaretColor(Tema.ANA_YESIL);
        setFont(Tema.NORMAL);
        kenarlikAyarla(pasifKenarlik);

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                kenarlikAyarla(aktifKenarlik);
            }

            @Override
            public void focusLost(FocusEvent e) {
                kenarlikAyarla(pasifKenarlik);
            }
        });
    }

    private void kenarlikAyarla(Color renk) {
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(renk, 1),
                new EmptyBorder(7, 10, 7, 10)
        ));
    }
}
