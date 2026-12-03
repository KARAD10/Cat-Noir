package GameFiles;

import java.awt.Image;
import java.io.File;
import java.util.HashMap;
import javax.imageio.ImageIO;

/** Resimleri ve sesi, proje klasörünün altında nerede olurlarsa olsunlar, büyük küçük harfe bakmadan bulur. */
public class Gorseller {
    static HashMap<String, String> yollar = new HashMap<>();
    static HashMap<String, Image> onbellek = new HashMap<>();

    static {
        tara(new File("."), 0);
    }

    static void tara(File klasor, int derinlik) {
        File[] liste = klasor.listFiles();
        if (liste == null || derinlik > 5) return;
        for (File f : liste) {
            String ad = f.getName().toLowerCase();
            if (f.isDirectory()) {
                if (!ad.startsWith(".") && !ad.equals("node_modules")) tara(f, derinlik + 1);
            } else if (ad.endsWith(".png") || ad.endsWith(".jpg") || ad.endsWith(".jpeg") || ad.endsWith(".wav")) {
                yollar.putIfAbsent(ad, f.getPath());
            }
        }
    }

    static String yol(String ad) {
        return yollar.get(ad.toLowerCase());
    }

    static Image al(String ad) {
        if (ad == null || ad.isEmpty()) return null;
        String anahtar = ad.toLowerCase();
        if (!anahtar.contains(".")) anahtar += ".png";
        if (onbellek.containsKey(anahtar)) return onbellek.get(anahtar);
        Image resim = null;
        String yol = yollar.get(anahtar);
        if (yol == null) {
            System.out.println("Resim bulunamadı: " + ad);
        } else {
            try {
                resim = ImageIO.read(new File(yol));
            } catch (Exception e) {
                System.out.println("Resim açılamadı: " + yol);
            }
        }
        onbellek.put(anahtar, resim);
        return resim;
    }
}
