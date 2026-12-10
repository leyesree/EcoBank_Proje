package istisnalar;

// Para çekme işlemi sonucunda hesap bakiyesi minimum limitin altına düşeceğinde fırlatılan özel istisna
public class MaksimumBakiyeHatasi extends Exception {
    private static final long serialVersionUID = 1L;

    public MaksimumBakiyeHatasi(String mesaj) {
        super(mesaj);
    }
}
