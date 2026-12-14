package GameFiles;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;

/** Dedektif kedinin konumunu, yonunu ve yurume animasyonunu yonetir. */
public class Oyuncu {
    private double x;
    private double y;
    private final int hiz = 4;
    private int animasyonSayaci;
    private boolean hareketEdiyor;
    // 0: asagi, 1: yukari, 2: sol, 3: sag
    private int yon = 0;

    public Oyuncu(double baslangicX, double baslangicY) {
        x = baslangicX;
        y = baslangicY;
    }

    /**
     * Hareketi yatay ve dikey olarak ayri kontrol eder.
     * Boylece oyuncu bir duvara capraz carptiginda duvar boyunca kayabilir.
     */
    public void hareketEt(int dx, int dy, Harita harita) {
        hareketEdiyor = dx != 0 || dy != 0;
        if (!hareketEdiyor) return;

        if (dx < 0) yon = 2;
        else if (dx > 0) yon = 3;
        else if (dy < 0) yon = 1;
        else yon = 0;

        double uzunluk = Math.sqrt(dx * dx + dy * dy);
        double hareketX = (dx / uzunluk) * hiz;
        double hareketY = (dy / uzunluk) * hiz;

        // Once yatay hareket denenir.
        double yeniX = sinirlaX(x + hareketX);
        if (!harita.carpisiyor(sinirKutusu(yeniX, y))) {
            x = yeniX;
        }

        // Sonra dikey hareket denenir. Yatay hareket engellense bile
        // dikey hareket mumkun kalir; bu, duvar boyunca yurume hissi verir.
        double yeniY = sinirlaY(y + hareketY);
        if (!harita.carpisiyor(sinirKutusu(x, yeniY))) {
            y = yeniY;
        }

        animasyonSayaci++;
    }

    /** Ic mekanlarda oda boyutuna gore hareket ve carpisma kontrolu yapar. */
    public void hareketEt(int dx, int dy, IcMekan mekan) {
        hareketEdiyor = dx != 0 || dy != 0;
        if (!hareketEdiyor) return;

        if (dx < 0) yon = 2;
        else if (dx > 0) yon = 3;
        else if (dy < 0) yon = 1;
        else yon = 0;

        double uzunluk = Math.sqrt(dx * dx + dy * dy);
        double hareketX = (dx / uzunluk) * hiz;
        double hareketY = (dy / uzunluk) * hiz;

        double yeniX = Math.max(0, Math.min(mekan.getGenislik() - 81, x + hareketX));
        if (!mekan.carpisiyor(sinirKutusu(yeniX, y))) x = yeniX;

        double yeniY = Math.max(0, Math.min(mekan.getYukseklik() - 108, y + hareketY));
        if (!mekan.carpisiyor(sinirKutusu(x, yeniY))) y = yeniY;

        animasyonSayaci++;
    }

    private double sinirlaX(double deger) {
        return Math.max(0, Math.min(Harita.GENISLIK - 81, deger));
    }

    private double sinirlaY(double deger) {
        return Math.max(0, Math.min(Harita.YUKSEKLIK - 108, deger));
    }

    private Rectangle sinirKutusu(double konumX, double konumY) {
        return new Rectangle((int) konumX + 22, (int) konumY + 74, 37, 26);
    }

    public void dur() {
        hareketEdiyor = false;
    }

    public void ciz(Graphics2D g, Gorseller gorseller) {
        String dosya = "kediIdle.png";
        if (hareketEdiyor) {
            dosya = (animasyonSayaci / 8) % 2 == 0
                    ? "kediadim1.png" : "kediadim2.png";
        }

        Image resim = gorseller.yukle(dosya);
        if (resim == null) {
            g.fillRect((int) x, (int) y, 40, 55);
            return;
        }

        Graphics2D karakterGrafik = (Graphics2D) g.create();
        if (yon == 2) {
            // Sol yone bakarken karakterin PNG'sini yatay olarak aynalar.
            AffineTransform donusum = new AffineTransform();
            donusum.translate(x + 81, y);
            donusum.scale(-1, 1);
            donusum.scale(81.0 / resim.getWidth(null), 108.0 / resim.getHeight(null));
            karakterGrafik.drawImage(resim, donusum, null);
        } else {
            karakterGrafik.drawImage(resim, (int) x, (int) y, 81, 108, null);
        }
        karakterGrafik.dispose();
    }

    public Rectangle sinirKutusu() {
        return sinirKutusu(x, y);
    }

    public double getX() { return x; }
    public double getY() { return y; }

    public void setKonum(double yeniX, double yeniY) {
        x = yeniX;
        y = yeniY;
    }
}
