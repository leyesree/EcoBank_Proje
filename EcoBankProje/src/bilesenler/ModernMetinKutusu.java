package bilesenler;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// Açık zeminli ve odaklanıldığında (Focus) çerçevesi belirginleşen özel metin giriş kutusu
public class ModernMetinKutusu extends JTextField {
    private Color pasifKenarlik = Tema.KUTU_KENARLIK;
    private Color aktifKenarlik = Tema.BUTON_ANA;

    public ModernMetinKutusu(String varsayilanMetin) {
        super(varsayilanMetin);
        stilUygula();
    }

    public ModernMetinKutusu(int sutunSayisi) {
        super(sutunSayisi);
        stilUygula();
    }

    // Açık tema renklerini ve odaklanma dinleyicisini ayarlar
    private void stilUygula() {
        setBackground(Tema.ARKA_PLAN);
        setForeground(Tema.METIN_ANA);
        setCaretColor(Tema.BUTON_ANA);
        setFont(Tema.NORMAL);
        kenarlikAyarla(pasifKenarlik, false);

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                kenarlikAyarla(aktifKenarlik, true);
            }

            @Override
            public void focusLost(FocusEvent e) {
                kenarlikAyarla(pasifKenarlik, false);
            }
        });
    }

    private void kenarlikAyarla(Color renk, boolean odakli) {
        if (odakli) {
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(renk, 2),
                    new EmptyBorder(6, 9, 6, 9)
            ));
        } else {
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(renk, 1),
                    new EmptyBorder(7, 10, 7, 10)
            ));
        }
    }
}
