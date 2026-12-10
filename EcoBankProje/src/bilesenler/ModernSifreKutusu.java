package bilesenler;

import javax.swing.BorderFactory;
import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// Giriş ekranı için odaklanma efektli özel şifre kutusu
public class ModernSifreKutusu extends JPasswordField {
    private Color pasifKenarlik = Tema.KART_KENARLIK;
    private Color aktifKenarlik = Tema.ANA_YESIL;

    public ModernSifreKutusu(String varsayilanSifre) {
        super(varsayilanSifre);
        setBackground(Tema.ARKA_PLAN);
        setForeground(Tema.METIN_ANA);
        setCaretColor(Tema.ANA_YESIL);
        setFont(Tema.NORMAL);
        kenarlikAyarla(pasifKenarlik);

        // Kutu seçildiğinde yeşil kenarlık vurgusu uygular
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
