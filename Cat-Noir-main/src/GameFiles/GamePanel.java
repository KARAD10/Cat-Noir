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

/** Ana menu, haritalar ve temel oyun dongusunu yonetir. */
public class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener {
    private static final int EKRAN_GENISLIK = 1000;
    private static final int EKRAN_YUKSEKLIK = 750;
    private static final int FPS_ARALIGI = 16;

    private final Gorseller gorseller = new Gorseller();
    private final OyunDurumu oyunDurumu = new OyunDurumu();
    private final Oyuncu oyuncu = new Oyuncu(950, 1450);

    private final Harita kasaba = new Harita("Kasaba", "kasaba.png");
    private final Harita kasabaDisi = new Harita("Kasaba Disi", "Kasabanindisi.png");
    private Harita aktifHarita = kasabaDisi;
    private IcMekan aktifIcMekan;
    private double disariDonusX;
    private double disariDonusY;

    private final Rectangle baslaAlan = new Rectangle(620, 330, 170, 70);
    private final Rectangle ayarlarAlan = new Rectangle(930, 18, 48, 48);
    private final Rectangle cikisAlan = new Rectangle(620, 425, 170, 65);

    private boolean baslaUzerinde;
    private boolean ayarlarUzerinde;
    private boolean cikisUzerinde;
    private boolean duraklatildi;
    private boolean envanterAcik;
    private int saatSayaci;
    private final Rectangle cantaAlan = new Rectangle(900, 14, 42, 42);
    private final Rectangle oyunAyarAlan = new Rectangle(950, 14, 42, 42);
    private boolean panoAcik;
    private boolean anahtarAlindi;
    private boolean sifreNotuAlindi;
    private boolean sifreIncelemede;
    private boolean kurtTutuklandi;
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

        // Kasaba haritasinin otobusu arka plan resminin icinde zaten var.
        // Bu nedenle ikinci kez cizmeden, mevcut otobusun uzerinde etkilesim alani kullanilir.
        kasaba.binaEkle(new Bina("Otobus", null, 1260, 1690, 230, 170,
                "Kasaba Disi", true, false));

        // KASABA DISI: Ofis ve depo kasabada degil, bu haritada bulunur.
        kasabaDisi.binaEkle(new Bina("Vroom Ofisi", "ofisBtn.png", 178, 114, 418, 657, "ofisHarita.png"));
        kasabaDisi.binaEkle(new Bina("Kacakcilik Deposu", "depobinasiBtn.png", 1275, 0, 675, 739, "depoHarita.png"));
        kasabaDisi.binaEkle(new Bina("Otobus", "otobusBtn.png", 1080, 850, 162, 122,
                "Kasaba", true, true));
        // Gemi gorunur, fakat final tamamlanana kadar etkilesime kapali kalir.
        kasabaDisi.binaEkle(new Bina("Gemi", "gemiBtn.png", 1260, 1430, 600, 500,
                null, false, true));

        // KASABA: Binalarin yalnizca fiziksel govdeleri engeldir.
        // Kapi onleri bilerek acik birakildi.
        kasaba.engelEkle(new Rectangle(205, 23, 361, 390));
        kasaba.engelEkle(new Rectangle(410, 602, 328, 350));
        kasaba.engelEkle(new Rectangle(410, 952, 105, 71));
        kasaba.engelEkle(new Rectangle(632, 952, 106, 71));
        kasaba.engelEkle(new Rectangle(160, 900, 318, 335));
        kasaba.engelEkle(new Rectangle(125, 1414, 675, 395));
        kasaba.engelEkle(new Rectangle(125, 1809, 245, 84));
        kasaba.engelEkle(new Rectangle(550, 1809, 250, 84));
        kasaba.engelEkle(new Rectangle(1573, 205, 282, 285));
        kasaba.engelEkle(new Rectangle(1311, 844, 503, 285));
        // Kafe ve evlerin alt cephelerinde kapinin iki yanindaki duvarlar.
        kasaba.engelEkle(new Rectangle(1311, 1129, 205, 73));
        kasaba.engelEkle(new Rectangle(1690, 1129, 124, 73));
        kasaba.engelEkle(new Rectangle(160, 1235, 92, 75));
        kasaba.engelEkle(new Rectangle(385, 1235, 93, 75));
        // Kasaba haritasinin icindeki otobus ve durak.
        kasaba.engelEkle(new Rectangle(1360, 1765, 175, 88));
        kasaba.engelEkle(new Rectangle(1390, 1515, 125, 95));

