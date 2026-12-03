package GameFiles;

import java.awt.Graphics2D;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;

/** Harita arka plani ve uzerindeki bina nesneleri. */
public class Harita {
    public static final int GENISLIK = 2000;
    public static final int YUKSEKLIK = 2000;

    private final String ad;
    private final String arkaPlanAdi;
    private final List<Bina> binalar = new ArrayList<>();

    public Harita(String ad, String arkaPlanAdi) {
        this.ad = ad;
        this.arkaPlanAdi = arkaPlanAdi;
    }

    public void binaEkle(Bina bina) { binalar.add(bina); }

    public void ciz(Graphics2D g, Gorseller gorseller) {
        Image arkaPlan = gorseller.yukle(arkaPlanAdi);
        if (arkaPlan != null) {
            g.drawImage(arkaPlan, 0, 0, GENISLIK, YUKSEKLIK, null);
        } else {
            g.fillRect(0, 0, GENISLIK, YUKSEKLIK);
        }
        for (Bina bina : binalar) bina.ciz(g, gorseller);
    }

    public Bina yakinBinaBul(Oyuncu oyuncu) {
        for (Bina bina : binalar) {
            if (bina.yakinMi(oyuncu.sinirKutusu())) return bina;
        }
        return null;
    }

    public String getAd() { return ad; }
}
