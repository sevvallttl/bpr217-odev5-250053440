package model;

public enum OkumaDurumu {
    OKUNACAK("Okunacak"),
    OKUNUYOR("Okunuyor"),
    BITTI("Bitti");

    private final String gorunenAd;

    OkumaDurumu(String gorunenAd) {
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