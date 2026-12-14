package GameFiles;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Ana menu, haritalar ve temel oyun dongusunu yonetir.
 */
public class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener {
    private static final int EKRAN_GENISLIK = 1000;
    private static final int EKRAN_YUKSEKLIK = 750;
    private static final int FPS_ARALIGI = 16;

    private final Gorseller gorseller = new Gorseller();
    private final OyunDurumu oyunDurumu = new OyunDurumu();
    private final DiyalogYonetici diyalogYonetici = new DiyalogYonetici();
    private final HikayeAkisi hikayeAkisi = new HikayeAkisi();
    private final Oyuncu oyuncu = new Oyuncu(950, 1450);

    private final Harita kasaba = new Harita("Kasaba", "kasaba.png");
    private final Harita kasabaDisi = new Harita("Kasaba Disi", "Kasabanindisi.png");
    private Harita aktifHarita = kasabaDisi;
    private IcMekan aktifIcMekan;
    private double disariDonusX;
    private double disariDonusY;
    private boolean hitboxGoster = false;
    // Ana menudeki butonlar sagdaki parşomen paneline gore yeniden konumlandirildi.
    private final Rectangle baslaAlan = new Rectangle(620, 135, 300, 100);
    private final Rectangle ayarlarAlan = new Rectangle(620, 315, 300, 100);
    private final Rectangle cikisAlan = new Rectangle(620, 495, 300, 100);
    // Ayarlar ekraninda sol taraftaki menu.png panelinin icindeki secenek alanlari.
    private final Rectangle muzikAcikAlan = new Rectangle(245, 250, 105, 55);
    private final Rectangle muzikKapaliAlan = new Rectangle(365, 250, 115, 55);
    private final Rectangle wasdAlan = new Rectangle(245, 375, 105, 55);
    private final Rectangle oklarAlan = new Rectangle(365, 375, 115, 55);
    private final Rectangle menuDonAlan = new Rectangle(335, 375, 150, 50);
    private final Rectangle devamAlan = new Rectangle(515, 375, 150, 50);

    private boolean baslaUzerinde;
    private boolean ayarlarUzerinde;
    private boolean cikisUzerinde;
    private boolean duraklatildi;
    // Oyun ayni uygulama oturumu icinde ana menuye donulunce bellekte korunur.
    private boolean oyunKaydiVar;
    private String oyuncuAdi = "";
    private final StringBuilder isimGirisi = new StringBuilder(5);
    private boolean envanterAcik;
    private final Rectangle cantaAlan = new Rectangle(900, 14, 42, 42);
    private final Rectangle oyunAyarAlan = new Rectangle(950, 14, 42, 42);
    private boolean panoAcik;
    private boolean anahtarAlindi;
    private boolean sifreNotuAlindi;
    private boolean sifreIncelemede;
    private String incelenenEsya;
    private boolean kurtTutuklandi;
    private String hedefBildirimMetni = "";
    private int hedefBildirimSure = 0;
    private boolean cocukEviGirisSozlendi;
    private boolean polisHatirlatmaYapildi;
    private boolean kasaPanelAcik;
    private final StringBuilder kasaGirilenKod = new StringBuilder(3);
    private String kasaMesaj = "";
    private final List<String> envanterEsya = new ArrayList<>();
    private final String[] panoEsya = new String[10];
    private static final String ESYA_ANAHTAR = "AnahtarBtn.png";
    private static final String ESYA_SIFRE = "kasasifre.png";
    private Bina yakinBina;
    private Bina yakinGiris;
    private boolean kapiGecisKilitli;
    private int kameraX;
    private int kameraY;
    private boolean sol, sag, yukari, asagi;

    public GamePanel() {
        setPreferredSize(new Dimension(EKRAN_GENISLIK, EKRAN_YUKSEKLIK));
        setBackground(Color.BLACK);
        setOpaque(true);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        haritalariHazirla();
        icMekanlariHazirla();
        kamerayiGuncelle();
        new Timer(FPS_ARALIGI, e -> oyunDongusu()).start();
    }

