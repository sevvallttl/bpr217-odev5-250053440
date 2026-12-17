package depo;

import model.Kitap;
import model.OkumaOturumu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {
    private static final Path KITAPLAR_YOLU = Path.of("veri", "kitaplar.csv");
    private static final Path OTURUMLAR_YOLU = Path.of("veri", "oturumlar.csv");
    private static final String KITAP_BASLIK = "kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan";
    private static final String OTURUM_BASLIK = "kitapKodu;tarih;okunanSayfa";

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        klasorHazirla(KITAPLAR_YOLU);
        try (BufferedWriter yazici = Files.newBufferedWriter(KITAPLAR_YOLU, StandardCharsets.UTF_8)) {
            yazici.write(KITAP_BASLIK);
            yazici.newLine();
            for (Kitap kitap : kitaplar) {
                yazici.write(kitap.csvSatirinaCevir());
                yazici.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> kitaplar = new ArrayList<>();
        if (Files.notExists(KITAPLAR_YOLU)) {
            System.out.println("kitaplar.csv bulunamadı, boş liste ile başlanıyor.");
            return kitaplar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        try (BufferedReader okuyucu = Files.newBufferedReader(KITAPLAR_YOLU, StandardCharsets.UTF_8)) {
            String satir = okuyucu.readLine(); // başlık satırı
            int satirNo = 1;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    kitaplar.add(Kitap.csvSatirindanOlustur(satir));
                    yuklenen++;
                } catch (IllegalArgumentException hata) {
                    atlanan++;
                    System.out.println("kitaplar.csv " + satirNo + ". satır atlandı: " + hata.getMessage());
                }
            }
        }
        System.out.println("kitaplar.csv yüklendi: " + yuklenen + " kayıt yüklendi, " + atlanan + " satır atlandı.");
        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        klasorHazirla(OTURUMLAR_YOLU);
        try (BufferedWriter yazici = Files.newBufferedWriter(OTURUMLAR_YOLU, StandardCharsets.UTF_8)) {
            yazici.write(OTURUM_BASLIK);
            yazici.newLine();
            for (OkumaOturumu oturum : oturumlar) {
                yazici.write(oturum.csvSatirinaCevir());
                yazici.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        if (Files.notExists(OTURUMLAR_YOLU)) {
            System.out.println("oturumlar.csv bulunamadı, boş liste ile başlanıyor.");
            return oturumlar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        try (BufferedReader okuyucu = Files.newBufferedReader(OTURUMLAR_YOLU, StandardCharsets.UTF_8)) {
            String satir = okuyucu.readLine(); // başlık satırı
            int satirNo = 1;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    oturumlar.add(OkumaOturumu.csvSatirindanOlustur(satir));
                    yuklenen++;
                } catch (IllegalArgumentException hata) {
                    atlanan++;
                    System.out.println("oturumlar.csv " + satirNo + ". satır atlandı: " + hata.getMessage());
                }
            }
        }
        System.out.println("oturumlar.csv yüklendi: " + yuklenen + " kayıt yüklendi, " + atlanan + " satır atlandı.");
        return oturumlar;
    }

    private void klasorHazirla(Path dosyaYolu) throws IOException {
        Path klasor = dosyaYolu.getParent();
        if (klasor != null && Files.notExists(klasor)) {
            Files.createDirectories(klasor);
        }
    }
}