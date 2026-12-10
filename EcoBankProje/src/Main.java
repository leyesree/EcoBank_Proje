import arayuz.GirisEkrani;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GirisEkrani giris = new GirisEkrani();
            giris.setVisible(true);
        });
    }
}