    private void haritalariHazirla() {
        // KASABA: Evler, cocugun evi, karakol, market ve kafe.
        kasaba.binaEkle(new Bina("Ev 3", "ev3Btn.png", 205, 23, 361, 464, null));
        kasaba.binaEkle(new Bina("Ev 1", "ev1Btn.png", 410, 602, 328, 421, null));
        kasaba.binaEkle(new Bina("Kayip cocugun evi", "cocuguneviBtn.png", 160, 900, 318, 410, "cocugunevHarita.png"));
        kasaba.binaEkle(new Bina("Karakol", "polisbinasiBtn.png", 125, 1414, 675, 479, "polisHarita.png"));
        kasaba.binaEkle(new Bina("Market", "marketbinasiBtn.png", 1573, 205, 282, 351, "marketHarita.png"));
        kasaba.binaEkle(new Bina("Kafe", "kafebinasi.png", 1311, 844, 503, 358, "kafeHarita.png"));

        kasaba.binaEkle(new Bina("Otobus", null, 1260, 1690, 230, 170,
                "Kasaba Disi", true, false));

        // KASABA DISI: Ofis ve depo kasabada degil, bu haritada bulunur.
        kasabaDisi.binaEkle(new Bina("Vroom Ofisi", "ofisBtn.png", 178, 114, 418, 657, "ofisHarita.png"));
        kasabaDisi.binaEkle(new Bina("Kacakcilik Deposu", "depobinasiBtn.png", 1275, 0, 675, 739, "depoHarita.png"));
        kasabaDisi.binaEkle(new Bina("Otobus", "otobusBtn.png", 1080, 850, 162, 122,
                "Kasaba", true, true));
        kasabaDisi.binaEkle(new Bina("Gemi", "gemiBtn.png", 1260, 1430, 600, 500,
                null, false, true));

        // Ev 3 (Mavi ev) ve Ev 1 (Mor ev)
        kasaba.engelEkle(new Rectangle(215, 40, 340, 405));
        kasaba.engelEkle(new Rectangle(420, 620, 308, 380));

        // Kayip cocugun evi
        kasaba.engelEkle(new Rectangle(168, 915, 302, 320));
        kasaba.engelEkle(new Rectangle(168, 1235, 84, 65));
        kasaba.engelEkle(new Rectangle(385, 1235, 85, 65));

        // Karakol (Polis Merkezi - seffaf bosluklar kirpildi)
        kasaba.engelEkle(new Rectangle(305, 1445, 315, 355));
        kasaba.engelEkle(new Rectangle(175, 1525, 130, 275));
        kasaba.engelEkle(new Rectangle(620, 1525, 130, 275));
        kasaba.engelEkle(new Rectangle(355, 1800, 45, 35));
        kasaba.engelEkle(new Rectangle(525, 1800, 45, 35));

        // Market
        kasaba.engelEkle(new Rectangle(1580, 215, 268, 275));

        // Kafe (ustteki ve yanlardaki seffaf bosluklar kirpildi)
        kasaba.engelEkle(new Rectangle(1322, 875, 480, 255));
        kasaba.engelEkle(new Rectangle(1322, 1130, 195, 62));
        kasaba.engelEkle(new Rectangle(1685, 1130, 117, 62));

        // Kasaba otobus ve durak (tam gorsellerin uzerinde)
        kasaba.engelEkle(new Rectangle(1320, 1775, 135, 80));
        kasaba.engelEkle(new Rectangle(1445, 1535, 115, 85));

        // Kasaba agaclari (yapraklara degil tam kahverengi govde tabanina hizalandi)
        kasaba.engelEkle(new Rectangle(732, 345, 36, 48));
        kasaba.engelEkle(new Rectangle(992, 365, 36, 48));
        kasaba.engelEkle(new Rectangle(1112, 570, 36, 48));
        kasaba.engelEkle(new Rectangle(97, 725, 36, 48));
        kasaba.engelEkle(new Rectangle(1872, 1225, 38, 52));
        kasaba.engelEkle(new Rectangle(132, 1355, 36, 48));
        kasaba.engelEkle(new Rectangle(692, 1405, 36, 48));
        kasaba.engelEkle(new Rectangle(1372, 1435, 36, 48));
        kasaba.engelEkle(new Rectangle(1882, 1505, 36, 48));
        kasaba.engelEkle(new Rectangle(1832, 105, 36, 45));

        // KASABA DISI: Vroom Ofisi
        kasabaDisi.engelEkle(new Rectangle(190, 130, 395, 560));
        kasabaDisi.engelEkle(new Rectangle(190, 690, 105, 70));
        kasabaDisi.engelEkle(new Rectangle(495, 690, 90, 70));

        // Kacakcilik Deposu (sagdaki kapi onune gore hizalandi)
        kasabaDisi.engelEkle(new Rectangle(1285, 15, 650, 645));
        kasabaDisi.engelEkle(new Rectangle(1285, 660, 495, 70));
        kasabaDisi.engelEkle(new Rectangle(1885, 660, 50, 70));

        // Kasaba disi otobus ve durak
        kasabaDisi.engelEkle(new Rectangle(1082, 855, 158, 98));
        kasabaDisi.engelEkle(new Rectangle(825, 700, 135, 85));

        // Iskele ve su sinirlari
        kasabaDisi.engelEkle(new Rectangle(0, 1350, 735, 650));
        kasabaDisi.engelEkle(new Rectangle(1120, 1350, 880, 650));
        kasabaDisi.engelEkle(new Rectangle(735, 1770, 385, 230));

        // Kasaba disi agaclari (govde tabanina hizalandi)
        kasabaDisi.engelEkle(new Rectangle(92, 130, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(502, 130, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(737, 245, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(1017, 115, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(1362, 215, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(1922, 125, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(92, 515, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(847, 425, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(1392, 1205, 36, 48));
        kasabaDisi.engelEkle(new Rectangle(1882, 1225, 36, 48));
    }

    /**
     * PNG arsivinde hazir bulunan alti ic mekani oyuna baglar.
     */
    private void icMekanlariHazirla() {
        icMekanlar[0] = new IcMekan("Kafe", "kafeHarita.png", 912, 785,
                325, 585, new Rectangle(265, 740, 130, 45));
        icMekanlar[1] = new IcMekan("Kayip Cocugun Evi", "cocugunevHarita.png", 1040, 789,
                285, 590, new Rectangle(245, 740, 125, 49));
        icMekanlar[2] = new IcMekan("Polis Merkezi", "polisHarita.png", 500, 500,
                160, 305, new Rectangle(135, 455, 65, 45));
        icMekanlar[3] = new IcMekan("Supermarket", "marketHarita.png", 765, 766,
                340, 580, new Rectangle(320, 710, 130, 55));
        icMekanlar[4] = new IcMekan("Vroom Ofisi", "ofisHarita.png", 450, 500,
                185, 340, new Rectangle(165, 452, 120, 48));
        icMekanlar[5] = new IcMekan("DEPO", "depoHarita.png", 590, 586,
                255, 400, new Rectangle(0, 520, 92, 66));

        // POLIS MERKEZI
        // POLIS MERKEZI: orta bolme duvari ve alt mobilyalar eklendi
        icMekanlar[2].dekorEkle("polis2Btn.png", 285, 115, 90, 167);
        icMekanlar[2].dekorEkle("polis1Btn.png", 390, 105, 97, 156);
        icMekanlar[2].engelEkle(new Rectangle(242, 20, 22, 320));       // Orta dikey bolme duvari
        icMekanlar[2].engelEkle(new Rectangle(25, 165, 55, 85));        // Sol ust masa
        icMekanlar[2].engelEkle(new Rectangle(275, 115, 115, 80));      // Sag ust kitaplik
        icMekanlar[2].engelEkle(new Rectangle(260, 210, 175, 50));      // Polislerin onundeki sehpa
        icMekanlar[2].engelEkle(new Rectangle(35, 365, 68, 88));        // Sol alt mavi koltuk ve minik masa
        icMekanlar[2].engelEkle(new Rectangle(215, 425, 175, 15));      // Alt orta saksi ve kanepe
        icMekanlar[2].engelEkle(new Rectangle(370, 50, 50, 400));        // Sag dikey bolme duvari
        icMekanlar[2].engelEkle(new Rectangle(1, 1, 450, 120));  //üst yatay duvar

        // KAFE: masalar tam gorsellerin uzerine oturtuldu, beyaz karolu koridor acildi
        icMekanlar[0].dekorEkle("temizlikciBtn.png", 55, 405, 68, 146);
        icMekanlar[0].dekorEkle("tavsanBtn.png", 700, 390, 77, 143);
        icMekanlar[0].engelEkle(new Rectangle(45, 225, 125, 85));
        icMekanlar[0].engelEkle(new Rectangle(235, 165, 125, 85));
        icMekanlar[0].engelEkle(new Rectangle(395, 250, 125, 85));
        icMekanlar[0].engelEkle(new Rectangle(235, 385, 125, 85));
        icMekanlar[0].engelEkle(new Rectangle(75, 575, 125, 85));
        icMekanlar[0].engelEkle(new Rectangle(575, 145, 48, 610));
        icMekanlar[0].engelEkle(new Rectangle(855, 145, 55, 610));

        // MARKET: ust tezgah ve orta reyonlar gorsellere tam hizalandi
        icMekanlar[3].dekorEkle("kasiyerBtn.png", 675, 560, 66, 143);
        icMekanlar[3].engelEkle(new Rectangle(65, 155, 95, 90));
        icMekanlar[3].engelEkle(new Rectangle(220, 170, 240, 105));
        icMekanlar[3].engelEkle(new Rectangle(575, 130, 130, 80));
        icMekanlar[3].engelEkle(new Rectangle(145, 365, 160, 70));
        icMekanlar[3].engelEkle(new Rectangle(460, 365, 165, 70));
        icMekanlar[3].engelEkle(new Rectangle(145, 555, 160, 65));
        icMekanlar[3].engelEkle(new Rectangle(460, 555, 165, 65));

        // DEPO: ust hucre parmakliklari ve alt sandiklar tam hizalandi
        icMekanlar[5].dekorEkle("cocuk1.png", 45, 125, 48, 80);
        icMekanlar[5].dekorEkle("cocuk2.png", 225, 125, 49, 75);
        icMekanlar[5].dekorEkle("cocuk3.png", 290, 125, 43, 77);
        icMekanlar[5].dekorEkle("cocuk4.png", 455, 125, 44, 78);
        icMekanlar[5].engelEkle(new Rectangle(12, 20, 566, 215));
        icMekanlar[5].engelEkle(new Rectangle(205, 505, 100, 65));
        icMekanlar[5].engelEkle(new Rectangle(330, 505, 100, 65));
        icMekanlar[5].engelEkle(new Rectangle(455, 505, 100, 65));
        icMekanlar[5].engelEkle(new Rectangle(15, 370, 45, 65));
         icMekanlar[5].engelEkle(new Rectangle(200, 150, 600, 180));  // Ust hucre parmakliklari

        // VROOM OFISI: kasa ve orta masa/sandalyeler daraltildi
        icMekanlar[4].dekorGizle("kasaBtn.png");
        icMekanlar[4].dekorEkle("kurtBtn.png", 200, 100, 104, 186);
        icMekanlar[4].engelEkle(new Rectangle(10, 145, 75, 70));
        icMekanlar[4].engelEkle(new Rectangle(135, 195, 250, 105));

        // KAYIP COCUGUN EVI: tum mobilyalar gorsellere tam hizalandi, koridorlar acik
        icMekanlar[1].engelEkle(new Rectangle(15, 95, 125, 110));      // Sol ust mor yatak
        icMekanlar[1].engelEkle(new Rectangle(155, 125, 165, 85));     // Yatak yani calisma masasi
        icMekanlar[1].engelEkle(new Rectangle(455, 95, 110, 110));     // Mutfak sol erzak dolabi
        icMekanlar[1].engelEkle(new Rectangle(565, 115, 175, 90));     // Kavanozlu mutfak tezgahi
        icMekanlar[1].engelEkle(new Rectangle(795, 95, 190, 110));     // Sag ust lavabolu tezgah
        icMekanlar[1].engelEkle(new Rectangle(790, 230, 170, 58));     // Yemek masasi
        icMekanlar[1].engelEkle(new Rectangle(410, 330, 240, 75));     // Orta ikili kitaplik
        icMekanlar[1].engelEkle(new Rectangle(665, 325, 155, 70));     // Meyve sepetli tezgah
        icMekanlar[1].engelEkle(new Rectangle(15, 585, 240, 65));      // Sol alt ahsap dolap
        icMekanlar[1].engelEkle(new Rectangle(815, 495, 200, 85));     // Sag alt mavi koltuk
        icMekanlar[1].engelEkle(new Rectangle(330, 90, 50, 235));      // Yatak odasi - mutfak ara duvari (alt gecis acildi)
        icMekanlar[1].engelEkle(new Rectangle(0, 315, 195, 95));       // Sol orta somine ve raf
        icMekanlar[1].engelEkle(new Rectangle(195, 295, 65, 70));      // Vitrin dolap (gecis koridoru acildi)
        icMekanlar[1].engelEkle(new Rectangle(485, 685, 145, 85));     // Alt orta pastali masa
    }

    private final IcMekan[] icMekanlar = new IcMekan[6];

    private IcMekan icMekanBul(String arkaPlanAdi) {
        if ("kafeHarita.png".equals(arkaPlanAdi)) return icMekanlar[0];
        if ("cocugunevHarita.png".equals(arkaPlanAdi)) return icMekanlar[1];
        if ("polisHarita.png".equals(arkaPlanAdi)) return icMekanlar[2];
        if ("marketHarita.png".equals(arkaPlanAdi)) return icMekanlar[3];
        if ("ofisHarita.png".equals(arkaPlanAdi)) return icMekanlar[4];
        if ("depoHarita.png".equals(arkaPlanAdi)) return icMekanlar[5];
        return null;
    }

    private void icMekanaGir(IcMekan mekan) {
        if (mekan == null) return;
        disariDonusX = oyuncu.getX();
        disariDonusY = oyuncu.getY();
        aktifIcMekan = mekan;
        if ("DEPO".equals(mekan.getAd())) {
            hikayeAkisi.ilerle(HikayeAkisi.Asama.DEPO, HikayeAkisi.Asama.COCUKLARI_KURTAR);
        }
        // Kayip cocugun evine ilk giriste, odanin durumunu anlatan tek seferlik satir.
        if ("Kayip Cocugun Evi".equals(mekan.getAd()) && !cocukEviGirisSozlendi) {
            cocukEviGirisSozlendi = true;
            diyalogYonetici.baslat("cocukEviIlkGiris",
                    d("Kedi", "İlginç, her yer darmadağınık, kapı açık, evde ise kimse yok."));
        }
        // Polisler geldikten sonraki ikinci ofis ziyaretinde kurt artık odada bulunmaz.
        if ("Vroom Ofisi".equals(mekan.getAd())
                && hikayeAkisi.getAsama().ordinal() >= HikayeAkisi.Asama.DESTEK.ordinal()) {
            kurtuOfistenKaldir();
        }
        panoAcik = false;
        oyuncu.setKonum(mekan.getBaslangicX(), mekan.getBaslangicY());
        yakinBina = null;
        yakinGiris = null;
        kapiGecisKilitli = false;
        requestFocusInWindow();
    }

    private void icMekandanCik() {
        aktifIcMekan = null;
        panoAcik = false;
        oyuncu.setKonum(disariDonusX, disariDonusY);
        yakinBina = null;
        yakinGiris = null;
        kapiGecisKilitli = true;
        kamerayiGuncelle();
        hedefBildirimiTetikle();
    }

    private void oyunDongusu() {
        if (hedefBildirimSure > 0) {
            hedefBildirimSure--;
        }
        muzikGuncelle();
        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN
                && !duraklatildi && !envanterAcik && !panoAcik
                && !sifreIncelemede && !kasaPanelAcik && !diyalogYonetici.aktifMi()) {
            int dx = (sag ? 1 : 0) - (sol ? 1 : 0);
            int dy = (asagi ? 1 : 0) - (yukari ? 1 : 0);

            if (aktifIcMekan == null) {
                oyuncu.hareketEt(dx, dy, aktifHarita);

                // Binaya G tusuyla degil, kapinin esigine kadar yuruyerek girilir.
                if (kapiGecisKilitli
                        && !aktifHarita.herhangiBirGirisAlanindaMi(oyuncu)) {
                    kapiGecisKilitli = false;
                }
                yakinGiris = kapiGecisKilitli
                        ? null : aktifHarita.girisAlaniBul(oyuncu);
                if (yakinGiris != null && yakinGiris.getHedefHarita() != null
                        && binaGirisIzinli(yakinGiris)) {
                    IcMekan mekan = icMekanBul(yakinGiris.getHedefHarita());
                    if (mekan != null) {
                        icMekanaGir(mekan);
                    }
                }

                yakinBina = aktifHarita.yakinBinaBul(oyuncu);
                kamerayiGuncelle();
            } else {
                oyuncu.hareketEt(dx, dy, aktifIcMekan);
                // Ic mekandan cikis da kapinin esigine yuruyerek yapilir.
                if (aktifIcMekan.cikisaYakinMi(oyuncu.sinirKutusu())) {
                    icMekandanCik();
                }
            }

        } else {
            oyuncu.dur();
        }
        repaint();
    }

    private void kamerayiGuncelle() {
        kameraX = (int) oyuncu.getX() - EKRAN_GENISLIK / 2;
        kameraY = (int) oyuncu.getY() - EKRAN_YUKSEKLIK / 2;
        kameraX = Math.max(0, Math.min(Harita.GENISLIK - EKRAN_GENISLIK, kameraX));
        kameraY = Math.max(0, Math.min(Harita.YUKSEKLIK - EKRAN_YUKSEKLIK, kameraY));
    }

    @Override
    protected void paintComponent(Graphics grafik) {
        super.paintComponent(grafik);
        Graphics2D g = (Graphics2D) grafik.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU) {
            anaMenuCiz(g);
        } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.ISIM_GIRISI) {
            isimGirisiCiz(g);
        } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR) {
            ayarlarCiz(g);
        } else {
            oyunEkraniCiz(g);
        }
        g.dispose();
    }

    private void anaMenuCiz(Graphics2D g) {
        Image arkaPlan = gorseller.yukle("girissayfabg.png");
        if (arkaPlan != null) g.drawImage(arkaPlan, 0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK, null);
        else {
            g.setColor(new Color(35, 55, 42));
            g.fillRect(0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK);
        }

        // Maskot ve baslik ornek tasarimdaki gibi sol kolonda yer alir.
        Image kedi = gorseller.yukle("girissayfasikedimaskot.png");
        if (kedi != null) g.drawImage(kedi, 55, 65, 455, 405, null);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 67));
        g.setColor(new Color(15, 35, 35, 210));
        g.drawString("CAT NOIR", 66, 585);
        g.setColor(Color.WHITE);
        g.drawString("CAT NOIR", 62, 580);

        // Hikaye tamamlandiginda ana menu bir tesekkur/kredi ekranina donusur.
        // Bu ekranda Oyna ve Ayarlar kullanilmaz; yalnizca Cikis kalir.
        if (hikayeAkisi.tamamlandiMi()) {
            bitisMenusuCiz(g);
            return;
        }

        // Oyun daha once baslatildiysa Oyna yerine Devam Et gosterilir.
        String baslaButonu = oyunKaydiVar ? "devamBtn.png" : "oynaBtn.png";
        butonCiz(g, baslaButonu, baslaAlan, baslaUzerinde);
        butonCiz(g, "ayarlarBtn.png", ayarlarAlan, ayarlarUzerinde);
        butonCiz(g, "cikisBtn.png", cikisAlan, cikisUzerinde);
    }

    private void isimGirisiCiz(Graphics2D g) {
        Image arkaPlan = gorseller.yukle("girissayfabg.png");
        if (arkaPlan != null) g.drawImage(arkaPlan, 0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK, null);
        else {
            g.setColor(new Color(35, 55, 42));
            g.fillRect(0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK);
        }
        pixelPanelCiz(g, 245, 205, 510, 300);
        pixelYazi(g, "DEDEKTIFIN ADI", 365, 270, 25);
        pixelPanelCiz(g, 330, 315, 340, 75);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
        g.setColor(new Color(72, 48, 32));
        String ad = isimGirisi.length() == 0 ? "_ _ _ _ _" : isimGirisi.toString();
        ortaliMetinCiz(g, ad, 500, 362);
        pixelYazi(g, "EN FAZLA 5 KARAKTER", 380, 425, 15);
        pixelYazi(g, "ENTER: BASLA   ESC: GERI", 340, 465, 15);
    }

    private void bitisMenusuCiz(Graphics2D g) {
        // Sag parsomendeki butonlarin yerini kapanis mesaji ve ekip bilgileri alir.
        String[] satirlar = {
                "Oynadığınız için",
                "teşekkürler.",
                "",
                "Sude T: Backend ve hikaye",
                "Nisa M: Frontend ve çizimler",
                "Bora S: Frontend ve müzikler"
        };
        g.setColor(new Color(72, 48, 32));
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 21));
        ortaliMetinCiz(g, satirlar[0], 745, 225);
        ortaliMetinCiz(g, satirlar[1], 745, 260);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        ortaliMetinCiz(g, satirlar[3], 745, 355);
        ortaliMetinCiz(g, satirlar[4], 745, 405);
        ortaliMetinCiz(g, satirlar[5], 745, 455);

        butonCiz(g, "cikisBtn.png", cikisAlan, cikisUzerinde);
    }

