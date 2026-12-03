package GameFiles;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.AffineTransform;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Oyunun ekrani, ana menu ve temel dunya dongusu. */
public class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener {
    private static final int EKRAN_GENISLIK = 1000;
    private static final int EKRAN_YUKSEKLIK = 750;
    private static final int FPS_ARALIGI = 16;

    private final Gorseller gorseller = new Gorseller();
    private final OyunDurumu oyunDurumu = new OyunDurumu();
    private final Oyuncu oyuncu = new Oyuncu(900, 1050);
    private final Harita kasaba = new Harita("Kasaba", "kasaba.png");
    private final Harita kasabaDisi = new Harita("Kasaba Disi", "Kasabanindisi.png");

    private Rectangle baslaAlan = new Rectangle(620, 330, 170, 70);
    private Rectangle ayarlarAlan = new Rectangle(930, 18, 48, 48);
    private Rectangle cikisAlan = new Rectangle(620, 425, 170, 65);
    private Rectangle devamAlan = new Rectangle(360, 350, 280, 65);
    private Rectangle yeniOyunAlan = new Rectangle(360, 430, 280, 65);
    private boolean baslaUzerinde;
    private boolean ayarlarUzerinde;
    private boolean cikisUzerinde;
    private boolean dunyaEkrani;
    private boolean duraklatildi;
    private boolean etkiMesajiGoster;
    private String etkiMesaji = "";
    private Bina yakinBina;
    private Harita aktifHarita = kasaba;
    private int kameraX;
    private int kameraY;
    private boolean sol, sag, yukari, asagi;

    public GamePanel() {
        setPreferredSize(new Dimension(EKRAN_GENISLIK, EKRAN_YUKSEKLIK));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        binalariHazirla();
        new Timer(FPS_ARALIGI, e -> oyunDongusu()).start();
    }

    private void binalariHazirla() {
        kasaba.binaEkle(new Bina("Kafe", "kafebinasi.png", 1260, 820, 330, 235, "kafeHarita.png"));
        kasaba.binaEkle(new Bina("Market", "marketbinasiBtn.png", 1580, 60, 190, 235, "marketHarita.png"));
        kasaba.binaEkle(new Bina("Karakol", "polisbinasiBtn.png", 120, 1370, 450, 320, "polisHarita.png"));
        kasaba.binaEkle(new Bina("Ev 1", "ev1Btn.png", 170, 60, 220, 285, null));
        kasaba.binaEkle(new Bina("Ev 3", "ev3Btn.png", 160, 850, 240, 310, null));
        kasaba.binaEkle(new Bina("Vroom Ofisi", "ofisBtn.png", 1600, 1320, 250, 395, "ofisHarita.png"));
        kasaba.binaEkle(new Bina("Depo", "depobinasiBtn.png", 1450, 1550, 300, 330, "depoHarita.png"));
    }

