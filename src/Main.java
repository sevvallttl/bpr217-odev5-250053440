import depo.CsvKitapDeposu;
import depo.KitapDeposu;
import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;
import servis.Kitaplik;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("BPR217 Ödev 5 Şevval Tutal | 250053440");

        KitapDeposu depo = new CsvKitapDeposu();
        List<Kitap> baslangicKitaplari;
        List<OkumaOturumu> baslangicOturumlari;

        try {
            baslangicKitaplari = depo.kitaplariYukle();
            baslangicOturumlari = depo.oturumlariYukle();
        } catch (IOException hata) {
            System.out.println("Veriler yüklenirken dosya hatası oluştu: " + hata.getMessage());
            return;
        }

        Kitaplik kitaplik = new Kitaplik(baslangicKitaplari, baslangicOturumlari);

        boolean devam = true;
        while (devam) {
            menuYazdir();
            String secim = SCANNER.nextLine().trim();

            try {
                switch (secim) {
                    case "1" -> kitapEkleMenusu(kitaplik);
                    case "2" -> kitaplariListeleMenusu(kitaplik);
                    case "3" -> kitaplariFiltreleMenusu(kitaplik);
                    case "4" -> okumaOturumuEkleMenusu(kitaplik);
                    case "5" -> puanVerMenusu(kitaplik);
                    case "6" -> istatistikleriGoster(kitaplik);
                    case "7" -> kitapSilMenusu(kitaplik);
                    case "8" -> kaydet(depo, kitaplik);
                    case "0" -> {
                        kaydet(depo, kitaplik);
                        System.out.println("Programdan çıkılıyor...");
                        devam = false;
                    }
                    default -> System.out.println("Geçersiz seçim! Lütfen 0 ile 8 arasında bir değer girin.");
                }
            } catch (IllegalArgumentException | IllegalStateException hata) {
                System.out.println("Hata: " + hata.getMessage());
            } catch (Exception hata) {
                System.out.println("Beklenmeyen bir hata oluştu: " + hata.getMessage());
            }
        }
    }

    private static void menuYazdir() {
        System.out.println("\n=== OKUMA GÜNLÜĞÜ MENÜSÜ ===");
        System.out.println("1) Kitap ekle");
        System.out.println("2) Kitapları listele");
        System.out.println("3) Kitapları filtrele");
        System.out.println("4) Okuma oturumu ekle");
        System.out.println("5) Puan ver");
        System.out.println("6) İstatistikler");
        System.out.println("7) Kitap sil");
        System.out.println("8) Kaydet");
        System.out.println("0) Kaydet ve çık");
        System.out.print("Seçiminiz: ");
    }

    private static void kitapEkleMenusu(Kitaplik kitaplik) {
        System.out.print("Kitap kodu (ör. KT-007): ");
        String kod = SCANNER.nextLine().trim();

        System.out.print("Başlık: ");
        String baslik = SCANNER.nextLine();

        System.out.print("Yazar: ");
        String yazar = SCANNER.nextLine();

        Tur tur = turSec();

        int sayfaSayisi = tamSayiOku("Sayfa sayısı (1-3000): ");

        Kitap yeniKitap = new Kitap(kod, baslik, yazar, tur, sayfaSayisi);
        kitaplik.kitapEkle(yeniKitap);
        System.out.println("Kitap başarıyla eklendi: " + yeniKitap);
    }

    private static void kitaplariListeleMenusu(Kitaplik kitaplik) {
        if (kitaplik.getKitaplar().isEmpty()) {
            System.out.println("Listelenecek kitap yok.");
            return;
        }

        System.out.println("\n--- Sıralama Seçeneği ---");
        System.out.println("1) Başlığa göre (A-Z)");
        System.out.println("2) Önce türe sonra başlığa göre");
        System.out.println("3) Sayfa sayısına göre (büyükten küçüğe)");
        System.out.print("Seçiminiz: ");
        String secim = SCANNER.nextLine().trim();

        List<Kitap> siraliKitaplar = switch (secim) {
            case "1" -> kitaplik.sirala(Comparator.comparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER));
            case "2" -> kitaplik.sirala(
                    Comparator.comparing(Kitap::getTur)
                            .thenComparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER)
            );
            case "3" -> kitaplik.sirala(Comparator.comparingInt(Kitap::getSayfaSayisi).reversed());
            default -> {
                System.out.println("Geçersiz sıralama seçimi.");
                yield null;
            }
        };

        if (siraliKitaplar != null) {
            System.out.println("\n--- Kitap Listesi ---");
            siraliKitaplar.forEach(kitap -> System.out.println(kitap));
        }
    }

    private static void kitaplariFiltreleMenusu(Kitaplik kitaplik) {
        System.out.println("\n--- Filtre Seçeneği ---");
        System.out.println("1) Biten kitaplar");
        System.out.println("2) 300 sayfadan uzun kitaplar");
        System.out.println("3) Seçilen türdeki kitaplar");
        System.out.println("4) Yazar adına göre ara");
        System.out.print("Seçiminiz: ");
        String secim = SCANNER.nextLine().trim();

        List<Kitap> sonuc = switch (secim) {
            case "1" -> kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
            case "2" -> kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
            case "3" -> {
                Tur secilenTur = turSec();
                yield kitaplik.filtrele(kitap -> kitap.getTur() == secilenTur);
            }
            case "4" -> {
                System.out.print("Yazar adında aranacak metin: ");
                String aranan = SCANNER.nextLine().trim().toLowerCase();
                if (aranan.isEmpty()) {
                    throw new IllegalArgumentException("Arama metni boş olamaz.");
                }
                yield kitaplik.filtrele(kitap -> kitap.getYazar().toLowerCase().contains(aranan));
            }
            default -> {
                System.out.println("Geçersiz filtre seçimi.");
                yield null;
            }
        };

        if (sonuc != null) {
            if (sonuc.isEmpty()) {
                System.out.println("Filtreye uyan kitap bulunamadı.");
            } else {
                System.out.println("\n--- Filtre Sonuçları ---");
                sonuc.forEach(System.out::println);
            }
        }
    }

    private static void okumaOturumuEkleMenusu(Kitaplik kitaplik) {
        System.out.print("Kitap kodu: ");
        String kod = SCANNER.nextLine().trim();

        System.out.print("Tarih (yyyy-aa-gg, boş bırakılırsa bugün): ");
        String tarihMetni = SCANNER.nextLine().trim();
        LocalDate tarih;
        if (tarihMetni.isEmpty()) {
            tarih = LocalDate.now();
        } else {
            try {
                tarih = LocalDate.parse(tarihMetni);
            } catch (DateTimeParseException hata) {
                throw new IllegalArgumentException("Geçersiz tarih biçimi. yyyy-aa-gg şeklinde girin (ör. 2026-12-17).");
            }
        }

        int okunanSayfa = tamSayiOku("Okunan sayfa sayısı: ");

        kitaplik.oturumEkle(kod, tarih, okunanSayfa);
        Kitap kitap = kitaplik.kitapBul(kod);
        System.out.println("Okuma oturumu eklendi. Güncel durum: " + kitap.getDurum().getGorunenAd());
    }

    private static void puanVerMenusu(Kitaplik kitaplik) {
        System.out.print("Puan verilecek kitap kodu: ");
        String kod = SCANNER.nextLine().trim();

        int puan = tamSayiOku("Puan (1-5): ");

        kitaplik.puanVer(kod, puan);
        System.out.println("Puan kaydedildi.");
    }

    private static void istatistikleriGoster(Kitaplik kitaplik) {
        List<Kitap> kitaplar = kitaplik.getKitaplar();
        System.out.println("\n=== İSTATİSTİKLER ===");
        System.out.println("Toplam kitap sayısı: " + kitaplar.size());

        Map<OkumaDurumu, Integer> durumSayilari = new EnumMap<>(OkumaDurumu.class);
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            durumSayilari.put(durum, 0);
        }
        for (Kitap kitap : kitaplar) {
            durumSayilari.merge(kitap.getDurum(), 1, Integer::sum);
        }
        System.out.println("\nDuruma göre kitap sayıları:");
        durumSayilari.forEach((durum, sayi) ->
                System.out.println("  - " + durum.getGorunenAd() + ": " + sayi));

        System.out.println("\nTür bazında okunan sayfa sayısı:");
        Map<Tur, Integer> turSayfalari = kitaplik.turBazindaOkunanSayfa();
        if (turSayfalari.isEmpty()) {
            System.out.println("  Henüz okuma oturumu kaydedilmemiş.");
        } else {
            turSayfalari.forEach((tur, toplamSayfa) ->
                    System.out.println("  - " + tur.getGorunenAd() + ": " + toplamSayfa + " sayfa"));
        }

        Map<String, List<OkumaOturumu>> oturumGruplari = kitaplik.kitapBazindaOturumlar();
        if (oturumGruplari.isEmpty()) {
            System.out.println("\nOturumlarda en çok sayfa okunan kitap: Henüz oturum yok.");
        } else {
            String enCokKod = null;
            int enCokSayfa = -1;
            for (Map.Entry<String, List<OkumaOturumu>> giris : oturumGruplari.entrySet()) {
                int toplam = 0;
                for (OkumaOturumu oturum : giris.getValue()) {
                    toplam += oturum.okunanSayfa();
                }
                if (toplam > enCokSayfa) {
                    enCokSayfa = toplam;
                    enCokKod = giris.getKey();
                }
            }
            Kitap enCokKitap = kitaplik.kitapBul(enCokKod);
            String kitapBilgisi = (enCokKitap != null)
                    ? enCokKitap.getBaslik() + " (" + enCokKod + ")"
                    : enCokKod;
            System.out.println("\nOturumlarda en çok sayfa okunan kitap: " + kitapBilgisi + " - " + enCokSayfa + " sayfa");
        }

        int puanliSayisi = 0;
        int puanToplami = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                puanliSayisi++;
                puanToplami += kitap.getPuan();
            }
        }
        if (puanliSayisi == 0) {
            System.out.println("Puan verilmiş bitmiş kitapların ortalama puanı: Henüz puan verilmiş bitmiş kitap yok.");
        } else {
            double ortalama = (double) puanToplami / puanliSayisi;
            System.out.printf("Puan verilmiş bitmiş kitapların ortalama puanı: %.2f (%d kitap)%n", ortalama, puanliSayisi);
        }
    }

    private static void kitapSilMenusu(Kitaplik kitaplik) {
        System.out.print("Silinecek kitap kodu: ");
        String kod = SCANNER.nextLine().trim();
        boolean silindi = kitaplik.kitapSil(kod);
        if (silindi) {
            System.out.println("Kitap ve ona ait tüm oturumlar silindi: " + kod);
        } else {
            System.out.println("Bu kodla kayıtlı kitap bulunamadı: " + kod);
        }
    }

    private static void kaydet(KitapDeposu depo, Kitaplik kitaplik) {
        try {
            depo.kitaplariKaydet(kitaplik.getKitaplar());
            depo.oturumlariKaydet(kitaplik.getOturumlar());
            System.out.println("Veriler başarıyla kaydedildi.");
        } catch (IOException hata) {
            System.out.println("Kaydetme sırasında hata oluştu: " + hata.getMessage());
        }
    }

    private static Tur turSec() {
        Tur[] turler = Tur.values();
        System.out.println("Tür seçin:");
        for (int i = 0; i < turler.length; i++) {
            System.out.println((i + 1) + ") " + turler[i].getGorunenAd());
        }
        int secim = tamSayiOku("Tür numarası: ");
        if (secim < 1 || secim > turler.length) {
            throw new IllegalArgumentException("Geçersiz tür numarası.");
        }
        return turler[secim - 1];
    }

    private static int tamSayiOku(String istem) {
        System.out.print(istem);
        String giris = SCANNER.nextLine().trim();
        try {
            return Integer.parseInt(giris);
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("Lütfen geçerli bir tam sayı girin.");
        }
    }
}