import arayuz.GirisEkrani;
import javax.swing.SwingUtilities;

// Uygulamanın başlangıç noktası (Entry Point)
public class Main {
    public static void main(String[] args) {
        // Swing arayüz bileşenlerini güvenli şekilde Event Dispatch Thread üzerinde başlatır
        SwingUtilities.invokeLater(() -> {
            GirisEkrani giris = new GirisEkrani();
            giris.setVisible(true);
        });
    }
}
