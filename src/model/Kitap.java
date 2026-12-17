package model;

public class Kitap {
    private final String kitapKodu;
    private final String baslik;
    private final String yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi, OkumaDurumu durum, int puan) {
        if (kitapKodu == null || !kitapKodu.trim().matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu (ör. KT-007 olmalı): " + kitapKodu);
        }
        if (baslik == null || baslik.isBlank()) {
            throw new IllegalArgumentException("Başlık boş olamaz.");
        }
        if (yazar == null || yazar.isBlank()) {
            throw new IllegalArgumentException("Yazar boş olamaz.");
        }
        String temizBaslik = baslik.trim();
        String temizYazar = yazar.trim();
        if (temizBaslik.contains(";") || temizYazar.contains(";")) {
            throw new IllegalArgumentException("Başlık veya yazar ';' karakteri içeremez.");
        }
        if (tur == null) {
            throw new IllegalArgumentException("Tür boş olamaz.");
        }
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException("Sayfa sayısı 1 ile 3000 arasında olmalı: " + sayfaSayisi);
        }
        if (durum == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz.");
        }
        if (puan < 0 || puan > 5) {
            throw new IllegalArgumentException("Puan 0 ile 5 arasında olmalı: " + puan);
        }
        if (puan > 0 && durum != OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Yalnızca biten kitaplara puan verilebilir.");
        }

        this.kitapKodu = kitapKodu.trim();
        this.baslik = temizBaslik;
        this.yazar = temizYazar;
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = durum;
        this.puan = puan;
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public void setDurum(OkumaDurumu durum) {
        if (durum == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz.");
        }
        this.durum = durum;
    }

    public int getPuan() {
        return puan;
    }

    public void setPuan(int puan) {
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Puan 1 ile 5 arasında olmalı: " + puan);
        }
        if (this.durum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca biten kitaplara puan verilebilir.");
        }
        this.puan = puan;
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + baslik + ";" + yazar + ";" + tur.name() + ";"
                + sayfaSayisi + ";" + durum.name() + ";" + puan;
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("boş satır");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 7) {
            throw new IllegalArgumentException("eksik veya fazla alan (" + parcalar.length + "/7)");
        }

        String kod = parcalar[0].trim();
        String baslik = parcalar[1].trim();
        String yazar = parcalar[2].trim();

        Tur tur;
        try {
            tur = Tur.valueOf(parcalar[3].trim());
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException("bilinmeyen tür: " + parcalar[3].trim());
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[4].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("sayfa sayısı sayı değil: " + parcalar[4].trim());
        }

        OkumaDurumu durum;
        try {
            durum = OkumaDurumu.valueOf(parcalar[5].trim());
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException("bilinmeyen durum: " + parcalar[5].trim());
        }

        int puan;
        try {
            puan = Integer.parseInt(parcalar[6].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("puan sayı değil: " + parcalar[6].trim());
        }

        return new Kitap(kod, baslik, yazar, tur, sayfa, durum, puan);
    }

    @Override
    public String toString() {
        String puanMetni = (puan == 0) ? "Verilmedi" : puan + "/5";
        return String.format("[%s] %s - %s | %s | %d sayfa | %s | Puan: %s",
                kitapKodu, baslik, yazar, tur.getGorunenAd(), sayfaSayisi, durum.getGorunenAd(), puanMetni);
    }
}