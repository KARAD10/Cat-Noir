package GameFiles;

import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/** PNG dosyalarini bir kez yukleyip oyunun diger siniflarina sunar. */
public class Gorseller {
    private final Map<String, Image> resimler = new HashMap<>();

    public Image yukle(String dosyaAdi) {
        if (resimler.containsKey(dosyaAdi)) {
            return resimler.get(dosyaAdi);
        }

        Image resim = null;
        try {
            // Arsivde Turkce karakterler #U0131 seklinde kodlanmis iki delil dosyasi var.
            String kaynakAdi = dosyaAdi;
            if ("babaninNotu2.png".equals(dosyaAdi)) kaynakAdi = "baban#U0131nNotu2.png";
            if ("tavsaninNotu2.png".equals(dosyaAdi)) kaynakAdi = "tavsan#U0131nNotu2.png";
            String yol = "/png/" + kaynakAdi;
            URL kaynak = getClass().getResource(yol);
            if (kaynak != null) {
                resim = ImageIO.read(kaynak);
            } else {
                File dosya = new File("png", kaynakAdi);
                if (dosya.exists()) {
                    resim = ImageIO.read(dosya);
                }
            }
        } catch (Exception hata) {
            System.err.println("Gorsel yuklenemedi: " + dosyaAdi + " - " + hata.getMessage());
        }

        if (resim != null) {
            resimler.put(dosyaAdi, resim);
        }
        return resim;
    }
}