    private void oyunDongusu() {
        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN && !duraklatildi && !dunyaEkrani) {
            int dx = (sag ? 1 : 0) - (sol ? 1 : 0);
            int dy = (asagi ? 1 : 0) - (yukari ? 1 : 0);
            oyuncu.hareketEt(dx, dy, Harita.GENISLIK, Harita.YUKSEKLIK);
            yakinBina = aktifHarita == kasaba ? kasaba.yakinBinaBul(oyuncu) : null;
            kamerayiGuncelle();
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
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU) anaMenuCiz(g);
        else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR) ayarlarCiz(g);
        else oyunEkraniCiz(g);
        g.dispose();
    }

    private void anaMenuCiz(Graphics2D g) {
        Image arkaPlan = gorseller.yukle("girissayfabg.png");
        if (arkaPlan != null) g.drawImage(arkaPlan, 0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK, null);
        else { g.setColor(new Color(35, 55, 42)); g.fillRect(0, 0, getWidth(), getHeight()); }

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
        dunya.translate(-kameraX, -kameraY);
        aktifHarita.ciz(dunya, gorseller);
        if (aktifHarita == kasaba) {
            int kediEkranX = (int) oyuncu.getX();
            int kediEkranY = (int) oyuncu.getY();
            oyuncu.ciz(dunya, gorseller, kediEkranX, kediEkranY);
        }
        dunya.dispose();

        g.setColor(new Color(0, 0, 0, 155));
        g.fillRoundRect(15, 15, 230, 42, 12, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString(aktifHarita.getAd() + " | Gun " + oyunDurumu.getGun(), 28, 43);

        if (yakinBina != null) {
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRoundRect(300, 650, 400, 55, 12, 12);
            g.setColor(Color.WHITE);
            g.drawString(yakinBina.getAd() + " - G tusuna basarak etkilesime gir", 320, 684);
        }
        if (duraklatildi) {
            menuPaneli(g, "DURAKLATILDI");
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 24));
            g.drawString("Devam etmek icin ESC", 430, 390);
        }
        if (etkiMesajiGoster) {
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRoundRect(300, 590, 400, 48, 12, 12);
            g.setColor(Color.WHITE);
            g.drawString(etkiMesaji, 320, 620);
        }
    }

    private void butonCiz(Graphics2D g, String dosya, Rectangle alan, boolean uzerinde) {
        Image resim = gorseller.yukle(dosya);
        if (resim == null) return;
        double olcek = uzerinde ? 1.12 : 1.0;
        int w = (int) (alan.width * olcek);
        int h = (int) (alan.height * olcek);
        g.drawImage(resim, alan.x - (w - alan.width) / 2, alan.y - (h - alan.height) / 2, w, h, null);
    }

    private void yeniOyunBaslat() {
        aktifHarita = kasaba;
        oyuncu.setKonum(900, 1050);
        kameraX = 500;
        kameraY = 675;
        dunyaEkrani = false;
        duraklatildi = false;
        oyunDurumu.setEkran(OyunDurumu.Ekran.OYUN);
    }

    private void binaEtkilesimi() {
        if (yakinBina == null) return;
        if (yakinBina.getHedefHarita() != null) {
            etkiMesaji = yakinBina.getAd() + " haritasi sonraki asamada eklenecek.";
        } else {
            etkiMesaji = yakinBina.getAd() + " henuz acilamiyor.";
        }
        etkiMesajiGoster = true;
    }

    @Override public void keyPressed(KeyEvent e) {
        int tus = e.getKeyCode();
        if (tus == KeyEvent.VK_ESCAPE) {
            if (oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR) oyunDurumu.setEkran(OyunDurumu.Ekran.ANA_MENU);
            else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN) duraklatildi = !duraklatildi;
        }
        if (oyunDurumu.getEkran() != OyunDurumu.Ekran.OYUN || duraklatildi) return;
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
    @Override public void keyReleased(KeyEvent e) {
        int tus = e.getKeyCode();
        if (tus == KeyEvent.VK_A || tus == KeyEvent.VK_LEFT) sol = false;
        if (tus == KeyEvent.VK_D || tus == KeyEvent.VK_RIGHT) sag = false;
        if (tus == KeyEvent.VK_W || tus == KeyEvent.VK_UP) yukari = false;
        if (tus == KeyEvent.VK_S || tus == KeyEvent.VK_DOWN) asagi = false;
    }
    @Override public void keyTyped(KeyEvent e) { }

    @Override public void mouseClicked(MouseEvent e) {
        int x = e.getX(), y = e.getY();
        if (oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU) {
            if (baslaAlan.contains(x, y)) {
                oyunDurumu.setEkran(OyunDurumu.Ekran.OYUN);
                yeniOyunBaslat();
            } else if (ayarlarAlan.contains(x, y)) oyunDurumu.setEkran(OyunDurumu.Ekran.AYARLAR);
            else if (cikisAlan.contains(x, y)) System.exit(0);
        } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.AYARLAR) {
            if (y >= 305 && y <= 355 && x >= 580 && x <= 700) oyunDurumu.setMuzikAcik(true);
            if (y >= 305 && y <= 355 && x >= 700 && x <= 820) oyunDurumu.setMuzikAcik(false);
            if (y >= 385 && y <= 435 && x >= 580 && x <= 700) oyunDurumu.setWasdKontrol(true);
            if (y >= 385 && y <= 435 && x >= 700 && x <= 820) oyunDurumu.setWasdKontrol(false);
        } else if (oyunDurumu.getEkran() == OyunDurumu.Ekran.OYUN && duraklatildi) {
            duraklatildi = false;
        }
        requestFocusInWindow();
        repaint();
    }
    @Override public void mouseMoved(MouseEvent e) {
        baslaUzerinde = oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU && baslaAlan.contains(e.getPoint());
        ayarlarUzerinde = oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU && ayarlarAlan.contains(e.getPoint());
        cikisUzerinde = oyunDurumu.getEkran() == OyunDurumu.Ekran.ANA_MENU && cikisAlan.contains(e.getPoint());
        repaint();
    }
    @Override public void mouseDragged(MouseEvent e) { }
    @Override public void mousePressed(MouseEvent e) { }
    @Override public void mouseReleased(MouseEvent e) { }
    @Override public void mouseEntered(MouseEvent e) { }
    @Override public void mouseExited(MouseEvent e) { baslaUzerinde = false; ayarlarUzerinde = false; cikisUzerinde = false; repaint(); }
}
