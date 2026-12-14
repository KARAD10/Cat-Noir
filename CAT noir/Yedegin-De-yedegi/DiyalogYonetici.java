package GameFiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Diyalog satirlarini sirayla gosteren hafif diyalog yoneticisi. */
public class DiyalogYonetici {
    public static final class Satir {
        private final String konusmaci;
        private final String metin;

        public Satir(String konusmaci, String metin) {
            this.konusmaci = konusmaci;
            this.metin = metin;
        }

        public String getKonusmaci() { return konusmaci; }
        public String getMetin() { return metin; }
    }

    private List<Satir> aktifSatirlar = Collections.emptyList();
    private int satirIndeksi;
    private String aktifSahne;

    public void baslat(String sahne, Satir... satirlar) {
        aktifSahne = sahne;
        aktifSatirlar = new ArrayList<>(Arrays.asList(satirlar));
        satirIndeksi = 0;
    }

    public boolean aktifMi() {
        return aktifSahne != null && satirIndeksi < aktifSatirlar.size();
    }

    /** Bir sonraki satira ilerler; son satirdan sonra sahneyi kapatir. */
    public boolean ilerlet() {
        if (!aktifMi()) return true;
        satirIndeksi++;
        if (satirIndeksi >= aktifSatirlar.size()) {
            temizle();
            return true;
        }
        return false;
    }

    public Satir getAktifSatir() {
        return aktifMi() ? aktifSatirlar.get(satirIndeksi) : null;
    }

    public String getAktifSahne() { return aktifSahne; }

    public void temizle() {
        aktifSatirlar = Collections.emptyList();
        satirIndeksi = 0;
        aktifSahne = null;
    }
}
