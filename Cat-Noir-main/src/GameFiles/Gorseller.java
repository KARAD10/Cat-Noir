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
            String yol = "/png/" + dosyaAdi;
            URL kaynak = getClass().getResource(yol);
            if (kaynak != null) {
                resim = ImageIO.read(kaynak);
            } else {
                File dosya = new File("png", dosyaAdi);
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
