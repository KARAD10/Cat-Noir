package GameFiles;

/**
 * Cat Noir ana hikayesinin kilitli olay sirasi.
 * Bir olay tamamlanmadan sonraki olay aktif hale gelmez.
 */
public class HikayeAkisi {
    public enum Asama {
        KOMSU_1,
        KOMSU_2,
        TAVSAN_SIPARIS,
        TEMIZLIKCI_ILK,
        TAVSAN_SORGU,
        KASIYER,
        TEMIZLIKCI_SON,
        POLIS,
        VROOM,
        TELSIZ,
        DESTEK,
        KASA_SIFRE,
        KASA_ANAHTAR,
        DEPO,
        COCUKLARI_KURTAR,
        TAMAMLANDI
    }

    private Asama asama = Asama.KOMSU_1;

    public Asama getAsama() { return asama; }

    public void ilerle(Asama beklenen, Asama sonraki) {
        if (asama == beklenen) asama = sonraki;
    }

    public boolean enAz(Asama hedef) {
        return asama.ordinal() >= hedef.ordinal();
    }

    public boolean tamamlandiMi() { return asama == Asama.TAMAMLANDI; }

    public void sifirla() { asama = Asama.KOMSU_1; }
}
