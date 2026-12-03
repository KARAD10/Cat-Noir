package GameFiles;

public class Delil {
    int id;
    String ad;
    String dosya;   // envanterde ve panoda görünen resim
    String not;     // envanter penceresinde yazan açıklama
    boolean kanit;  // true ise panoya asılması gerekir

    public Delil(int id, String ad, String dosya, String not, boolean kanit) {
        this.id = id;
        this.ad = ad;
        this.dosya = dosya;
        this.not = not;
        this.kanit = kanit;
    }
}