    private void ortaliMetinCiz(Graphics2D g, String yazi, int merkezX, int y) {
        int x = merkezX - g.getFontMetrics().stringWidth(yazi) / 2;
        g.drawString(yazi, x, y);
    }

    private void ayarlarCiz(Graphics2D g) {
        Image arkaPlan = gorseller.yukle("girissayfabg.png");
        if (arkaPlan != null) g.drawImage(arkaPlan, 0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK, null);
        else {
            g.setColor(new Color(35, 55, 42));
            g.fillRect(0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK);
        }

        // Ayarlarda maskot ve CAT NOIR basligi gizlenir; menu.png sol parşomen olur.
        Image ayarlarPaneli = gorseller.yukle("menu.png");
        if (ayarlarPaneli != null) g.drawImage(ayarlarPaneli, 12, 65, 500, 580, null);

        ayarMetni(g, "AYARLAR", 82, 180, 30, true);
        ayarMetni(g, "MUZIK", 82, 270, 22, false);
        secenekCiz(g, 250, 250, oyunDurumu.isMuzikAcik(), "ACIK");
        secenekCiz(g, 370, 250, !oyunDurumu.isMuzikAcik(), "KAPALI");
        ayarMetni(g, "HAREKET", 82, 395, 22, false);
        secenekCiz(g, 250, 375, oyunDurumu.isWasdKontrol(), "WASD");
        secenekCiz(g, 370, 375, !oyunDurumu.isWasdKontrol(), "OKLAR");
        ayarMetni(g, "ANA MENUYE DONMEK ICIN ESC", 82, 555, 13, false);

        // Sag taraftaki butonlar korunur; Devam Et mevcut oturumu surdurur.
        String baslaButonu = oyunKaydiVar && !hikayeAkisi.tamamlandiMi()
                ? "devamBtn.png" : "oynaBtn.png";
        butonCiz(g, baslaButonu, baslaAlan, baslaUzerinde);
        butonCiz(g, "ayarlarBtn.png", ayarlarAlan, ayarlarUzerinde);
        butonCiz(g, "cikisBtn.png", cikisAlan, cikisUzerinde);
    }

