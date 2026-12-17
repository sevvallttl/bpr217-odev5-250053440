package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {

    public OkumaOturumu {
        if (kitapKodu == null || !kitapKodu.trim().matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu: " + kitapKodu);
        }
        if (tarih == null) {
            throw new IllegalArgumentException("Tarih boş olamaz.");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa 0'dan büyük olmalı: " + okunanSayfa);
        }
        kitapKodu = kitapKodu.trim();
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + tarih + ";" + okunanSayfa;
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("boş satır");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 3) {
            throw new IllegalArgumentException("eksik veya fazla alan (" + parcalar.length + "/3)");
        }

        String kod = parcalar[0].trim();

        LocalDate tarih;
        try {
            tarih = LocalDate.parse(parcalar[1].trim());
        } catch (DateTimeParseException hata) {
            throw new IllegalArgumentException("geçersiz tarih: " + parcalar[1].trim());
        }

        int okunanSayfa;
        try {
            okunanSayfa = Integer.parseInt(parcalar[2].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("okunan sayfa sayı değil: " + parcalar[2].trim());
        }

        return new OkumaOturumu(kod, tarih, okunanSayfa);
    }
}