        // Kasaba agaclari: engeller agac tacina degil, govdeye yerlestirildi.
        kasaba.engelEkle(new Rectangle(730, 310, 42, 78));
        kasaba.engelEkle(new Rectangle(990, 330, 42, 78));
        kasaba.engelEkle(new Rectangle(1110, 535, 42, 80));
        kasaba.engelEkle(new Rectangle(95, 690, 42, 80));
        kasaba.engelEkle(new Rectangle(1870, 1190, 45, 85));
        kasaba.engelEkle(new Rectangle(130, 1320, 42, 80));
        kasaba.engelEkle(new Rectangle(690, 1370, 42, 80));
        kasaba.engelEkle(new Rectangle(1370, 1400, 42, 80));
        kasaba.engelEkle(new Rectangle(1880, 1470, 42, 80));
        kasaba.engelEkle(new Rectangle(1830, 70, 42, 75));

        // KASABA DISI: Ofis, depo ve otobus fiziksel olarak gecilemez.
        kasabaDisi.engelEkle(new Rectangle(178, 114, 418, 575));
        kasabaDisi.engelEkle(new Rectangle(178, 689, 112, 82));
        kasabaDisi.engelEkle(new Rectangle(500, 689, 96, 82));
        kasabaDisi.engelEkle(new Rectangle(1275, 0, 675, 660));
        kasabaDisi.engelEkle(new Rectangle(1275, 660, 250, 79));
        kasabaDisi.engelEkle(new Rectangle(1780, 660, 170, 79));
        kasabaDisi.engelEkle(new Rectangle(1080, 850, 162, 105));
        // Kasaba disindaki durak, harita zeminine gomulu degil; yeri arka planla eslesir.
        kasabaDisi.engelEkle(new Rectangle(820, 690, 145, 100));
        // Iskeledeki tahta yurumeye acik. Su siniri iskele kenarlarina dogru daraltildi.
        kasabaDisi.engelEkle(new Rectangle(0, 1350, 735, 650));
        kasabaDisi.engelEkle(new Rectangle(1120, 1350, 880, 650));
        kasabaDisi.engelEkle(new Rectangle(735, 1770, 385, 230));

