package bilesenler;

import javax.swing.BorderFactory;
import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// Açık tema giriş ekranı için odaklanma efektli özel şifre kutusu
public class ModernSifreKutusu extends JPasswordField {
    private Color pasifKenarlik = Tema.KUTU_KENARLIK;
    private Color aktifKenarlik = Tema.BUTON_ANA;

    public ModernSifreKutusu(String varsayilanSifre) {
        super(varsayilanSifre);
        setBackground(Tema.ARKA_PLAN);
        setForeground(Tema.METIN_ANA);
        setCaretColor(Tema.BUTON_ANA);
        setFont(Tema.NORMAL);
        kenarlikAyarla(pasifKenarlik, false);

        // Kutu seçildiğinde kurumsal vurgu çerçevesi uygular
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
