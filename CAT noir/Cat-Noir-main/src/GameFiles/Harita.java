package GameFiles;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/** Harita arka planini, binalari ve oyuncunun carpisacagi engelleri tutar. */
public class Harita {
    public static final int GENISLIK = 2000;
    public static final int YUKSEKLIK = 2000;

    private final String ad;
    private final String arkaPlanAdi;
    private final List<Bina> binalar = new ArrayList<>();
    private final List<Rectangle> engeller = new ArrayList<>();

    public Harita(String ad, String arkaPlanAdi) {
        this.ad = ad;
        this.arkaPlanAdi = arkaPlanAdi;
    }

    public void binaEkle(Bina bina) {
        binalar.add(bina);
        // Her binanin carpisma alani harita tasariminda elle belirlenir.
        // Boylece kapi bosluklari ve gorunmeyen dekorlar yanlis engel olusturmaz.
    }

    public void engelEkle(Rectangle alan) {
        engeller.add(new Rectangle(alan));
    }

    public void arkaPlanCiz(Graphics2D g, Gorseller gorseller) {
        Image arkaPlan = gorseller.yukle(arkaPlanAdi);
        if (arkaPlan != null) {
            g.drawImage(arkaPlan, 0, 0, GENISLIK, YUKSEKLIK, null);
        } else {
            g.fillRect(0, 0, GENISLIK, YUKSEKLIK);
        }
    }

    public void binalariCiz(Graphics2D g, Gorseller gorseller, boolean oyuncununOnunde) {
        for (Bina bina : binalar) {
            // Oyuncunun ayak noktasi binanin taban cizgisinin ustundeyse
            // (yani oyuncu binanin arkasindaysa) bina oyuncunun ustune cizilir.
            // Oyuncu taban cizgisinin altina, binanin onune gectiyse bina once cizilir.
            boolean binaOyuncununOnunde = oyuncuY < bina.getTabanY();
            if (binaOyuncununOnunde == oyuncununOnunde) {
                bina.ciz(g, gorseller);
            }
        }
    }

    private int oyuncuY;

    public void oyuncuDerinliginiAyarla(int ayakY) {
        oyuncuY = ayakY;
    }

    public boolean carpisiyor(Rectangle oyuncuAlani) {
        for (Rectangle engel : engeller) {
            if (engel.intersects(oyuncuAlani)) {
                return true;
            }
        }
        return false;
    }

    /** G tusuyla kullanilan arac ve benzeri nesneleri bulur; binalar kapiya yuruyerek acilir. */
    public Bina yakinBinaBul(Oyuncu oyuncu) {
        for (Bina bina : binalar) {
            if (bina.isAktif() && "Otobus".equals(bina.getAd())
                    && bina.yakinMi(oyuncu.sinirKutusu())) {
                return bina;
            }
        }
        return null;
    }

    public Bina girisAlaniBul(Oyuncu oyuncu) {
        for (Bina bina : binalar) {
            if (bina.isAktif() && bina.girisAlaniIcerisinde(oyuncu.sinirKutusu())) {
                return bina;
            }
        }
        return null;
    }

    public boolean herhangiBirGirisAlanindaMi(Oyuncu oyuncu) {
        return girisAlaniBul(oyuncu) != null;
    }

    public void binaAktifYap(String ad, boolean aktif) {
        for (Bina bina : binalar) {
            if (bina.getAd().equals(ad)) bina.setAktif(aktif);
        }
    }
    public void engelleriCiz(Graphics2D g) {
        g.setColor(new java.awt.Color(255, 0, 0, 140));
        for (Rectangle engel : engeller) {
            g.drawRect(engel.x, engel.y, engel.width, engel.height);
        }
        g.setColor(new java.awt.Color(0, 255, 0, 160));
        for (Bina bina : binalar) {
            if (bina.isAktif()) {
                Rectangle giris = bina.getGirisAlani();
                g.drawRect(giris.x, giris.y, giris.width, giris.height);
            }
        }
    }

    public String getAd() { return ad; }
}
