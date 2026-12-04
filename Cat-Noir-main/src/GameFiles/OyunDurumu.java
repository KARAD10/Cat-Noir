package GameFiles;

/** Oyun akisini tutan temel durum sinifidir. */
public class OyunDurumu {
    public enum Ekran { ANA_MENU, AYARLAR, OYUN }

    private Ekran ekran = Ekran.ANA_MENU;
    private int gun = 1;
    private int dakika = 6 * 60;
    private boolean muzikAcik = true;
    private boolean wasdKontrol = true;

    public Ekran getEkran() { return ekran; }
    public void setEkran(Ekran yeniEkran) { ekran = yeniEkran; }
    public int getGun() { return gun; }
    public int getDakika() { return dakika; }
    public void dakikaIlerle() {
        dakika++;
        if (dakika >= 24 * 60) dakika = 0;
    }
    public void yeniGun() {
        gun++;
        dakika = 6 * 60;
    }
    public boolean isMuzikAcik() { return muzikAcik; }
    public void setMuzikAcik(boolean acik) { muzikAcik = acik; }
    public boolean isWasdKontrol() { return wasdKontrol; }
    public void setWasdKontrol(boolean wasd) { wasdKontrol = wasd; }
}
