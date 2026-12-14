package GameFiles;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;

/** Harita uzerindeki bina, arac veya gecis noktasi. */
public class Bina {
    private final String ad;
    private final String gorselAdi;
    private final Rectangle alan;
    private final String hedefHarita;
    private boolean aktif;
    private final boolean gorseliGoster;
    private final Rectangle girisAlani;

    public Bina(String ad, String gorselAdi, int x, int y,
                int genislik, int yukseklik, String hedefHarita) {
        this(ad, gorselAdi, x, y, genislik, yukseklik, hedefHarita, true, true);
    }

    public Bina(String ad, String gorselAdi, int x, int y,
                int genislik, int yukseklik, String hedefHarita,
                boolean aktif, boolean gorseliGoster) {
        this.ad = ad;
        this.gorselAdi = gorselAdi;
        this.alan = new Rectangle(x, y, genislik, yukseklik);
        this.hedefHarita = hedefHarita;
        this.aktif = aktif;
        this.gorseliGoster = gorseliGoster;

        // Giris alani binanin alt cephesindeki kapi bosluguna yerlestirilir.
        int girisGenislik = Math.min(110, Math.max(70, genislik / 3));
        int girisX = "Kacakcilik Deposu".equals(ad)
                ? x + 505
                : x + (genislik - girisGenislik) / 2;
        int girisY = y + yukseklik - 52;
        this.girisAlani = new Rectangle(girisX, girisY, girisGenislik, 65);
    }

    public void ciz(Graphics2D g, Gorseller gorseller) {
        if (!gorseliGoster || gorselAdi == null || gorselAdi.isEmpty()) return;
        Image resim = gorseller.yukle(gorselAdi);
        if (resim != null) {
            g.drawImage(resim, alan.x, alan.y, null);
        }
    }

    public boolean yakinMi(Rectangle oyuncuAlani) {
        Rectangle etkilesimAlani = new Rectangle(
                alan.x - 45, alan.y - 45, alan.width + 90, alan.height + 90);
        return etkilesimAlani.intersects(oyuncuAlani);
    }

    /** Binanin gorunen kapisinin onunu acik birakacak carpisma alani. */
    public Rectangle getCarpismaAlani() {
        int yanBosluk = Math.min(18, alan.width / 8);
        int ustBosluk = Math.min(18, alan.height / 8);
        int kapiBoslugu = Math.min(85, alan.height / 4);
        return new Rectangle(
                alan.x + yanBosluk,
                alan.y + ustBosluk,
                Math.max(0, alan.width - yanBosluk * 2),
                Math.max(0, alan.height - ustBosluk - kapiBoslugu)
        );
    }

    public boolean girisAlaniIcerisinde(Rectangle oyuncuAlani) {
        return hedefHarita != null && !"Otobus".equals(ad)
                && girisAlani.intersects(oyuncuAlani);
    }

    public Rectangle getGirisAlani() {
        return new Rectangle(girisAlani);
    }

    public String getGorselAdi() { return gorselAdi; }
    public String getAd() { return ad; }
    public String getHedefHarita() { return hedefHarita; }
    public Rectangle getAlan() { return new Rectangle(alan); }
    public int getTabanY() {
        // Derinlik siralamasi PNG'nin seffaf bosluguna degil gorunen tabanina
        // gore yapilir. Ev3 PNG'sinin altinda 19 px seffaf alan vardir.
        if ("ev3Btn.png".equals(gorselAdi)) return alan.y + 445;
        if ("ev1Btn.png".equals(gorselAdi)) return alan.y + 421;
        return alan.y + alan.height;
    }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
}
