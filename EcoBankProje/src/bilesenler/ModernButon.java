package bilesenler;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Fare etkileşimli (hover) ve yuvarlatılmış köşeli özel buton bileşeni
public class ModernButon extends JButton {
    private Color normalRenk;
    private Color hoverRenk;
    private Color aktifRenk;
    private int koseYaricapi = 12;

    public ModernButon(String metin, Color normalRenk, Color hoverRenk) {
        super(metin);
        this.normalRenk = normalRenk;
        this.hoverRenk = hoverRenk;
        this.aktifRenk = normalRenk;

        setForeground(Tema.METIN_ANA);
        setFont(Tema.KALIN);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Fare butonun üzerine geldiğinde ve ayrıldığında rengi günceller
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                aktifRenk = hoverRenk;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                aktifRenk = normalRenk;
                repaint();
            }
        });
    }

    // Buton renklerini çalışma zamanında değiştirmek için kullanılır
    public void renkGuncelle(Color yeniNormal, Color yeniHover) {
        this.normalRenk = yeniNormal;
        this.hoverRenk = yeniHover;
        this.aktifRenk = yeniNormal;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(aktifRenk);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), koseYaricapi, koseYaricapi);

        g2.dispose();
        super.paintComponent(g);
    }
}
