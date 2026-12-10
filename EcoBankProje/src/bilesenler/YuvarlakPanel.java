package bilesenler;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Köşeleri yuvarlatılmış ve kenarlıklı kart görünümü sağlayan özel JPanel bileşeni
public class YuvarlakPanel extends JPanel {
    private int koseYaricapi;
    private Color arkaPlanRengi;
    private Color kenarlikRengi;

    public YuvarlakPanel(int koseYaricapi, Color arkaPlanRengi, Color kenarlikRengi) {
        this.koseYaricapi = koseYaricapi;
        this.arkaPlanRengi = arkaPlanRengi;
        this.kenarlikRengi = kenarlikRengi;
        setOpaque(false);
    }

    public YuvarlakPanel(int koseYaricapi) {
        this(koseYaricapi, Tema.KART_ARKA_PLAN, Tema.KART_KENARLIK);
    }

    // Anti-aliasing kullanarak pürüzsüz yuvarlak köşeli arka plan ve kenarlık çizer
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(arkaPlanRengi);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, koseYaricapi, koseYaricapi);

        if (kenarlikRengi != null) {
            g2.setColor(kenarlikRengi);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, koseYaricapi, koseYaricapi);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
