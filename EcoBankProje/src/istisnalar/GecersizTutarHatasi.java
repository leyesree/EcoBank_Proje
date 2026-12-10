package istisnalar;

// Sıfır, negatif veya minimum başlangıç bakiyesinin altındaki tutarlar için fırlatılan özel istisna
public class GecersizTutarHatasi extends Exception {
    private static final long serialVersionUID = 1L;

    public GecersizTutarHatasi(String mesaj) {
        super(mesaj);
    }
}
