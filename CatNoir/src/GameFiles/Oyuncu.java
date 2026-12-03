package GameFiles;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;

/** Dedektif kedinin konum, hareket ve basit yurume animasyonu. */
public class Oyuncu {
    private double x;
    private double y;
    private final int hiz = 4;
    private int animasyonSayaci;
    private boolean hareketEdiyor;
    private int yon = 0; // 0: asagi, 1: yukari, 2: sol, 3: sag

    public Oyuncu(double baslangicX, double baslangicY) {
        x = baslangicX;
        y = baslangicY;
    }

    public void hareketEt(int dx, int dy, int haritaGenislik, int haritaYukseklik) {
        hareketEdiyor = dx != 0 || dy != 0;
        if (!hareketEdiyor) return;

        if (dx < 0) yon = 2;
        else if (dx > 0) yon = 3;
        else if (dy < 0) yon = 1;
        else yon = 0;

        double uzunluk = Math.sqrt(dx * dx + dy * dy);
        x += (dx / uzunluk) * hiz;
        y += (dy / uzunluk) * hiz;

        x = Math.max(0, Math.min(haritaGenislik - 40, x));
        y = Math.max(0, Math.min(haritaYukseklik - 48, y));
        animasyonSayaci++;
    }

    public void dur() {
        hareketEdiyor = false;
    }

    public void ciz(Graphics2D g, Gorseller gorseller, int ekranX, int ekranY) {
        String dosya = "kediIdle.png";
        if (hareketEdiyor) {
            dosya = (animasyonSayaci / 8) % 2 == 0 ? "kediadim1.png" : "kediadim2.png";
        }
        Image resim = gorseller.yukle(dosya);
        if (resim != null) {
            g.drawImage(resim, ekranX, ekranY, null);
        } else {
            g.fillRect(ekranX, ekranY, 32, 40);
        }
    }

    public Rectangle sinirKutusu() {
        return new Rectangle((int) x + 12, (int) y + 25, 28, 22);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public void setKonum(double yeniX, double yeniY) { x = yeniX; y = yeniY; }
}
