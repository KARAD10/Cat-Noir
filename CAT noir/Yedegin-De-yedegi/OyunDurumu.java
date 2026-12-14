package GameFiles;

/** Ana menu, ayarlar ve oyun durumunu tutar. */
public class OyunDurumu {
    public enum Ekran { ANA_MENU, AYARLAR, ISIM_GIRISI, OYUN }

    private Ekran ekran = Ekran.ANA_MENU;
    private boolean muzikAcik = true;
    private boolean wasdKontrol = true;

    public Ekran getEkran() { return ekran; }
    public void setEkran(Ekran yeniEkran) { ekran = yeniEkran; }
    public boolean isMuzikAcik() { return muzikAcik; }
    public void setMuzikAcik(boolean acik) { muzikAcik = acik; }
    public boolean isWasdKontrol() { return wasdKontrol; }
    public void setWasdKontrol(boolean wasd) { wasdKontrol = wasd; }
}
