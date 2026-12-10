package istisnalar;

// Tek seferde izin verilen maksimum çekim limiti aşıldığında fırlatılan özel istisna
public class MaksimumCekimHatasi extends Exception {
    private static final long serialVersionUID = 1L;

    public MaksimumCekimHatasi(String mesaj) {
        super(mesaj);
    }
}