    private void ayarMetni(Graphics2D g, String yazi, int x, int y, int boyut, boolean baslik) {
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, boyut));
        g.setColor(new Color(72, 48, 32));
        g.drawString(yazi, x + 2, y + 2);
        g.setColor(baslik ? new Color(255, 255, 245) : new Color(250, 244, 224));
        g.drawString(yazi, x, y);
    }

    private void secenekCiz(Graphics2D g, int x, int y, boolean secili, String yazi) {
        g.setStroke(new BasicStroke(3));
        g.setColor(secili ? new Color(220, 175, 75) : new Color(255, 255, 245));
        g.drawOval(x, y, 22, 22);
        if (secili) g.fillOval(x + 5, y + 5, 12, 12);
        ayarMetni(g, yazi, x + 31, y + 19, 16, false);
    }

    private void oyunEkraniCiz(Graphics2D g) {
        Graphics2D dunya = (Graphics2D) g.create();
        String bolum;
        if (aktifIcMekan == null) {
            dunya.translate(-kameraX, -kameraY);
            aktifHarita.arkaPlanCiz(dunya, gorseller);
            aktifHarita.oyuncuDerinliginiAyarla((int) oyuncu.getY() + 108);
            aktifHarita.binalariCiz(dunya, gorseller, false);
            oyuncu.ciz(dunya, gorseller);
            aktifHarita.binalariCiz(dunya, gorseller, true);
            if (hitboxGoster) {
                aktifHarita.engelleriCiz(dunya);
                Rectangle k = oyuncu.sinirKutusu();
                dunya.setColor(Color.CYAN);
                dunya.drawRect(k.x, k.y, k.width, k.height);
            }
            bolum = aktifHarita == kasabaDisi ? "KASABA DISI" : "KASABA";
        } else {
            int ofsetX = aktifIcMekan.getOfsetX(EKRAN_GENISLIK);
            int ofsetY = aktifIcMekan.getOfsetY(EKRAN_YUKSEKLIK);
            dunya.translate(ofsetX, ofsetY);
            aktifIcMekan.ciz(dunya, gorseller);
            oyuncu.ciz(dunya, gorseller);
            if (hitboxGoster) {
                aktifIcMekan.engelleriCiz(dunya);
                Rectangle k = oyuncu.sinirKutusu();
                dunya.setColor(Color.CYAN);
                dunya.drawRect(k.x, k.y, k.width, k.height);
            }
            bolum = aktifIcMekan.getAd().toUpperCase();
        }
        dunya.dispose();

        pixelPanelCiz(g, 14, 14, 500, 48);
        String baslik = oyuncuAdi.isEmpty() ? bolum : bolum + "  |  " + oyuncuAdi;
        pixelYazi(g, baslik, 27, 44, 17);
        if (aktifIcMekan == null && !hikayeAkisi.tamamlandiMi()) {
            pixelPanelCiz(g, 14, 68, 500, 34);
            pixelYazi(g, "HEDEF: " + siradakiHedefMetni(), 27, 90, 13);
        }

        if (aktifIcMekan == null && hedefBildirimSure > 0 && !hedefBildirimMetni.isEmpty()) {
            pixelPanelCiz(g, 190, 112, 620, 56);
            pixelYazi(g, "SIRADAKI HEDEF", 425, 134, 14);
            ortaliMetinCiz(g, hedefBildirimMetni, 500, 156);
        }
        // Sag ustte sabit envanter ve ayarlar simgeleri.
        Image canta = gorseller.yukle("cantaBtn.png");
        if (canta != null) g.drawImage(canta, cantaAlan.x, cantaAlan.y, cantaAlan.width, cantaAlan.height, null);
        Image ayar = gorseller.yukle("ayarlarIcon.png");
        if (ayar != null) g.drawImage(ayar, oyunAyarAlan.x, oyunAyarAlan.y,
                oyunAyarAlan.width, oyunAyarAlan.height, null);
        pixelPanelCiz(g, cantaAlan.x - 3, cantaAlan.y - 3, 48, 48);
        pixelPanelCiz(g, oyunAyarAlan.x - 3, oyunAyarAlan.y - 3, 48, 48);
        // Paneller ikonlarin arkasinda kalmasin.
        if (canta != null) g.drawImage(canta, cantaAlan.x, cantaAlan.y, cantaAlan.width, cantaAlan.height, null);
        if (ayar != null) g.drawImage(ayar, oyunAyarAlan.x, oyunAyarAlan.y,
                oyunAyarAlan.width, oyunAyarAlan.height, null);

        if (duraklatildi) {
            pixelPanelCiz(g, 300, 230, 400, 270);
            pixelYazi(g, "OYUN DURAKLATILDI", 345, 300, 20);
            butonCiz(g, "menuBtn.png", menuDonAlan, false);
            butonCiz(g, "devamBtn.png", devamAlan, false);
        }
        if (panoAcik) {
            panoVeEnvanterCiz(g);
        } else if (envanterAcik) {
            envanterCiz(g);
        }
        if (sifreIncelemede) sifreGoruntuleCiz(g);
        if (diyalogYonetici.aktifMi()) diyalogCiz(g);
        if (kasaPanelAcik) kasaPanelCiz(g);
        if (!kasaPanelAcik && !panoAcik && !envanterAcik && !duraklatildi && !diyalogYonetici.aktifMi() && etkilesimMumkunMu()) {
            pixelPanelCiz(g, 365, 675, 270, 42);
            pixelYazi(g, "G ile etkilesime gec", 405, 702, 15);
        }
    }

    /**
     * Keskin koseli, piksel oyun arayuzune uygun bej panel.
     */
    private void pixelPanelCiz(Graphics2D g, int x, int y, int w, int h) {
        int[] xs = {x + 5, x + w - 5, x + w, x + w, x + w - 5, x + 5, x, x};
        int[] ys = {y, y, y + 5, y + h - 5, y + h, y + h, y + h - 5, y + 5};
        g.setColor(new Color(49, 34, 27));
        g.fillPolygon(xs, ys, 8);
        for (int i = 0; i < 8; i++) {
            xs[i] -= 3;
            ys[i] -= 3;
        }
        g.setColor(new Color(225, 196, 145));
        g.fillPolygon(xs, ys, 8);
        g.setColor(new Color(112, 75, 48));
        g.setStroke(new BasicStroke(2));
        g.drawPolygon(xs, ys, 8);
        g.setColor(new Color(244, 222, 181));
        g.drawLine(x + 7, y + 3, x + w - 8, y + 3);
    }

    private void pixelYazi(Graphics2D g, String yazi, int x, int y, int boyut) {
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, boyut));
        g.setColor(new Color(65, 43, 31));
        g.drawString(yazi, x + 1, y + 1);
        g.drawString(yazi, x, y);
    }

    private void envanterCiz(Graphics2D g) {
        pixelPanelCiz(g, 285, 155, 430, 430);
        pixelYazi(g, "ENVANTER", 420, 205, 24);
        envanterYuvalariCiz(g, 330, 245, 5, 3, 70, 75, envanterEsya, false);
        pixelYazi(g, "Esya secmek icin tikla.", 365, 500, 13);
        pixelYazi(g, "Kapatmak icin canta simgesine tikla.", 310, 535, 11);
    }

    private void envanterYuvalariCiz(Graphics2D g, int basX, int basY,
                                     int sutunSayisi, int satirSayisi,
                                     int aralikX, int aralikY,
                                     List<String> esyalar, boolean panoModu) {
        int yuva = 0;
        for (int satir = 0; satir < satirSayisi; satir++) {
            for (int sutun = 0; sutun < sutunSayisi; sutun++) {
                int x = basX + sutun * aralikX;
                int y = basY + satir * aralikY;
                g.setColor(new Color(112, 75, 48));
                g.fillRect(x, y, 58, 58);
                g.setColor(new Color(205, 174, 124));
                g.fillRect(x + 3, y + 3, 52, 52);
                if (yuva < esyalar.size()) {
                    Image ikon = gorseller.yukle(esyalar.get(yuva));
                    if (ikon != null) {
                        int iw = ikon.getWidth(null), ih = ikon.getHeight(null);
                        double scale = Math.min(46.0 / iw, 46.0 / ih);
                        int w = Math.max(1, (int) (iw * scale));
                        int h = Math.max(1, (int) (ih * scale));
                        g.drawImage(ikon, x + (58 - w) / 2, y + (58 - h) / 2, w, h, null);
                    }
                }
                yuva++;
            }
        }
    }

    /**
     * Pano ve envanter ayni pencerede; esyalar iki taraf arasinda tasinabilir.
     */
    private void panoVeEnvanterCiz(Graphics2D g) {
        pixelPanelCiz(g, 35, 105, 930, 545);
        pixelYazi(g, "DELIL PANOSU", 175, 150, 22);
        pixelYazi(g, "ENVANTER", 650, 150, 22);
        Image pano = gorseller.yukle("Pano.png");
        if (pano != null) g.drawImage(pano, 65, 180, 500, 360, null);

        // Pano uzerindeki on gorunmez yuva: yalnizca esya yerlestirilince icerik gorunur.
        for (int i = 0; i < panoEsya.length; i++) {
            int col = i % 5;
            int row = i / 5;
            int x = 105 + col * 88;
            int y = 245 + row * 130;
            String esya = panoEsya[i];
            if (esya != null) {
                Image img = gorseller.yukle(esya);
                if (img != null) g.drawImage(img, x, y, 48, 48, null);
            }
        }
        envanterYuvalariCiz(g, 625, 205, 4, 3, 78, 82, envanterEsya, true);
        pixelYazi(g, "Envanterden panoya, panodan envantere tikla.", 570, 495, 11);
        pixelYazi(g, "ESC: kapat", 430, 610, 13);
    }

    private void sifreGoruntuleCiz(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 210));
        g.fillRect(0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK);
        Image resim = incelenenEsya == null ? null : gorseller.yukle(incelenenEsya);
        if (resim != null) {
            int kaynakW = Math.max(1, resim.getWidth(null));
            int kaynakH = Math.max(1, resim.getHeight(null));
            // PNG'nin oranini koruyarak ekranda buyuk, okunabilir bir onizleme goster.
            double olcek = Math.min(2.0, Math.min(680.0 / kaynakW, 500.0 / kaynakH));
            int w = Math.max(1, (int) (kaynakW * olcek));
            int h = Math.max(1, (int) (kaynakH * olcek));
            int x = (EKRAN_GENISLIK - w) / 2;
            int y = (EKRAN_YUKSEKLIK - h) / 2 - 12;
            pixelPanelCiz(g, x - 18, y - 18, w + 36, h + 70);
            g.drawImage(resim, x, y, w, h, null);
            pixelYazi(g, "ESC veya tikla: kapat", 390, y + h + 35, 14);
        }
    }

    private boolean etkilesimMumkunMu() {
        return hikayeEtkilesimiMumkunMu() || (aktifIcMekan == null
                ? yakinBina != null
                : ("Polis Merkezi".equals(aktifIcMekan.getAd())
                && new Rectangle(95, 65, 115, 100).intersects(oyuncu.sinirKutusu()))
                || ("Vroom Ofisi".equals(aktifIcMekan.getAd())
                && hikayeAkisi.getAsama() == HikayeAkisi.Asama.KASA_SIFRE
                && !anahtarAlindi
                && new Rectangle(5, 118, 165, 120).intersects(oyuncu.sinirKutusu())));
    }

    private boolean binaGirisIzinli(Bina bina) {
        String ad = bina.getAd();
        HikayeAkisi.Asama asama = hikayeAkisi.getAsama();
        if ("Kafe".equals(ad)) return asama.ordinal() >= HikayeAkisi.Asama.TAVSAN_SIPARIS.ordinal()
                && asama.ordinal() < HikayeAkisi.Asama.POLIS.ordinal();
        if ("Market".equals(ad)) return asama.ordinal() >= HikayeAkisi.Asama.KASIYER.ordinal();
        if ("Karakol".equals(ad)) return asama.ordinal() >= HikayeAkisi.Asama.POLIS.ordinal();
        // Ilk ziyaret VROOM asamasinda; ikinci ziyaret ancak telsiz cagrisi
        // tamamlanip polisler geldikten sonra (DESTEK) acilir.
        if ("Vroom Ofisi".equals(ad)) return asama == HikayeAkisi.Asama.VROOM
                || asama.ordinal() >= HikayeAkisi.Asama.DESTEK.ordinal();
        if ("Kacakcilik Deposu".equals(ad)) return anahtarAlindi
                && asama.ordinal() >= HikayeAkisi.Asama.DEPO.ordinal();
        return true;
    }

    private boolean alanOyuncuyaYakin(Rectangle alan) {
        return alan.intersects(oyuncu.sinirKutusu());
    }

    private boolean hikayeEtkilesimiMumkunMu() {
        if (diyalogYonetici.aktifMi()) return false;
        HikayeAkisi.Asama a = hikayeAkisi.getAsama();
        if (aktifIcMekan == null) {
            if (aktifHarita != kasaba) return false;
            // Komşu 1 Ev1'de (mor ev), Komşu 2 Ev3'te (mavi ev).
            // Tetikleyiciler kapı eşiğinin DIŞINDA; oyuncunun alt-gövde
            // çarpışma kutusu ile kesişecek şekilde tanımlanır.
            if (a == HikayeAkisi.Asama.KOMSU_1)
                return alanOyuncuyaYakin(new Rectangle(535, 1015, 145, 130));
            if (a == HikayeAkisi.Asama.KOMSU_2)
                return alanOyuncuyaYakin(new Rectangle(325, 460, 145, 130));
            return false;
        }
        String mekan = aktifIcMekan.getAd();
        if ("Kafe".equals(mekan)) {
            if (a == HikayeAkisi.Asama.TAVSAN_SIPARIS || a == HikayeAkisi.Asama.TAVSAN_SORGU)
                return alanOyuncuyaYakin(new Rectangle(520, 380, 120, 170));
            if (a == HikayeAkisi.Asama.TEMIZLIKCI_ILK || a == HikayeAkisi.Asama.TEMIZLIKCI_SON)
                return alanOyuncuyaYakin(new Rectangle(45, 395, 90, 160));
        }
        if ("Supermarket".equals(mekan) && a == HikayeAkisi.Asama.KASIYER)
            return alanOyuncuyaYakin(new Rectangle(660, 550, 85, 155));
        if ("Polis Merkezi".equals(mekan) && a == HikayeAkisi.Asama.POLIS)
            return alanOyuncuyaYakin(new Rectangle(275, 100, 220, 180))
                    && (!polisHatirlatmaYapildi || envanterEsya.isEmpty());
        if ("Vroom Ofisi".equals(mekan) && a == HikayeAkisi.Asama.VROOM)
            return alanOyuncuyaYakin(new Rectangle(0, 140, 130, 205));
        if ("Vroom Ofisi".equals(mekan) && a == HikayeAkisi.Asama.DESTEK)
            return alanOyuncuyaYakin(new Rectangle(5, 118, 165, 120));
        if ("DEPO".equals(mekan) && a == HikayeAkisi.Asama.COCUKLARI_KURTAR)
            return alanOyuncuyaYakin(new Rectangle(100, 150, 560, 210));
        return false;
    }

    private void diyalogCiz(Graphics2D g) {
        DiyalogYonetici.Satir satir = diyalogYonetici.getAktifSatir();
        if (satir == null) return;

        // Tavsanin konusmasi servis tezgahinin yaninda acilir; diger
        // karakterlerin diyaloglari mevcut alt paneli kullanmaya devam eder.
        if (aktifIcMekan != null && "Kafe".equals(aktifIcMekan.getAd())
                && "Tavşan".equals(satir.getKonusmaci())) {
            pixelPanelCiz(g, 520, 445, 450, 190);
            pixelYazi(g, satir.getKonusmaci().toUpperCase(), 545, 480, 16);
            metniSatirlaraBol(g, satir.getMetin(), 545, 515, 15, 395);
            pixelYazi(g, "DEVAM: ENTER / SPACE", 710, 610, 11);
            return;
        }

        pixelPanelCiz(g, 35, 575, 930, 140);
        pixelYazi(g, satir.getKonusmaci().toUpperCase(), 65, 615, 17);
        metniSatirlaraBol(g, satir.getMetin(), 65, 650, 18, 850);
        pixelYazi(g, "DEVAM: ENTER / SPACE", 690, 695, 12);
    }

    private void metniSatirlaraBol(Graphics2D g, String metin, int x, int y,
                                   int fontBoyutu, int maxGenislik) {
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, fontBoyutu));
        StringBuilder satir = new StringBuilder();
        int satirY = y;
        for (String kelime : metin.split(" ")) {
            String aday = satir.length() == 0 ? kelime : satir + " " + kelime;
            if (g.getFontMetrics().stringWidth(aday) > maxGenislik && satir.length() > 0) {
                g.drawString(satir.toString(), x, satirY);
                satir.setLength(0);
                satir.append(kelime);
                satirY += 25;
            } else {
                if (satir.length() > 0) satir.append(' ');
                satir.append(kelime);
            }
        }
        if (satir.length() > 0) g.drawString(satir.toString(), x, satirY);
    }

    private DiyalogYonetici.Satir d(String kisi, String metin) {
        return new DiyalogYonetici.Satir(kisi, metin);
    }

    private void hikayeDiyalogunuBaslat() {
        switch (hikayeAkisi.getAsama()) {
            case KOMSU_1 -> diyalogYonetici.baslat("komsu1",
                    d("Kedi", "(zili çalar)"), d("Komşu 1", "..."),
                    d("Komşu 1", "Ne var?"),
                    d("Kedi", "Merhaba efendim, birkaç sorum var, içeri gire-"),
                    d("Komşu 1", "Ah yine mi sizler!"),
                    d("Komşu 1", "(Kapıyı şiddetle kapatır.)"), d("Kedi", "..."));
            case KOMSU_2 -> diyalogYonetici.baslat("komsu2",
                    d("Kedi", "(zili çalar)"), d("Komşu 2", "Kim ooo?"),
                    d("Kedi", "Efendim, birkaç soru sormak istiyorum, içeri girebilir miyim?"),
                    d("Komşu 2", "Ehh, kapıdan konuşsak olmaz mı? Müsait değilim!"),
                    d("Kedi", "O zaman sorayım, (fısıldayarak) çocuğunuz var mı?"),
                    d("Komşu 2", "Sen de kimsin be?!"),
                    d("Kedi", "Yanlış anlamayın lütfen! Polisim, bunun hakkında sorularım var!"),
                    d("Komşu 2", "Hayır yok."),
                    d("Kedi", "Peki... kasabadaki çocuk kaçırılma olaylarını biliyor musunuz?"),
                    d("Komşu 2", "Ah, kim bilmiyor ki?"),
                    d("Kedi", "Kaybolmadan önce çocukların birileriyle takıldıklarını gördünüz mü?"),
                    d("Komşu 2", "Hmm..."),
                    d("Komşu 2", "Hayır?"), d("Komşu 2", "Dur evet-"),
                    d("Kedi", "Eh-"),
                    d("Komşu 2", "Bir saniye yazabilir miyim? Konuşmak istemiyorum bu konuyu."),
                    d("Kedi", "Tabii ki efendim."),
                    d("Komşu 2", "..."), d("Komşu 2", "..."),
                    d("Komşu 2", "Buyurun, (defalarca katlanmış bir not verir)"),
                    d("Kedi", "(Notu açıp okur) Hmm..."),
                    d("Kedi", "Teşekkürler efendim. İyi akşamlar dilerim."),
                    d("Kedi", "(Bir not kağıdı ve kalem çıkarır ve okuduklarını yazar.)"));
            case TAVSAN_SIPARIS -> diyalogYonetici.baslat("tavsanSiparis",
                    d("Tavşan", "Ah, selam efendim, ne içmek istersiniz? Gününüz nasıl geçti?"),
                    d("Kedi", "Bir bardak sıcak süt alabilir miyim?"),
                    d("Tavşan", "Hemen hazırlıyorum!"));
            case TEMIZLIKCI_ILK -> diyalogYonetici.baslat("temizlikciIlk",
                    d("Kedi", "Selamlar efendim, kolay gelsin."),
                    d("Temizlikçi", "Teşekkür ederim."),
                    d("Kedi", "Bir şeyler mi sıktı canınızı? Maaşınız mı yatmadı, yardımcı olayım."),
                    d("Temizlikçi", "Geçenlerden bu yana çocuğumu arıyorum."),
                    d("Kedi", "Ah, kayıp mı oldu? Geçmiş olsun... ben de-"),
                    d("Temizlikçi", "Herhalde kayıp oldu ki arıyorum."),
                    d("Kedi", "Yanlış anlamayın lütfen, ben sadece bir-"),
                    d("Temizlikçi", "Burada kayboldu. Gözümün ucunda kayboldu meleğim..."),
                    d("Kedi", "Çok özür dilerim efendim. Kamera kayıtlarını isterseniz beraber inceleyelim."),
                    d("Temizlikçi", "Siz kimsiniz?"),
                    d("Kedi", "Ben bir sivil polisim, tam da bu konuyu araştırmak için bu kasabaya geldim."),
                    d("Temizlikçi", "Ah Tanrım! Lütfen küçük kızımı bana sağ salim getirin!"));
            case TAVSAN_SORGU -> diyalogYonetici.baslat("tavsanSorgu",
                    d("Tavşan", "Sütünüz hazır efendim! (Sütü masaya koyar)"),
                    d("Kedi", "Teşekkür ederim. (Parasını verir ve sütten bir yudum alır)"),
                    d("Kedi", "Buranın sahibi ile görüşme imkanım var mıdır?"),
                    d("Tavşan", "Buranın sahibi benim efendim, sorunuz nedir?"),
                    d("Kedi", "Kamera kayıtlarınızı incelemem gereken birtakım nedenler var, müsaade eder misiniz?"),
                    d("Tavşan", "Ah... onlar... kameralar çocuğun kaçırıldığı gün elektrik kesintisinden do-"),
                    d("Kedi", "Bir çocuğun kaçırılmasından dolayı bunu istediğimi daha söylemedim bile."),
                    d("Tavşan", "Efendim..."),
                    d("Tavşan", "... Bunu tek soran siz değilsiniz, ben de bu yüzden açıkçası söyledim..."),
                    d("Kedi", "Hanımefendi, yine de diğer kayıtlara bakabilir miyim?"),
                    d("Tavşan", "Uhh..."),
                    d("Tavşan", "Elektrik kesintisi diğer kayıtları da silmiş, kaydetmemişim."),
                    d("Kedi", "... Peki... (Sütünü bitirip tezgaha bardağını yavaşça bırakır)"),
                    d("Kedi", "Çocuk bu salonda mı kaçırıldı yoksa..."),
                    d("Tavşan", "Ah hayır tabii ki de, buna izin vermezdim! Temizlikçinin kızıyla abla kardeş gibiydik!"),
                    d("Kedi", "Hmm, peki nerede kaçırıldı?"),
                    d("Tavşan", "Benimle en son arka tarafta depoya kargoları diziyorduk, arkamı döndüm baktım ve..."),
                    d("Kedi", "Çocuk yoktu."),
                    d("Tavşan", "Evet..."),
                    d("Kedi", "Hangi kargo şirketi?"),
                    d("Tavşan", "Her zaman Vroom, başka bir lokal taşımacı yok zaten kasabada efendim."),
                    d("Kedi", "Peki, kafenin depo kısmına bakan ve kamerası olan başka bir esnaf var mı?"),
                    d("Tavşan", "Bilmiyorum efendim, hemen arkamızda Minimart var, olsa olsa onda olur."),
                    d("Kedi", "Teşekkürler, hayırlı işler."));
            case KASIYER -> diyalogYonetici.baslat("kasiyer",
                    d("Kedi", "Kolay gelsin hanımefendi, buraya kim bakıyor?"),
                    d("Kasiyer", "Ah, ben bakıyorum! Şu an rafları dizmekle uğraşıyordum, burada çalışıyorum."),
                    d("Kedi", "Çok güzel, biraz yardımınıza ihtiyacım olan birtakım konular var."),
                    d("Kasiyer", "Teşekkürler efendim, nasıl yardımcı olabilirim?"),
                    d("Kedi", "Ben bir sivil polisim, buradaki yaygınlaşan çocuk kaybolma olaylarını inceliyorum."),
                    d("Kedi", "Rica etsem dış bina kamera kayıtlarınıza bakabilir miyim?"),
                    d("Kasiyer", "Dış kameralarımız sürekli sabote edildikleri için onları tamir etmeyi aylar önce bıraktık."),
                    d("Kedi", "Duyduğuma çok üzüldüm. (Biraz bir şeyler mırıldanır kendince)"),
                    d("Kedi", "Peki, iç mekan kamera kayıtları mevcut mu?"),
                    d("Kasiyer", "Tabii ki efendim."),
                    d("Kasiyer", "Telefonunuz varsa Bluetooth ile hemen kameralara bağlayıp göstereyim isterseniz."),
                    d("Kedi", "(Telefonunu verir)"), d("Kasiyer", "Bir saniye..."),
                    d("Kasiyer", "Mevcut kayıtları telefonunuza yükledim. Hayırlı işler efendim."),
                    d("Kedi", "Teşekkürler."),
                    d("Kedi", "(Kayıtları tek tek inceler ve önemli bulduğu iki karenin ekran görüntüsünü alır.)"));
            case TEMIZLIKCI_SON -> diyalogYonetici.baslat("temizlikciSon",
                    d("Kedi", "Son bir sorum var efendim."),
                    d("Temizlikçi", "Evet?"),
                    d("Kedi", "Vroom şirketinin marka rengi nedir?"),
                    d("Temizlikçi", "Sarı efendim."));
            case POLIS -> diyalogYonetici.baslat("polis",
                    d("Kedi", "Zanlılar Vroom şirketiyle çalışıyor gibi görünüyor."),
                    d("Polis 1", "Delillerinizi yeterince topladınız mı?"),
                    d("Kedi", "Tabii ki de! Apaçık bir şekilde Vroom şirketi hep ortada!"),
                    d("Polis 2", "O zaman kasaba dışındaki ofislerine gidin. Artık oraya girebilmeniz için deliller tam."),
                    d("Kedi", "Siz tetikte olun, her an yardım için sizi çağırabilirim. Ben gidiyorum."),
                    d("Polis 1", "Dikkatli ol!"), d("Polis 2", "Seni bekliyor olacağız."));
            case VROOM -> diyalogYonetici.baslat("vroom",
                    d("Kurt", "Ne var."),
                    d("Kedi", "Müdür bey, şirketinizin çocuk trafikçiliğinde bir rol üstlendiğini gördük."),
                    d("Kurt", "Ne saçmalıyorsun sen öyle?"),
                    d("Kedi", "Delillerimiz tam. Benimle karakola gelmenizi rica ediyorum."),
                    d("Kurt", "Ben karakola falan gelmiyorum! Hikayelerinizi kendinize saklayın!"),
                    d("Kedi", "Efendim, lütfen zorluk çıkarmayın-"),
                    d("Kurt", "Gördüğün her şeyi unut kedicik, hiçbir şey görmedin!"),
                    d("Kedi", "Ooo, üstleniyoruz ha?"),
                    d("Kurt", "Seni uyarıyorum, çeneni kapamazsan bir daha pisicik geldiği yere dönemez!"),
                    d("Kedi", "Peki."));
            case TELSIZ -> diyalogYonetici.baslat("telsiz",
                    d("Kedi", "(Telsize bağlanır) Sesim geliyor mu? Kurt yanınızdaysa-"),
                    d("Polis 1", "Evet geliyor kedi, ne oldu?"),
                    d("Kedi", "Vroom müdürü beni tehdit etti. Acil desteğe ihtiyacım var."),
                    d("Polis 2", "Ben şimdi parçalarım o adamı! Yoldayım, geliyorum!"),
                    d("Kedi", "Yolda kimseyi parçalamadan gel de..."));
            case DESTEK -> diyalogYonetici.baslat("kasaPolis",
                    d("Kedi", "Hay- şifre istiyor... Ben ne düşündüm ki?!"),
                    d("Kedi", "(Telsize bağlanır)"),
                    d("Kedi", "Sesim geliyor mu? Kurt yanınızdaysa-"),
                    d("Polis 1", "GÜM GÜM BAM BAM!"),
                    d("Polis 2", "AMİRİM DÖVME ARTIK ADAM ÖLECEK!"),
                    d("Polis 1", "GÜM BAM BAM!"),
                    d("Polis", "AL SANA! BU BİR ÇOCUK İÇİN, BU İKİ ÇOCUK İÇİN, BU 3-"),
                    d("Polis 2", "ADAM ÖLECEK AMİRİM LÜTFEN! AMİRİM! AMİRİM!"),
                    d("Polis", "DAHA BİTMEDİ! ARABADAN ÇIKAR ŞUNU EZECEĞİM!"),
                    d("Kurt", "Heüğ... üüğğ... lütfen dur..."),
                    d("Polis", "GÜM!"),
                    d("Polis", "DURMAK YOK! BAM! GÜM!"),
                    d("Kedi", "Amirim?"),
                    d("Polis", "ÖF... Yoruldum. Ne var?! Hızlı konuş, dövüşmeye devam etmem lazım!"),
                    d("Kedi", "Kurt yaşıyor mu?"),
                    d("Polis", "Öldürmekle meşgulüm onu şu an!"),
                    d("Polis 2", "Adam boşluğa anlamsızca bakakaldı!"),
                    d("Polis", "Sor artık soracağını sen de!"),
                    d("Kedi", "Kurttan kasa şifresini alabilir misiniz?"),
                    d("Polis", "KASA ŞİFRESİ NE YOKSA TOKAT GELİYOR YİNE!"),
                    d("Kurt", "Mavi... mor... siyah... (bayılır)"),
                    d("Polis 2", "ADAM ÖLDÜ! AMİRİM! ADAM ÖLDÜ!"),
                    d("Kedi", "Her şey yolunda mı-"),
                    d("Polis", "Kapa telsizi!"),
                    d("Kedi", "(Telsizi kapatır) Mavi, mor, siyah..."),
                    d("Kedi", "(Masadaki boş bir kağıda bunları yazar.)"),
                    d("Kedi", "Ama kasa şifre istiyor... İşe bak. Ne olabilir ki?"));
            case COCUKLARI_KURTAR -> diyalogYonetici.baslat("cocuklariKurtar",
                    d("Kedi", "Hadi çocuklar, buradan kaçıyoruz!"));
            default -> {
            }
        }
    }

    private boolean hikayeEtkilesimiBaslat() {
        if (!hikayeEtkilesimiMumkunMu()) return false;
        if (hikayeAkisi.getAsama() == HikayeAkisi.Asama.POLIS && !polisHatirlatmaYapildi) {
            polisHatirlatmaYapildi = true;
            diyalogYonetici.baslat("polisHatirlatma",
                    d("Polis", "Delilleri panoya koymayı unutma kedi."));
        } else {
            // Polislerle asil gorusme, envanterdeki butun deliller panoya aktarilinca acilir.
            if (hikayeAkisi.getAsama() == HikayeAkisi.Asama.POLIS && !envanterEsya.isEmpty())
                return false;
            hikayeDiyalogunuBaslat();
        }
        repaint();
        return true;
    }

    private void diyalogTamamlandi(String sahne) {
        switch (sahne) {
            case "komsu1" -> hikayeAkisi.ilerle(HikayeAkisi.Asama.KOMSU_1, HikayeAkisi.Asama.KOMSU_2);
            case "komsu2" -> {
                esyaEkle("komsununNotu.png");
                hikayeAkisi.ilerle(HikayeAkisi.Asama.KOMSU_2, HikayeAkisi.Asama.TAVSAN_SIPARIS);
            }
            case "tavsanSiparis" ->
                    hikayeAkisi.ilerle(HikayeAkisi.Asama.TAVSAN_SIPARIS, HikayeAkisi.Asama.TEMIZLIKCI_ILK);
            case "temizlikciIlk" -> {
                esyaEkle("babaninNotu1.png");
                hikayeAkisi.ilerle(HikayeAkisi.Asama.TEMIZLIKCI_ILK, HikayeAkisi.Asama.TAVSAN_SORGU);
            }
            case "tavsanSorgu" -> {
                esyaEkle("tavsaninNotu1.png");
                esyaEkle("tavsaninNotu2.png");
                hikayeAkisi.ilerle(HikayeAkisi.Asama.TAVSAN_SORGU, HikayeAkisi.Asama.KASIYER);
            }
            case "kasiyer" -> {
                esyaEkle("kamerakaydi1.png");
                esyaEkle("kamerakaydi2.png");
                hikayeAkisi.ilerle(HikayeAkisi.Asama.KASIYER, HikayeAkisi.Asama.TEMIZLIKCI_SON);
            }
            case "temizlikciSon" -> {
                esyaEkle("babaninNotu2.png");
                hikayeAkisi.ilerle(HikayeAkisi.Asama.TEMIZLIKCI_SON, HikayeAkisi.Asama.POLIS);
            }
            case "polis" -> hikayeAkisi.ilerle(HikayeAkisi.Asama.POLIS, HikayeAkisi.Asama.VROOM);
            case "vroom" -> {
                // Kurt tehdidinden sonra ekran kararir ve kedi disarida belirir.
                aktifIcMekan = null;
                aktifHarita = kasabaDisi;
                oyuncu.setKonum(1120, 1000);
                hikayeAkisi.ilerle(HikayeAkisi.Asama.VROOM, HikayeAkisi.Asama.TELSIZ);
                hikayeDiyalogunuBaslat();
                kamerayiGuncelle();
            }
            case "telsiz" -> {
                // Polislerin geldigi asama. Ofis ancak bu konusma bitince yeniden acilir.
                hikayeAkisi.ilerle(HikayeAkisi.Asama.TELSIZ, HikayeAkisi.Asama.DESTEK);
                aktifHarita = kasabaDisi;
                aktifIcMekan = null;
                oyuncu.setKonum(1120, 1000);
                kamerayiGuncelle();
            }
            case "kasaPolis" -> {
                kurtTutuklandi();
                // Telsiz diyaloğu tamamen biter bitmez şifre notunu envantere ver.
                // Böylece oyuncu kasanın şifre panelini açmadan önce ipucunu inceleyebilir.
                if (!sifreNotuAlindi) {
                    esyaEkle(ESYA_SIFRE);
                    sifreNotuAlindi = true;
                }
                hikayeAkisi.ilerle(HikayeAkisi.Asama.DESTEK, HikayeAkisi.Asama.KASA_SIFRE);
            }
            case "cocuklariKurtar" -> {
                hikayeAkisi.ilerle(HikayeAkisi.Asama.COCUKLARI_KURTAR, HikayeAkisi.Asama.TAMAMLANDI);
                kasabaDisi.binaAktifYap("Gemi", true);
                anaMenuyeDon();
            }
            default -> {
            }
        }
        repaint();
    }

    private void esyaEkle(String dosyaAdi) {
        if (!envanterEsya.contains(dosyaAdi)) envanterEsya.add(dosyaAdi);
    }

    private void butonCiz(Graphics2D g, String dosya, Rectangle alan, boolean uzerinde) {
        Image resim = gorseller.yukle(dosya);
        if (resim == null) return;
        double olcek = uzerinde ? 1.12 : 1.0;
        int w = (int) (alan.width * olcek);
        int h = (int) (alan.height * olcek);
        g.drawImage(resim, alan.x - (w - alan.width) / 2,
                alan.y - (h - alan.height) / 2, w, h, null);
    }


    private void anaMenuyeDon() {
        // Harita, oda, oyuncu konumu, hikaye asamasi ve envanter sifirlanmaz.
        // Boylece ana menuden Devam Et secenegi ayni oturumu kaldigi yerden acar.
        diyalogYonetici.temizle();
        if (hikayeAkisi.tamamlandiMi()) oyunKaydiVar = false;
        duraklatildi = false;
        envanterAcik = false;
        panoAcik = false;
        sifreIncelemede = false;
        kasaPanelAcik = false;
        sol = sag = yukari = asagi = false;
        yakinBina = null;
        yakinGiris = null;
        oyunDurumu.setEkran(OyunDurumu.Ekran.ANA_MENU);
        requestFocusInWindow();
    }

    private void muzikGuncelle() {
        String dosya;
        if (oyunDurumu.getEkran() != OyunDurumu.Ekran.OYUN) {
            dosya = "muzikGirisEkrani.mp3";
        } else if (aktifIcMekan != null) {
            dosya = switch (aktifIcMekan.getAd()) {
                case "Kafe" -> "MuzikKafe.mp3";
                case "Supermarket" -> "MuzikSupermarket.mp3";
                case "Vroom Ofisi" -> "MuzikOfis.mp3";
                case "DEPO" -> "MuzikDepo.mp3";
                default -> "muzikKasaba1.mp3";
            };
        } else {
            dosya = aktifHarita == kasaba ? "muzikKasaba1.mp3" : "muzikKasaba2.mp3";
        }
        MuzikYonetici.guncelle(dosya, oyunDurumu.isMuzikAcik());
    }

    private void oyunaDevamEt() {
        if (oyunKaydiVar && !hikayeAkisi.tamamlandiMi()) {
            // GamePanel icindeki oyun nesneleri bellekte tutuldugu icin
            // harita, konum, hikaye ve envanter zaten kaldigi yerdedir.
            duraklatildi = false;
            envanterAcik = false;
            panoAcik = false;
            sifreIncelemede = false;
            kasaPanelAcik = false;
            sol = sag = yukari = asagi = false;
            oyunDurumu.setEkran(OyunDurumu.Ekran.OYUN);
            requestFocusInWindow();
        } else {
            yeniOyunBaslat();
        }
    }

    private void yeniOyunBaslat() {
        // Yeni oyun yalnizca ilk kez baslatilirken veya oyuncu yeni oyun isterken sifirlanir.
        oyunKaydiVar = true;
        // Oyun, kasaba disindaki iskelede baslar.
        aktifHarita = kasabaDisi;
        aktifIcMekan = null;
        panoAcik = false;
        oyuncu.setKonum(950, 1450);
        kameraX = 450;
        kameraY = 1075;
        duraklatildi = false;
        panoAcik = false;
        anahtarAlindi = false;
        sifreNotuAlindi = false;
        sifreIncelemede = false;
        incelenenEsya = null;
        kurtTutuklandi = false;
        cocukEviGirisSozlendi = false;
        polisHatirlatmaYapildi = false;
        kasaPanelAcik = false;
        kasaGirilenKod.setLength(0);
        kasaMesaj = "";
        sol = sag = yukari = asagi = false;
        yakinBina = null;
        yakinGiris = null;
        kasabaDisi.binaAktifYap("Gemi", false);
        hikayeAkisi.sifirla();
        diyalogYonetici.temizle();
        icMekanlar[4].dekorGizle("kasaBtn.png");
        icMekanlar[4].dekorEkle("kurtBtn.png", 35, 118, 92, 165);
        icMekanlar[4].engelEkle(new Rectangle(5, 150, 95, 85));
        envanterEsya.clear();
        for (int i = 0; i < panoEsya.length; i++) panoEsya[i] = null;
        oyunDurumu.setEkran(OyunDurumu.Ekran.OYUN);
        requestFocusInWindow();
    }

    /**
     * G tusu yalnizca otobus gibi harita nesneleri icin kullanilir.
     */
    private void binaEtkilesimi() {
        if (hikayeEtkilesimiBaslat()) return;
        if (aktifIcMekan != null) {
            icMekanEtkilesimi();
            return;
        }
        if (yakinBina == null) return;

        if ("Otobus".equals(yakinBina.getAd())) {
            if (aktifHarita == kasabaDisi) {
                aktifHarita = kasaba;
                oyuncu.setKonum(1350, 1785);
            } else {
                aktifHarita = kasabaDisi;
                oyuncu.setKonum(1130, 900);
            }
            yakinBina = null;
            yakinGiris = null;
            kapiGecisKilitli = false;
            kamerayiGuncelle();
        }
    }


    /**
     * Ic mekanlarda G tusuyla kullanilabilen pano ve mevcut kasa etkilesimi.
     */
    private void icMekanEtkilesimi() {
        Rectangle oyuncuAlani = oyuncu.sinirKutusu();
        if ("Polis Merkezi".equals(aktifIcMekan.getAd())
                && new Rectangle(95, 65, 115, 100).intersects(oyuncuAlani)) {
            panoAcik = !panoAcik;
            envanterAcik = false;
        } else if ("Vroom Ofisi".equals(aktifIcMekan.getAd())
                && hikayeAkisi.getAsama() == HikayeAkisi.Asama.KASA_SIFRE
                && !anahtarAlindi
                && new Rectangle(5, 118, 165, 120).intersects(oyuncuAlani)) {
            kasaGirilenKod.setLength(0);
            kasaMesaj = "3 haneli şifreyi gir.";
            kasaPanelAcik = true;
        }
    }

    /**
     * Hikaye akisi kurdu tutukladiginda bu metot cagrilir; kurt dekoru kaldirilir.
     */
    private void kurtuOfistenKaldir() {
        icMekanlar[4].dekorGizle("kurtBtn.png");
        icMekanlar[4].engelKaldir(new Rectangle(5, 150, 95, 85));
    }

    public void kurtTutuklandi() {
        kurtTutuklandi = true;
        kurtuOfistenKaldir();
        // Ofis arka planinda zaten bulunan kasa kullanilir; ikinci bir kasa cizilmez.
        icMekanlar[4].dekorGizle("kasaBtn.png");
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int tus = e.getKeyCode();
        if (tus == KeyEvent.VK_F1) {
            hitboxGoster = !hitboxGoster;
            repaint();
            return;
        }
        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.ISIM_GIRISI) {
            if (tus == KeyEvent.VK_ESCAPE) {
                oyunDurumu.setEkran(OyunDurumu.Ekran.ANA_MENU);
                repaint();
                return;
            }
            if (tus == KeyEvent.VK_BACK_SPACE && isimGirisi.length() > 0)
                isimGirisi.deleteCharAt(isimGirisi.length() - 1);
            if (tus == KeyEvent.VK_ENTER && isimGirisi.length() > 0) {
                oyuncuAdi = isimGirisi.toString();
                yeniOyunBaslat();
            }
            repaint();
            return;
        }
        if (tus == KeyEvent.VK_ESCAPE) {
            if (diyalogYonetici.aktifMi()) return;
            if (kasaPanelAcik) {
                kasaPanelAcik = false;
                kasaGirilenKod.setLength(0);
            } else if (sifreIncelemede) {
                sifreIncelemede = false;
                incelenenEsya = null;
            } else if (panoAcik) {
                panoAcik = false;
            } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR) {
                oyunDurumu.setEkran(OyunDurumu.Ekran.ANA_MENU);
                repaint();
            } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN) {
                if (envanterAcik) envanterAcik = false;
                else duraklatildi = !duraklatildi;
            }
        }
        if (diyalogYonetici.aktifMi()
                && (tus == KeyEvent.VK_ENTER || tus == KeyEvent.VK_SPACE)) {
            String sahne = diyalogYonetici.getAktifSahne();
            if (diyalogYonetici.ilerlet()) diyalogTamamlandi(sahne);
            repaint();
            return;
        }
        if (kasaPanelAcik) return;
        if (oyunDurumu.getEkran() != OyunDurumu.Ekran.OYUN || duraklatildi
                || envanterAcik || panoAcik || sifreIncelemede || diyalogYonetici.aktifMi()) return;

        if (oyunDurumu.isWasdKontrol()) {
            if (tus == KeyEvent.VK_A) sol = true;
            if (tus == KeyEvent.VK_D) sag = true;
            if (tus == KeyEvent.VK_W) yukari = true;
            if (tus == KeyEvent.VK_S) asagi = true;
        } else {
            if (tus == KeyEvent.VK_LEFT) sol = true;
            if (tus == KeyEvent.VK_RIGHT) sag = true;
            if (tus == KeyEvent.VK_UP) yukari = true;
            if (tus == KeyEvent.VK_DOWN) asagi = true;
        }
        if (tus == KeyEvent.VK_G) binaEtkilesimi();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int tus = e.getKeyCode();
        if (tus == KeyEvent.VK_A || tus == KeyEvent.VK_LEFT) sol = false;
        if (tus == KeyEvent.VK_D || tus == KeyEvent.VK_RIGHT) sag = false;
        if (tus == KeyEvent.VK_W || tus == KeyEvent.VK_UP) yukari = false;
        if (tus == KeyEvent.VK_S || tus == KeyEvent.VK_DOWN) asagi = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.ISIM_GIRISI) {
            char c = e.getKeyChar();
            if (Character.isLetterOrDigit(c) && isimGirisi.length() < 5) isimGirisi.append(c);
            repaint();
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU) {
            if (hikayeAkisi.tamamlandiMi()) {
                if (cikisAlan.contains(x, y)) System.exit(0);
            } else if (baslaAlan.contains(x, y)) {
                if (oyunKaydiVar) oyunaDevamEt();
                else {
                    isimGirisi.setLength(0);
                    oyunDurumu.setEkran(OyunDurumu.Ekran.ISIM_GIRISI);
                }
            } else if (ayarlarAlan.contains(x, y)) {
                oyunDurumu.setEkran(OyunDurumu.Ekran.AYARLAR);
            } else if (cikisAlan.contains(x, y)) {
                System.exit(0);
            }
        } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR) {
            if (baslaAlan.contains(x, y)) {
                oyunaDevamEt();
            } else if (ayarlarAlan.contains(x, y)) {
                // Envanterdeki gibi ayni dugmeye yeniden tiklamak pencereyi kapatir.
                oyunDurumu.setEkran(OyunDurumu.Ekran.ANA_MENU);
            } else if (cikisAlan.contains(x, y)) {
                System.exit(0);
            } else if (muzikAcikAlan.contains(x, y)) {
                oyunDurumu.setMuzikAcik(true);
            } else if (muzikKapaliAlan.contains(x, y)) {
                oyunDurumu.setMuzikAcik(false);
            } else if (wasdAlan.contains(x, y)) {
                oyunDurumu.setWasdKontrol(true);
            } else if (oklarAlan.contains(x, y)) {
                oyunDurumu.setWasdKontrol(false);
            }
        } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN) {
            if (duraklatildi && menuDonAlan.contains(x, y)) {
                anaMenuyeDon();
            } else if (duraklatildi && devamAlan.contains(x, y)) {
                duraklatildi = false;
            } else if (kasaPanelAcik) {
                kasaPanelTikla(x, y);
            } else if (sifreIncelemede) {
                sifreIncelemede = false;
                incelenenEsya = null;
            } else if (panoAcik) {
                panoEsyaTikla(x, y);
            } else if (envanterAcik) {
                int slot = envanterSlotBul(x, y, 330, 245, 5, 3, 70, 75);
                if (slot >= 0 && slot < envanterEsya.size()) {
                    incelenenEsya = envanterEsya.get(slot);
                    sifreIncelemede = true;
                }
                if (cantaAlan.contains(x, y)) envanterAcik = false;
            } else if (cantaAlan.contains(x, y)) {
                envanterAcik = true;
                duraklatildi = false;
            } else if (oyunAyarAlan.contains(x, y)) {
                duraklatildi = !duraklatildi;
                envanterAcik = false;
            } else if (duraklatildi) {
                duraklatildi = false;
            }
        }
        requestFocusInWindow();
        repaint();
    }

    /**
     * Kasa arayuzu: dokuz rakam dugmesi ve uc haneli kod denetimi.
     */
    private void kasaPanelCiz(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 190));
        g.fillRect(0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK);
        pixelPanelCiz(g, 340, 125, 320, 500);
        pixelYazi(g, "OFIS KASASI", 425, 170, 22);
        pixelPanelCiz(g, 390, 190, 220, 48);
        pixelYazi(g, kasaGirilenKod.length() == 0 ? "_ _ _" : kodGorunumu(), 465, 221, 22);
        for (int rakam = 1; rakam <= 9; rakam++) {
            int col = (rakam - 1) % 3;
            int row = (rakam - 1) / 3;
            int x = 395 + col * 70;
            int y = 255 + row * 65;
            pixelPanelCiz(g, x, y, 58, 52);
            pixelYazi(g, Integer.toString(rakam), x + 23, y + 34, 20);
        }
        pixelPanelCiz(g, 390, 465, 105, 48);
        pixelYazi(g, "TEMİZLE", 405, 495, 13);
        pixelPanelCiz(g, 505, 465, 105, 48);
        pixelYazi(g, "AÇMAYI DENE", 510, 495, 11);
        if (!kasaMesaj.isEmpty()) pixelYazi(g, kasaMesaj, 370, 555, 13);
        pixelYazi(g, "ESC: kapat", 435, 590, 12);
    }

    private String kodGorunumu() {
        StringBuilder gorunum = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) gorunum.append(' ');
            gorunum.append(i < kasaGirilenKod.length() ? kasaGirilenKod.charAt(i) : '_');
        }
        return gorunum.toString();
    }

    private void kasaPanelTikla(int x, int y) {
        for (int rakam = 1; rakam <= 9; rakam++) {
            int col = (rakam - 1) % 3;
            int row = (rakam - 1) / 3;
            Rectangle tus = new Rectangle(395 + col * 70, 255 + row * 65, 58, 52);
            if (tus.contains(x, y)) {
                if (kasaGirilenKod.length() < 3) {
                    kasaGirilenKod.append(rakam);
                    kasaMesaj = "";
                } else {
                    kasaMesaj = "En fazla 3 rakam girebilirsin.";
                }
                return;
            }
        }
        if (new Rectangle(390, 465, 105, 48).contains(x, y)) {
            kasaGirilenKod.setLength(0);
            kasaMesaj = "Kod temizlendi.";
        } else if (new Rectangle(505, 465, 105, 48).contains(x, y)) {
            if (kasaGirilenKod.length() != 3) {
                kasaMesaj = "Lütfen 3 rakam gir.";
            } else if ("435".contentEquals(kasaGirilenKod)) {
                anahtarAlindi = true;
                esyaEkle(ESYA_ANAHTAR);
                hikayeAkisi.ilerle(HikayeAkisi.Asama.KASA_SIFRE, HikayeAkisi.Asama.KASA_ANAHTAR);
                hikayeAkisi.ilerle(HikayeAkisi.Asama.KASA_ANAHTAR, HikayeAkisi.Asama.DEPO);
                kasaPanelAcik = false;
                kasaGirilenKod.setLength(0);
                kasaMesaj = "Kasa açıldı. Anahtar envantere eklendi.";
            } else {
                kasaGirilenKod.setLength(0);
                kasaMesaj = "Şifre yanlış. Tekrar dene.";
            }
        }
    }

    private int envanterSlotBul(int x, int y, int basX, int basY,
                                int sutun, int satir, int aralikX, int aralikY) {
        for (int row = 0; row < satir; row++) {
            for (int col = 0; col < sutun; col++) {
                Rectangle alan = new Rectangle(basX + col * aralikX,
                        basY + row * aralikY, 58, 58);
                if (alan.contains(x, y)) return row * sutun + col;
            }
        }
        return -1;
    }

    private void panoEsyaTikla(int x, int y) {
        // Envanter sagda: secilen esya ilk bos pano yuvasina tasinir.
        int slot = envanterSlotBul(x, y, 625, 205, 4, 3, 78, 82);
        if (slot >= 0 && slot < envanterEsya.size()) {
            int bosYuva = -1;
            for (int i = 0; i < panoEsya.length; i++) {
                if (panoEsya[i] == null) {
                    bosYuva = i;
                    break;
                }
            }
            if (bosYuva >= 0) panoEsya[bosYuva] = envanterEsya.remove(slot);
            return;
        }
        // Panodaki gorunur 10 yuva tiklanarak envantere geri alinabilir.
        for (int i = 0; i < panoEsya.length; i++) {
            int col = i % 5, row = i / 5;
            Rectangle alan = new Rectangle(100 + col * 88, 240 + row * 130, 58, 58);
            if (alan.contains(x, y) && panoEsya[i] != null) {
                envanterEsya.add(panoEsya[i]);
                panoEsya[i] = null;
                return;
            }
        }
        if (x < 35 || x > 965 || y < 105 || y > 650) panoAcik = false;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        boolean menuEkrani = oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU
                || oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR;
        boolean bitisEkrani = hikayeAkisi.tamamlandiMi();
        baslaUzerinde = menuEkrani && !bitisEkrani && baslaAlan.contains(e.getPoint());
        ayarlarUzerinde = menuEkrani && !bitisEkrani && ayarlarAlan.contains(e.getPoint());
        cikisUzerinde = menuEkrani && cikisAlan.contains(e.getPoint());
        repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
        baslaUzerinde = false;
        ayarlarUzerinde = false;
        cikisUzerinde = false;
        repaint();

    }

    private void hedefBildirimiTetikle() {
        hedefBildirimMetni = siradakiHedefMetni();
        hedefBildirimSure = 300;
    }

    private String siradakiHedefMetni() {
        boolean kasabada = (aktifHarita == kasaba);
        return switch (hikayeAkisi.getAsama()) {
            case KOMSU_1 -> kasabada
                    ? "Mor Ev'e (Ev 1) git ve Komsu 1 ile konus"
                    : "Otobusle Kasaba'ya don -> Mor Ev (Ev 1)";
            case KOMSU_2 -> kasabada
                    ? "Mavi Ev'e (Ev 3) git ve Komsu 2 ile konus"
                    : "Otobusle Kasaba'ya don -> Mavi Ev (Ev 3)";
            case TAVSAN_SIPARIS, TEMIZLIKCI_ILK, TAVSAN_SORGU, TEMIZLIKCI_SON -> kasabada
                    ? "Kafe'ye git ve iceridekilerle konus"
                    : "Otobusle Kasaba'ya don -> Kafe";
            case KASIYER -> kasabada
                    ? "Market'e git ve Kasiyer ile konus"
                    : "Otobusle Kasaba'ya don -> Market";
            case POLIS -> kasabada
                    ? "Karakol'a git, delilleri panoya diz"
                    : "Otobusle Kasaba'ya don -> Karakol";
            case VROOM -> !kasabada
                    ? "Vroom Ofisi'ne git ve Kurt ile yuzles"
                    : "Otobusle Kasaba Disi'na git -> Vroom Ofisi";
            case TELSIZ -> "Telsizden polis destegi cagir";
            case DESTEK, KASA_SIFRE -> !kasabada
                    ? "Vroom Ofisi'ne don ve kasayi ac"
                    : "Otobusle Kasaba Disi'na git -> Vroom Ofisi";
            case KASA_ANAHTAR, DEPO, COCUKLARI_KURTAR -> !kasabada
                    ? "Kacakcilik Deposu'na gir ve cocuklari kurtar"
                    : "Otobusle Kasaba Disi'na git -> Depo";
            case TAMAMLANDI -> "Gorev tamamlandi! Iskeledeki gemiye git";
        };
    }
}
