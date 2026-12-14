package GameFiles;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/** Binalarin icinde kullanilan, kendi boyutu ve cikis noktasi olan oda haritasi. */
public class IcMekan {
    private final String ad;
    private final String arkaPlanAdi;
    private final int genislik;
    private final int yukseklik;
    private final double baslangicX;
    private final double baslangicY;
    private final Rectangle cikisAlani;
    private final List<Dekor> dekorlar = new ArrayList<>();
    private final List<Rectangle> engeller = new ArrayList<>();

    private static final class Dekor {
        private final String gorsel;
        private final int x, y, genislik, yukseklik;

        private Dekor(String gorsel, int x, int y, int genislik, int yukseklik) {
            this.gorsel = gorsel;
            this.x = x;
            this.y = y;
            this.genislik = genislik;
            this.yukseklik = yukseklik;
        }

        private void ciz(Graphics2D g, Gorseller gorseller) {
            Image resim = gorseller.yukle(gorsel);
            if (resim != null) g.drawImage(resim, x, y, genislik, yukseklik, null);
        }
    }

    public IcMekan(String ad, String arkaPlanAdi, int genislik, int yukseklik,
                   double baslangicX, double baslangicY, Rectangle cikisAlani) {
        this.ad = ad;
        this.arkaPlanAdi = arkaPlanAdi;
        this.genislik = genislik;
        this.yukseklik = yukseklik;
        this.baslangicX = baslangicX;
        this.baslangicY = baslangicY;
        this.cikisAlani = new Rectangle(cikisAlani);
    }

    public void dekorEkle(String gorsel, int x, int y, int genislik, int yukseklik) {
        dekorGizle(gorsel);
        dekorlar.add(new Dekor(gorsel, x, y, genislik, yukseklik));
    }

    public void dekorGizle(String gorsel) {
        dekorlar.removeIf(dekor -> dekor.gorsel.equals(gorsel));
    }

    public void engelEkle(Rectangle alan) {
        if (!engeller.contains(alan)) engeller.add(new Rectangle(alan));
    }

    public void engelKaldir(Rectangle alan) {
        engeller.removeIf(engel -> engel.equals(alan));
    }

    public void ciz(Graphics2D g, Gorseller gorseller) {
        Image arkaPlan = gorseller.yukle(arkaPlanAdi);
        if (arkaPlan != null) g.drawImage(arkaPlan, 0, 0, genislik, yukseklik, null);
        for (Dekor dekor : dekorlar) dekor.ciz(g, gorseller);
    }

    /** Oda sinirlari ve mobilya engelleri oyuncunun alt govdesine gore denetlenir. */
    public boolean carpisiyor(Rectangle oyuncuAlani) {
        if (oyuncuAlani.x < 0 || oyuncuAlani.y < 0
                || oyuncuAlani.x + oyuncuAlani.width > genislik
                || oyuncuAlani.y + oyuncuAlani.height > yukseklik) return true;
        for (Rectangle engel : engeller) {
            if (engel.intersects(oyuncuAlani)) return true;
        }
        return false;
    }

    public boolean cikisaYakinMi(Rectangle oyuncuAlani) {
        return cikisAlani.intersects(oyuncuAlani);
    }
    public void engelleriCiz(Graphics2D g) {
        g.setColor(new java.awt.Color(255, 0, 0, 140));
        for (Rectangle engel : engeller) {
            g.drawRect(engel.x, engel.y, engel.width, engel.height);
        }
        g.setColor(new java.awt.Color(0, 255, 0, 160));
        g.drawRect(cikisAlani.x, cikisAlani.y, cikisAlani.width, cikisAlani.height);
    }
    public String getAd() { return ad; }
    public int getGenislik() { return genislik; }
    public int getYukseklik() { return yukseklik; }
    public double getBaslangicX() { return baslangicX; }
    public double getBaslangicY() { return baslangicY; }
    public int getOfsetX(int ekranGenislik) { return (ekranGenislik - genislik) / 2; }
    public int getOfsetY(int ekranYukseklik) { return (ekranYukseklik - yukseklik) / 2; }
}
