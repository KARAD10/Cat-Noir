package GameFiles;

/** Haritadaki bina, kişi, eşya ya da geçiş bölgesi. resim boşsa görünmez bölge olur. */
public class Bina {
    String ad, resim, tur;
    // GIR, DURAK, CIKIS, KAPI_KONUS (kapıya değince), KONUS, KURT, PANO, MASA, SIFRE, KASA, COCUKLAR (E ya da tıklama)
    int x, y, w, h;                       // resim bulunamazsa kullanılan ölçü
    int kapiX, kapiY, kapiW, kapiH;       // kapı bölgesi
    int hedefX, hedefY;                   // DURAK için varış noktası
    String hedef = "";                    // gidilecek sahne
    String kosul = "";                    // "" her zaman, TUTUKLU kurt tutuklandıktan sonra, KURT tutuklanmadan önce
    String kilitKod = "", kilitMesaj = ""; // GUN5 ya da ANAHTAR
    int[] delil = new int[0];
    String[] diyalog = new String[0];
    boolean solid = true;

    public Bina(String ad, String resim, String tur, int x, int y, int w, int h) {
        this.ad = ad;
        this.resim = resim;
        this.tur = tur;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public Bina kapi(int x, int y, int w, int h) { kapiX = x; kapiY = y; kapiW = w; kapiH = h; return this; }
    public Bina hedef(String s) { hedef = s; return this; }
    public Bina spawn(int x, int y) { hedefX = x; hedefY = y; return this; }
    public Bina delil(int... d) { delil = d; return this; }
    public Bina diyalog(String... d) { diyalog = d; return this; }
    public Bina kosul(String k) { kosul = k; return this; }
    public Bina kilit(String kod, String mesaj) { kilitKod = kod; kilitMesaj = mesaj; return this; }
    public Bina gecilebilir() { solid = false; return this; }
}
