package bilesenler;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Tek renk kurumsal palete sahip, keskin köşeli ve alt derinlik çizgili özel buton bileşeni
public class ModernButon extends JButton {
    private Color normalRenk;
    private Color hoverRenk;
    private Color aktifRenk;
    private boolean basiliMi = false;
    private int koseYaricapi = 4;

    // Varsayılan olarak uygulamanın tek renk kurumsal buton stilini kullanır
    public ModernButon(String metin) {
        this(metin, Tema.BUTON_ANA, Tema.BUTON_HOVER);
    }

    public ModernButon(String metin, Color normalRenk, Color hoverRenk) {
        super(metin);
        this.normalRenk = Tema.BUTON_ANA;
        this.hoverRenk = Tema.BUTON_HOVER;
        this.aktifRenk = this.normalRenk;

        setForeground(Tema.BUTON_METIN);
        setFont(Tema.KALIN);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setBorder(new EmptyBorder(8, 14, 9, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Fare üzerine geldiğinde ve tıklandığında ton ve derinlik geçişi uygular
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!basiliMi) {
                    aktifRenk = ModernButon.this.hoverRenk;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                basiliMi = false;
                aktifRenk = ModernButon.this.normalRenk;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                basiliMi = true;
                aktifRenk = Tema.BUTON_BASILI;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                basiliMi = false;
                aktifRenk = contains(e.getPoint()) ? ModernButon.this.hoverRenk : ModernButon.this.normalRenk;
                repaint();
            }
        });
    }

    // Buton metni/durumu güncellendiğinde tek renk bütünlüğünü koruyarak yeniler
    public void renkGuncelle(Color yeniNormal, Color yeniHover) {
        this.normalRenk = Tema.BUTON_ANA;
        this.hoverRenk = Tema.BUTON_HOVER;
        this.aktifRenk = this.normalRenk;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int genislik = getWidth();
        int yukseklik = getHeight();
        int dikeyKayma = basiliMi ? 1 : 0;

        // Tıklanmamış durumda alt kenarda 2px derinlik çizgisi çizer
        if (!basiliMi) {
            g2.setColor(Tema.BUTON_ALT_GOLGE);
            g2.fillRoundRect(0, 2, genislik - 1, yukseklik - 3, koseYaricapi, koseYaricapi);
        }

        // Ana tek renk gövde
        g2.setColor(aktifRenk);
        g2.fillRoundRect(0, dikeyKayma, genislik - 1, yukseklik - 3, koseYaricapi, koseYaricapi);

        // İnce geometrik dış çerçeve
        g2.setColor(Tema.BUTON_KENARLIK);
        g2.drawRoundRect(0, dikeyKayma, genislik - 1, yukseklik - 3, koseYaricapi, koseYaricapi);

        g2.dispose();
        super.paintComponent(g);
    }
}