        // Kasaba disindaki agac govdeleri; koordinatlar 2000x2000 haritaya gore.
        kasabaDisi.engelEkle(new Rectangle(90, 95, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(500, 95, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(735, 210, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(1015, 80, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(1360, 180, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(1920, 90, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(90, 480, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(845, 390, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(1390, 1170, 42, 82));
        kasabaDisi.engelEkle(new Rectangle(1880, 1190, 42, 82));

    }

    /** PNG arsivinde hazir bulunan alti ic mekani oyuna baglar. */
    private void icMekanlariHazirla() {
        icMekanlar[0] = new IcMekan("Kafe", "kafeHarita.png", 912, 785,
                415, 600, new Rectangle(380, 735, 155, 50));
        icMekanlar[1] = new IcMekan("Kayip Cocugun Evi", "cocugunevHarita.png", 1040, 789,
                470, 600, new Rectangle(430, 735, 180, 50));
        icMekanlar[2] = new IcMekan("Polis Merkezi", "polisHarita.png", 500, 500,
                210, 300, new Rectangle(195, 430, 115, 65));
        icMekanlar[3] = new IcMekan("Supermarket", "marketHarita.png", 765, 766,
                340, 580, new Rectangle(320, 710, 130, 55));
        icMekanlar[4] = new IcMekan("Vroom Ofisi", "ofisHarita.png", 450, 500,
                185, 340, new Rectangle(165, 452, 120, 48));
        icMekanlar[5] = new IcMekan("DEPO", "depoHarita.png", 590, 586,
                255, 400, new Rectangle(0, 520, 92, 66));

        // POLIS MERKEZI: pano ve iki gorevli, kullanicinin isaretledigi yerlere yerlestirildi.
        icMekanlar[2].dekorEkle("polis2Btn.png", 285, 115, 90, 167);
        icMekanlar[2].dekorEkle("polis1Btn.png", 390, 105, 97, 156);
        icMekanlar[2].engelEkle(new Rectangle(35, 160, 45, 95));
        icMekanlar[2].engelEkle(new Rectangle(275, 105, 125, 95));
        icMekanlar[2].engelEkle(new Rectangle(245, 205, 190, 65));

        // KAFE: temizlik gorevlisi sol tarafta, tavsan sag servis tezgahinda.
        icMekanlar[0].dekorEkle("temizlikciBtn.png", 55, 405, 68, 146);
        icMekanlar[0].dekorEkle("tavsanBtn.png", 735, 390, 77, 143);
        icMekanlar[0].engelEkle(new Rectangle(95, 145, 125, 100));
        icMekanlar[0].engelEkle(new Rectangle(280, 115, 115, 95));
        icMekanlar[0].engelEkle(new Rectangle(425, 225, 120, 100));
        icMekanlar[0].engelEkle(new Rectangle(95, 330, 125, 100));
        icMekanlar[0].engelEkle(new Rectangle(285, 450, 125, 95));
        icMekanlar[0].engelEkle(new Rectangle(560, 145, 145, 500));
        icMekanlar[0].engelEkle(new Rectangle(705, 110, 195, 610));

        // MARKET: kasiyer sag alt kasa bolgesinde durur; raflar gecis koridorlarini kapatmaz.
        icMekanlar[3].dekorEkle("kasiyerBtn.png", 675, 560, 66, 143);
        icMekanlar[3].engelEkle(new Rectangle(165, 365, 165, 92));
        icMekanlar[3].engelEkle(new Rectangle(455, 365, 175, 92));
        icMekanlar[3].engelEkle(new Rectangle(165, 565, 165, 92));
        icMekanlar[3].engelEkle(new Rectangle(455, 565, 175, 92));
        icMekanlar[3].engelEkle(new Rectangle(120, 150, 470, 100));

        // DEPO: dort cocuk, ustteki uc hucreye dagitildi; orta hucrede iki cocuk var.
        icMekanlar[5].dekorEkle("cocuk1.png", 45, 125, 48, 80);
        icMekanlar[5].dekorEkle("cocuk2.png", 225, 125, 49, 75);
        icMekanlar[5].dekorEkle("cocuk3.png", 290, 125, 43, 77);
        icMekanlar[5].dekorEkle("cocuk4.png", 455, 125, 44, 78);
        icMekanlar[5].engelEkle(new Rectangle(12, 20, 566, 255));
        // Alt siradaki uc sandik engel; sol alt cikis kapisi acik kalir.
        icMekanlar[5].engelEkle(new Rectangle(205, 515, 100, 71));
        icMekanlar[5].engelEkle(new Rectangle(330, 515, 100, 71));
        icMekanlar[5].engelEkle(new Rectangle(455, 515, 100, 71));
        icMekanlar[5].engelEkle(new Rectangle(15, 390, 50, 80));

        // VROOM OFISI: kurt karakteri kasa tarafinda, sifre notu duvar panosunda.
        icMekanlar[4].dekorEkle("kurtBtn.png", 18, 150, 104, 186);
        icMekanlar[4].dekorEkle("kasasifre.png", 135, 95, 56, 49);
        icMekanlar[4].engelEkle(new Rectangle(5, 150, 95, 85));
        // Masanin ust duvari kisaltildi; kasa ve sifre notuna yanlardan ulasilabilir.
        icMekanlar[4].engelEkle(new Rectangle(120, 205, 275, 125));

        // Kayip cocugun evi: duvar ve buyuk mobilyalar icin temel gecis engelleri.
        icMekanlar[1].engelEkle(new Rectangle(15, 95, 130, 110));
        icMekanlar[1].engelEkle(new Rectangle(250, 90, 165, 115));
        icMekanlar[1].engelEkle(new Rectangle(540, 90, 180, 115));
        icMekanlar[1].engelEkle(new Rectangle(760, 95, 250, 115));
        icMekanlar[1].engelEkle(new Rectangle(180, 300, 220, 90));
        icMekanlar[1].engelEkle(new Rectangle(550, 330, 250, 100));
        icMekanlar[1].engelEkle(new Rectangle(15, 610, 200, 120));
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
    }

    private void oyunDongusu() {
        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN
                && !duraklatildi && !envanterAcik) {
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
                if (yakinGiris != null && yakinGiris.getHedefHarita() != null) {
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

            saatSayaci++;
            if (saatSayaci >= 60) {
                oyunDurumu.dakikaIlerle();
                saatSayaci = 0;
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

        g.setColor(new Color(35, 24, 18, 220));
        g.setFont(new Font("Serif", Font.BOLD, 64));
        g.drawString("CAT NOIR", 560, 190);
        Image kedi = gorseller.yukle("girissayfasikedimaskot.png");
        if (kedi != null) g.drawImage(kedi, 250, 285, 285, 253, null);
        butonCiz(g, "baslaBtn.png", baslaAlan, baslaUzerinde);
        butonCiz(g, "ayarlarBtn.png", ayarlarAlan, ayarlarUzerinde);
        butonCiz(g, "cikisBtn.png", cikisAlan, cikisUzerinde);
    }

    private void ayarlarCiz(Graphics2D g) {
        anaMenuArkaPlan(g);
        menuPaneli(g, "AYARLAR");
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.drawString("Muzik", 390, 330);
        secenekCiz(g, 600, 320, oyunDurumu.isMuzikAcik(), "Acik");
        secenekCiz(g, 720, 320, !oyunDurumu.isMuzikAcik(), "Kapali");
        g.drawString("Kontroller", 390, 410);
        secenekCiz(g, 600, 400, oyunDurumu.isWasdKontrol(), "WASD");
        secenekCiz(g, 720, 400, !oyunDurumu.isWasdKontrol(), "Oklar");
        g.drawString("Geri donmek icin ESC tusuna bas.", 390, 520);
    }

    private void anaMenuArkaPlan(Graphics2D g) {
        Image arkaPlan = gorseller.yukle("girissayfabg.png");
        if (arkaPlan != null) g.drawImage(arkaPlan, 0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK, null);
        menuPaneli(g, "");
    }

    private void menuPaneli(Graphics2D g, String baslik) {
        g.setColor(new Color(20, 20, 24, 225));
        g.fillRoundRect(300, 210, 600, 390, 24, 24);
        g.setColor(new Color(210, 180, 120));
        g.setStroke(new BasicStroke(4));
        g.drawRoundRect(300, 210, 600, 390, 24, 24);
        g.setFont(new Font("Serif", Font.BOLD, 42));
        g.drawString(baslik, 390, 275);
    }

    private void secenekCiz(Graphics2D g, int x, int y, boolean secili, String yazi) {
        g.setColor(secili ? new Color(220, 175, 75) : Color.WHITE);
        g.drawOval(x, y, 22, 22);
        if (secili) g.fillOval(x + 5, y + 5, 12, 12);
        g.drawString(yazi, x + 32, y + 20);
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
            bolum = aktifHarita == kasabaDisi ? "KASABA DISI" : "KASABA";
        } else {
            int ofsetX = aktifIcMekan.getOfsetX(EKRAN_GENISLIK);
            int ofsetY = aktifIcMekan.getOfsetY(EKRAN_YUKSEKLIK);
            dunya.translate(ofsetX, ofsetY);
            aktifIcMekan.ciz(dunya, gorseller);
            oyuncu.ciz(dunya, gorseller);
            bolum = aktifIcMekan.getAd().toUpperCase();
        }
        dunya.dispose();

        String saat = String.format("%02d:%02d", oyunDurumu.getDakika() / 60,
                oyunDurumu.getDakika() % 60);
        pixelPanelCiz(g, 14, 14, 430, 48);
        pixelYazi(g, bolum + "  |  GUN " + oyunDurumu.getGun() + "  |  " + saat,
                27, 44, 17);

        // Sag ustte sabit envanter ve ayarlar simgeleri.
        Image canta = gorseller.yukle("cantaBtn.png");
        if (canta != null) g.drawImage(canta, cantaAlan.x, cantaAlan.y, cantaAlan.width, cantaAlan.height, null);
        Image ayar = gorseller.yukle("ayarlarBtn.png");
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
            pixelYazi(g, "DURAKLATILDI", 390, 300, 26);
            pixelYazi(g, "Devam etmek icin ESC", 365, 370, 17);
            pixelYazi(g, "Oyundan cikmak icin pencereyi kapat", 325, 410, 13);
        }
        if (panoAcik) {
            panoVeEnvanterCiz(g);
        } else if (envanterAcik) {
            envanterCiz(g);
        }
        if (sifreIncelemede) sifreGoruntuleCiz(g);
        if (!panoAcik && !envanterAcik && !duraklatildi && etkilesimMumkunMu()) {
            pixelPanelCiz(g, 365, 675, 270, 42);
            pixelYazi(g, "G ile etkilesime gec", 405, 702, 15);
        }
    }

    /** Keskin koseli, piksel oyun arayuzune uygun bej panel. */
    private void pixelPanelCiz(Graphics2D g, int x, int y, int w, int h) {
        int[] xs = {x + 5, x + w - 5, x + w, x + w, x + w - 5, x + 5, x, x};
        int[] ys = {y, y, y + 5, y + h - 5, y + h, y + h, y + h - 5, y + 5};
        g.setColor(new Color(49, 34, 27));
        g.fillPolygon(xs, ys, 8);
        for (int i = 0; i < 8; i++) { xs[i] -= 3; ys[i] -= 3; }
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

    /** Pano ve envanter ayni pencerede; esyalar iki taraf arasinda tasinabilir. */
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
        Image sifre = gorseller.yukle(ESYA_SIFRE);
        if (sifre != null) {
            int w = sifre.getWidth(null) * 3 / 2;
            int h = sifre.getHeight(null) * 3 / 2;
            pixelPanelCiz(g, (EKRAN_GENISLIK - w - 36) / 2,
                    (EKRAN_YUKSEKLIK - h - 80) / 2, w + 36, h + 80);
            g.drawImage(sifre, (EKRAN_GENISLIK - w) / 2,
                    (EKRAN_YUKSEKLIK - h) / 2 - 8, w, h, null);
            pixelYazi(g, "ESC: kapat", 445, (EKRAN_YUKSEKLIK + h) / 2 + 22, 14);
        }
    }

    private boolean etkilesimMumkunMu() {
        if (aktifIcMekan == null) return yakinBina != null;
        Rectangle oyuncuAlani = oyuncu.sinirKutusu();
        if ("Polis Merkezi".equals(aktifIcMekan.getAd())) {
            return new Rectangle(95, 65, 115, 100).intersects(oyuncuAlani);
        }
        if ("Vroom Ofisi".equals(aktifIcMekan.getAd())) {
            return (!sifreNotuAlindi && new Rectangle(110, 65, 115, 125).intersects(oyuncuAlani))
                    || (!kurtTutuklandi && new Rectangle(0, 145, 125, 190).intersects(oyuncuAlani));
        }
        return false;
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

    private void yeniOyunBaslat() {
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
        kurtTutuklandi = false;
        icMekanlar[4].dekorEkle("kurtBtn.png", 18, 150, 104, 186);
        icMekanlar[4].dekorEkle("kasasifre.png", 135, 95, 56, 49);
        icMekanlar[4].engelEkle(new Rectangle(5, 150, 95, 85));
        envanterEsya.clear();
        for (int i = 0; i < panoEsya.length; i++) panoEsya[i] = null;
        oyunDurumu.setEkran(OyunDurumu.Ekran.OYUN);
        requestFocusInWindow();
    }

    /** G tusu yalnizca otobus gibi harita nesneleri icin kullanilir. */
    private void binaEtkilesimi() {
        if (aktifIcMekan != null) {
            icMekanEtkilesimi();
            return;
        }
        if (yakinBina == null) return;

        if ("Otobus".equals(yakinBina.getAd())) {
            if (aktifHarita == kasabaDisi) {
                aktifHarita = kasaba;
                oyuncu.setKonum(1300, 1690);
            } else {
                aktifHarita = kasabaDisi;
                oyuncu.setKonum(1130, 1000);
            }
            yakinBina = null;
            yakinGiris = null;
            kapiGecisKilitli = false;
            kamerayiGuncelle();
        }
    }


    /** Ic mekanlarda G tusuyla kullanilabilen pano ve ofis esyalari. */
    private void icMekanEtkilesimi() {
        Rectangle oyuncuAlani = oyuncu.sinirKutusu();
        if ("Polis Merkezi".equals(aktifIcMekan.getAd())
                && new Rectangle(95, 65, 115, 100).intersects(oyuncuAlani)) {
            panoAcik = !panoAcik;
            envanterAcik = false;
        } else if ("Vroom Ofisi".equals(aktifIcMekan.getAd())) {
            if (!sifreNotuAlindi && new Rectangle(110, 65, 115, 125).intersects(oyuncuAlani)) {
                sifreNotuAlindi = true;
                icMekanlar[4].dekorGizle("kasasifre.png");
                envanterEsya.add(ESYA_SIFRE);
            } else if (!kurtTutuklandi && new Rectangle(0, 145, 125, 190).intersects(oyuncuAlani)
                    && !anahtarAlindi) {
                anahtarAlindi = true;
                envanterEsya.add(ESYA_ANAHTAR);
            }
        }
    }

    /** Hikaye akisi kurdu tutukladiginda bu metot cagrilir; kurt dekoru kaldirilir. */
    public void kurtTutuklandi() {
        kurtTutuklandi = true;
        icMekanlar[4].dekorGizle("kurtBtn.png");
        icMekanlar[4].engelKaldir(new Rectangle(5, 150, 95, 85));
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int tus = e.getKeyCode();
        if (tus == KeyEvent.VK_ESCAPE) {
            if (sifreIncelemede) {
                sifreIncelemede = false;
            } else if (panoAcik) {
                panoAcik = false;
            } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR) {
                oyunDurumu.setEkran(OyunDurumu.Ekran.ANA_MENU);
            } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN) {
                if (envanterAcik) envanterAcik = false;
                else duraklatildi = !duraklatildi;
            }
        }
        if (oyunDurumu.getEkran() != OyunDurumu.Ekran.OYUN || duraklatildi
                || envanterAcik || panoAcik || sifreIncelemede) return;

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

    @Override public void keyTyped(KeyEvent e) { }

    @Override
    public void mouseClicked(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU) {
            if (baslaAlan.contains(x, y)) {
                yeniOyunBaslat();
            } else if (ayarlarAlan.contains(x, y)) {
                oyunDurumu.setEkran(OyunDurumu.Ekran.AYARLAR);
            } else if (cikisAlan.contains(x, y)) {
                System.exit(0);
            }
        } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR) {
            if (y >= 305 && y <= 355 && x >= 580 && x <= 700) oyunDurumu.setMuzikAcik(true);
            if (y >= 305 && y <= 355 && x >= 700 && x <= 820) oyunDurumu.setMuzikAcik(false);
            if (y >= 385 && y <= 435 && x >= 580 && x <= 700) oyunDurumu.setWasdKontrol(true);
            if (y >= 385 && y <= 435 && x >= 700 && x <= 820) oyunDurumu.setWasdKontrol(false);
        } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN) {
            if (sifreIncelemede) {
                sifreIncelemede = false;
            } else if (panoAcik) {
                panoEsyaTikla(x, y);
            } else if (envanterAcik) {
                int slot = envanterSlotBul(x, y, 330, 245, 5, 3, 70, 75);
                if (slot >= 0 && slot < envanterEsya.size()
                        && ESYA_SIFRE.equals(envanterEsya.get(slot))) {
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
                if (panoEsya[i] == null) { bosYuva = i; break; }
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
        baslaUzerinde = oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU && baslaAlan.contains(e.getPoint());
        ayarlarUzerinde = oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU && ayarlarAlan.contains(e.getPoint());
        cikisUzerinde = oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU && cikisAlan.contains(e.getPoint());
        repaint();
    }

    @Override public void mouseDragged(MouseEvent e) { }
    @Override public void mousePressed(MouseEvent e) { }
    @Override public void mouseReleased(MouseEvent e) { }
    @Override public void mouseEntered(MouseEvent e) { }

    @Override
    public void mouseExited(MouseEvent e) {
        baslaUzerinde = false;
        ayarlarUzerinde = false;
        cikisUzerinde = false;
        repaint();
    }
}
