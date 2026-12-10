package veri;

import model.Hesap;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

// Hesap verilerinin yerel ikili (binary) dosyaya kaydedilmesini ve okunmasını yöneten sınıf
public class DosyaIslemleri {
    private static final String DOSYA_YOLU = "ecobank_veriler.dat";

    // Hesap listesini serileştirerek diske kaydeder
    public static void verileriKaydet(List<Hesap> hesapListesi) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DOSYA_YOLU))) {
            out.writeObject(hesapListesi);
            out.flush();
        } catch (IOException e) {
            System.err.println("Veri kaydetme hatası: " + e.getMessage());
        }
    }

    // Uygulama açılışında kayıtlı hesap dosyasını okur; dosya yoksa boş liste döndürür
    @SuppressWarnings("unchecked")
    public static List<Hesap> verileriYukle() {
        File dosya = new File(DOSYA_YOLU);
        if (!dosya.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream oin = new ObjectInputStream(new FileInputStream(dosya))) {
            Object okunan = oin.readObject();
            if (okunan instanceof List<?>) {
                return (List<Hesap>) okunan;
            }
        } catch (Exception e) {
            System.err.println("Veri okuma hatası: " + e.getMessage());
        }
        return new ArrayList<>();
    }
}
