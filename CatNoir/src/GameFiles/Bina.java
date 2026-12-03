package GameFiles;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;

/** Harita uzerindeki tiklanabilir/girilebilir bina. */
public class Bina {
    private final String ad;
    private final String gorselAdi;
    private final Rectangle alan;
    private final String hedefHarita;

    public Bina(String ad, String gorselAdi, int x, int y, int genislik, int yukseklik, String hedefHarita) {
        this.ad = ad;
        this.gorselAdi = gorselAdi;
        this.alan = new Rectangle(x, y, genislik, yukseklik);
        this.hedefHarita = hedefHarita;
    }

    public void ciz(Graphics2D g, Gorseller gorseller) {
        Image resim = gorseller.yukle(gorselAdi);
        if (resim != null) {
            g.drawImage(resim, alan.x, alan.y, alan.width, alan.height, null);
        }
    }

    public boolean yakinMi(Rectangle oyuncuAlani) {
        Rectangle etkilesimAlani = new Rectangle(alan.x - 35, alan.y - 35, alan.width + 70, alan.height + 70);
        return etkilesimAlani.intersects(oyuncuAlani);
    }

    public String getAd() { return ad; }
    public String getHedefHarita() { return hedefHarita; }
    public Rectangle getAlan() { return new Rectangle(alan); }
}
