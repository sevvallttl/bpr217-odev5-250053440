package model;

public enum Tur {
    ROMAN("Roman"),
    BILIM("Bilim"),
    TARIH("Tarih"),
    KISISEL_GELISIM("Kişisel Gelişim"),
    DIGER("Diğer");

    private final String gorunenAd;

    Tur(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}