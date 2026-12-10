package istisnalar;

// Girilen hesap numarasına ait kayıt bulunamadığında veya alan boş bırakıldığında fırlatılan özel istisna
public class HesapBulunamadiHatasi extends Exception {
    private static final long serialVersionUID = 1L;

    public HesapBulunamadiHatasi(String mesaj) {
        super(mesaj);
    }
}
