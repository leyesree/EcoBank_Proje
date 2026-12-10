package bilesenler;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

// Açık zemin üzerinde ince kenarlıklı ve isteğe bağlı üst vurgu şeritli kart bileşeni
public class YuvarlakPanel extends JPanel {
    private int koseYaricapi;
    private Color arkaPlanRengi;
    private Color kenarlikRengi;
    private Color ustSeritRengi;

    public YuvarlakPanel(int koseYaricapi, Color arkaPlanRengi, Color kenarlikRengi, Color ustSeritRengi) {
        this.koseYaricapi = koseYaricapi;
        this.arkaPlanRengi = arkaPlanRengi;
        this.kenarlikRengi = kenarlikRengi;
        this.ustSeritRengi = ustSeritRengi;
        setOpaque(false);
    }

    public YuvarlakPanel(int koseYaricapi, Color arkaPlanRengi, Color kenarlikRengi) {
        this(koseYaricapi, arkaPlanRengi, kenarlikRengi, null);
    }

    public YuvarlakPanel(int koseYaricapi) {
        this(koseYaricapi, Tema.KART_ARKA_PLAN, Tema.KART_KENARLIK, null);
    }

    // Pürüzsüz kenarlı açık kart ve varsa üst vurgu şeridini çizer
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int genislik = getWidth() - 1;
        int yukseklik = getHeight() - 1;
        Shape kartSekli = new RoundRectangle2D.Float(0, 0, genislik, yukseklik, koseYaricapi, koseYaricapi);

        g2.setColor(arkaPlanRengi);
        g2.fill(kartSekli);

        if (ustSeritRengi != null) {
            Shape eskiKlip = g2.getClip();
            g2.setClip(kartSekli);
            g2.setColor(ustSeritRengi);
            g2.fillRect(0, 0, getWidth(), 4);
            g2.setClip(eskiKlip);
        }

        if (kenarlikRengi != null) {
            g2.setColor(kenarlikRengi);
            g2.draw(kartSekli);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
