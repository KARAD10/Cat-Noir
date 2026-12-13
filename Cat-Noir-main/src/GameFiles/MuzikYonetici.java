package GameFiles;

import java.io.File;
import java.io.IOException;

/** MP3 arka plan muziklerini ffplay araciligiyla tekrarli calistirir. */
public final class MuzikYonetici {
    private static Process oynatici;
    private static String aktifDosya;
    private static String sonDenemeDosya;

    private MuzikYonetici() { }

    public static synchronized void guncelle(String dosyaAdi, boolean acik) {
        if (!acik) {
            durdur();
            sonDenemeDosya = null;
            return;
        }
        if (dosyaAdi == null || dosyaAdi.equals(aktifDosya)
                && oynatici != null && oynatici.isAlive()) return;
        if (dosyaAdi.equals(sonDenemeDosya)
                && (oynatici == null || !oynatici.isAlive())) return;

        durdur();
        File dosya = new File("muzik", dosyaAdi);
        if (!dosya.isFile()) {
            sonDenemeDosya = dosyaAdi;
            return;
        }
        try {
            oynatici = new ProcessBuilder("ffplay", "-nodisp", "-loglevel", "quiet",
                    "-loop", "0", "-volume", "40", dosya.getPath())
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .start();
            aktifDosya = dosyaAdi;
            sonDenemeDosya = dosyaAdi;
        } catch (IOException hata) {
            // ffplay kurulu degilse oyun sessiz calismaya devam eder.
            oynatici = null;
            aktifDosya = null;
            sonDenemeDosya = dosyaAdi;
        }
    }

    public static synchronized void kapat() {
        durdur();
    }

    private static synchronized void durdur() {
        if (oynatici != null && oynatici.isAlive()) {
            oynatici.destroy();
            try {
                if (!oynatici.waitFor(250, java.util.concurrent.TimeUnit.MILLISECONDS))
                    oynatici.destroyForcibly();
            } catch (InterruptedException hata) {
                Thread.currentThread().interrupt();
                oynatici.destroyForcibly();
            }
        }
        oynatici = null;
        aktifDosya = null;
    }
}
