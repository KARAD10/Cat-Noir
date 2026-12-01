import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.File;
import javax.imageio.ImageIO;

public class GamePanel extends JPanel implements ActionListener {

    static final int W = 800, H = 600;
    static final int HIZ = 3;
    static final int TICK_PER_DAKIKA = 40;   // oyun içi 1 dakika kaç tick sürer
    static final int ESIK = 3;               // bu kadar eksik delilde çocuk kaybedilir
    static final int GUN_SAYISI = 4;
    static final int GUN_SONU_DAKIKA = 27 * 60; // 03:00

    static final int GEZIN = 0, DIYALOG = 1, PANO = 2, UYU_SOR = 3, OZET = 4, SON = 5, ENVANTER = 6;
    int durum = OZET;

    Timer timer = new Timer(16, this);
    boolean yukari, asagi, sol, sag;

    Rectangle oyuncu = new Rectangle(380, 340, 32, 32);
    ArrayList<Oda> odalar = new ArrayList<>();
    int suankiOda = 0;

    ArrayList<Delil> delilListesi = new ArrayList<>();
    ArrayList<Integer> envanter = new ArrayList<>();
    int[] pano = new int[6];   // 0 = boş kutu, aksi halde delil id
    int panoSlot = 0, panoSecim = 0;

    int gun = 1, dakika = 6 * 60, tick = 0, kayipCocuk = 0;
    boolean anahtar = false;
    String mesaj = "Gün 1, saat 06:00.\nKasabada yine bir çocuk kayboldu. Kafeye, eve ve süpermarkete bakmak iyi bir başlangıç olur.";
    Nesne aktifNesne = null;

    Image idleResim, yuruResim1, yuruResim2;
    HashMap<Integer, Image> delilResimleri = new HashMap<>();
    HashMap<Integer, String> delilNotlari = new HashMap<>();
    boolean yuruyor = false, sagaBakiyor = true;
    int animSayac = 0;
    int envanterSecim = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(W, H));
        setFocusable(true);
        delilleriKur();
        odalariKur();
        resimleriYukle();

        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { tusBasildi(e.getKeyCode()); }
            public void keyReleased(KeyEvent e) { tusBirakildi(e.getKeyCode()); }
        });
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { tiklandi(e.getPoint()); }
        });
        timer.start();
    }












    // Veri

    void delilleriKur() {
        // Delil(id, ad, gün, panodaki doğru kutu)  -1 = masum delil
        delilListesi.add(new Delil(1, "Komşunun tanıklığı", 2, -1));
        delilListesi.add(new Delil(2, "Market kaydı A", 3, 5));
        delilListesi.add(new Delil(3, "Market kaydı B", 3, -1));
        delilListesi.add(new Delil(4, "Çocuğun çizimi", 1, 2));
        delilListesi.add(new Delil(5, "Garsonun hikayesi", 1, 0));
        delilListesi.add(new Delil(6, "Baba bilgisi 1", 2, 3));
        delilListesi.add(new Delil(7, "Baba bilgisi 2", 2, 4));
        delilListesi.add(new Delil(8, "Barista notları", 1, 1));
    }

    void odalariKur() {
        Oda emniyet = new Oda("Emniyet Müdürlüğü", new Color(200, 205, 215));
        emniyet.nesneler.add(new Nesne("Delil panosu", 80, 60, 140, 90, new Color(150, 110, 70), "").tur("PANO"));
        emniyet.nesneler.add(new Nesne("Çalışma masası", 330, 240, 140, 70, new Color(120, 80, 50), "").tur("MASA"));
        emniyet.nesneler.add(new Nesne("Kangal komiser", 620, 80, 40, 60, new Color(190, 160, 90),
                "Kangal komiser: Bugün de yeni bir ihbar geldi. Topladıklarını panoya sırayla yerleştirmeyi unutma."));
        emniyet.kapilar.add(new Kapi("Kafe", 60, 1, 84, 1, false));
        emniyet.kapilar.add(new Kapi("Ev", 190, 2, 214, 1, false));
        emniyet.kapilar.add(new Kapi("Market", 320, 3, 344, 1, false));
        emniyet.kapilar.add(new Kapi("Ofis", 450, 4, 474, 4, false));
        emniyet.kapilar.add(new Kapi("Depo", 580, 5, 604, 4, true));

        Oda kafe = new Oda("Kafe", new Color(235, 215, 185));
        kafe.nesneler.add(new Nesne("Barista tavşan", 500, 100, 50, 60, new Color(245, 245, 245),
                "Tavşan sürekli saate bakıyor. Gelen ebeveynlere fazla güleryüzlü davranıyor.").delil(8));
        kafe.nesneler.add(new Nesne("Garson", 200, 200, 40, 60, new Color(120, 160, 200),
                "Garson: Dün bir çocuk masada tek başına kaldı. Ebeveynleri tuvaletteydi. Döndüklerinde yoktu.").delil(5));
        kafe.nesneler.add(new Nesne("Şüpheli adam", 600, 300, 40, 60, new Color(60, 60, 60),
                "Adam telefonuna bakıyor ve sana cevap vermiyor."));
        kafe.kapilar.add(new Kapi("Emniyet", 360, 0, 84, 1, false));

        Oda ev = new Oda("Kayıp çocuğun evi", new Color(220, 200, 210));
        ev.nesneler.add(new Nesne("Çizim", 100, 100, 60, 40, new Color(255, 250, 200),
                "Çocuğun çizimi. Kara bir figürle el ele tutuşuyor.").delil(4));
        ev.nesneler.add(new Nesne("Temizlikçi baba", 450, 150, 40, 60, new Color(150, 150, 90),
                "Baba: Kafede çalışırken tavşan benden hep aynı saatlerde izin almamı istedi.").delil(6, 7).gun(2));
        ev.nesneler.add(new Nesne("Komşu", 650, 250, 40, 60, new Color(200, 130, 130),
                "Komşu: Gece sokakta bir kamyonet gördüm ama plakasına bakmadım.").delil(1).gun(2));
        ev.kapilar.add(new Kapi("Emniyet", 360, 0, 214, 1, false));

        Oda market = new Oda("Süpermarket", new Color(205, 230, 205));
        market.nesneler.add(new Nesne("Kamera kaydı A", 150, 100, 70, 50, new Color(40, 40, 60),
                "Kayıt A: Bir çocuk ve ona benzemeyen bir adam kasaya doğru yürüyor.").delil(2).gun(3));
        market.nesneler.add(new Nesne("Kamera kaydı B", 450, 100, 70, 50, new Color(40, 40, 60),
                "Kayıt B: Bir baba çocuğuyla alışveriş yapıyor. Bu kayıt işe yaramıyor olabilir.").delil(3).gun(3));
        market.kapilar.add(new Kapi("Emniyet", 360, 0, 344, 1, false));

        Oda ofis = new Oda("Vroom Lojistik Ofisi", new Color(190, 190, 200));
        ofis.nesneler.add(new Nesne("Kurt", 350, 100, 60, 70, new Color(90, 90, 100),
                "Kurt: Sen kimsin? Burada ne işin var? ... Kangal komiser kapıda, değil mi? Tamam, anahtar masanın üstünde.").tur("KURT"));
        ofis.kapilar.add(new Kapi("Emniyet", 360, 0, 474, 1, false));

        Oda depo = new Oda("Depo", new Color(170, 160, 150));
        depo.nesneler.add(new Nesne("Çocuklar", 300, 120, 200, 80, new Color(240, 200, 120),
                "Çocuklar korku içinde bir köşede toplanmış. Hepsi sağ. Polislere haber verdin.").tur("COCUKLAR"));
        depo.kapilar.add(new Kapi("Emniyet", 360, 0, 604, 1, false));

        odalar.add(emniyet);
        odalar.add(kafe);
        odalar.add(ev);
        odalar.add(market);
        odalar.add(ofis);
        odalar.add(depo);
    }

    Image resimAc(String yol) {
        try {
            File f = new File(yol);
            if (f.exists()) return ImageIO.read(f);
        } catch (Exception e) {
            System.out.println("Resim açılamadı: " + yol);
        }
        return null;
    }

    void resimleriYukle() {
        idleResim = resimAc("resimler/idle.png");
        yuruResim1 = resimAc("resimler/yuru1.png");
        yuruResim2 = resimAc("resimler/yuru2.png");
        for (Delil d : delilListesi) {
            delilResimleri.put(d.id, resimAc("resimler/delil" + d.id + ".png"));
        }
    }

    Delil delilBul(int id) {
        for (Delil d : delilListesi) if (d.id == id) return d;
        return null;
    }

    // Oyun döngüsü

    public void actionPerformed(ActionEvent e) {
        if (durum == GEZIN) {
            hareket();
            zaman();
        }
        repaint();
    }

    void hareket() {
        int dx = 0, dy = 0;
        if (sol) dx -= HIZ;
        if (sag) dx += HIZ;
        if (yukari) dy -= HIZ;
        if (asagi) dy += HIZ;

        yuruyor = dx != 0 || dy != 0;
        if (dx > 0) sagaBakiyor = true;
        if (dx < 0) sagaBakiyor = false;
        if (yuruyor) animSayac++;
        else animSayac = 0;

        oyuncu.x += dx;
        if (carpisma()) oyuncu.x -= dx;
        oyuncu.y += dy;
        if (carpisma()) oyuncu.y -= dy;

        kapiKontrol();
    }

    boolean carpisma() {
        if (oyuncu.x < 20 || oyuncu.y < 20 || oyuncu.x > W - 20 - oyuncu.width || oyuncu.y > H - 20 - oyuncu.height) return true;
        for (Nesne n : odalar.get(suankiOda).nesneler) {
            if (gun >= n.gerekenGun && n.alan.intersects(oyuncu)) return true;
        }
        return false;
    }

    void kapiKontrol() {
        for (Kapi k : odalar.get(suankiOda).kapilar) {
            if (!k.alan.intersects(oyuncu)) continue;
            if (gun < k.gerekenGun) {
                oyuncu.y -= 30;
                diyalogAc("Şimdilik burada işim yok. Önce elimdeki delilleri toplamalıyım.");
            } else if (k.anahtarGerekir && !anahtar) {
                oyuncu.y -= 30;
                diyalogAc("Kapı kilitli. Anahtarı bulmam gerekiyor.");
            } else {
                suankiOda = k.hedefOda;
                oyuncu.setLocation(k.hedefX, 470);
            }
            return;
        }
    }

    void zaman() {
        tick++;
        if (tick >= TICK_PER_DAKIKA) {
            tick = 0;
            dakika++;
        }
        if (dakika >= GUN_SONU_DAKIKA) {
            if (gun < GUN_SAYISI) {
                gunuBitir();
            } else {
                mesaj = "Sabah oldu ve Vroom'daki iş bitmedi. Çocuklar kurtarılamadı.\nKaybedilen çocuk: " + kayipCocuk;
                durum = SON;
            }
        }
    }

    void gunuBitir() {
        int eksik = 0;
        for (Delil d : delilListesi) {
            if (d.dogruSlot >= 0 && d.gun <= gun && pano[d.dogruSlot] != d.id) eksik++;
        }
        mesaj = "Gün " + gun + " bitti.\nPanoda eksik ya da yanlış yerleşen delil: " + eksik;
        if (eksik >= ESIK) {
            kayipCocuk++;
            mesaj += "\nBu gece bir çocuk daha kaybedildi.";
        }
        gun++;
        dakika = 6 * 60;
        tick = 0;
        suankiOda = 0;
        oyuncu.setLocation(380, 340);
        mesaj += "\n\nGün " + gun + " başlıyor. Saat 06:00.";
        durum = OZET;
    }












    // Etkileşim

    boolean yakin(Nesne n) {
        Rectangle genis = new Rectangle(n.alan.x - 30, n.alan.y - 30, n.alan.width + 60, n.alan.height + 60);
        return genis.intersects(oyuncu);
    }

    Nesne yakinNesne() {
        for (Nesne n : odalar.get(suankiOda).nesneler) {
            if (gun >= n.gerekenGun && yakin(n)) return n;
        }
        return null;
    }

    void etkilesim(Nesne n) {
        aktifNesne = n;
        if (n.tur.equals("PANO")) {
            durum = PANO;
            panoSlot = 0;
            panoSecim = 0;
            return;
        }
        if (n.tur.equals("MASA")) {
            if (gun >= GUN_SAYISI) {
                diyalogAc("Uyumak için vakit yok. Vroom'a gitmem lazım.");
            } else {
                durum = UYU_SOR;
            }
            return;
        }
        String metin = n.metin;
        for (int id : n.delilIdler) {
            if (!envanter.contains(id)) {
                envanter.add(id);
                delilNotlari.put(id, n.metin);
                metin += "\n[Envantere eklendi: " + delilBul(id).ad + "]";
            }
        }
        if (n.tur.equals("KURT")) {
            anahtar = true;
            metin += "\n[Depo anahtarı alındı]";
        }
        diyalogAc(metin);
    }

    void diyalogAc(String metin) {
        mesaj = metin;
        durum = DIYALOG;
    }

    void diyalogKapat() {
        if (aktifNesne != null && aktifNesne.tur.equals("COCUKLAR") && durum == DIYALOG) {
            mesaj = "Çocuklar kurtarıldı.\nKaybedilen çocuk sayısı: " + kayipCocuk + " / " + GUN_SAYISI;
            durum = SON;
        } else {
            durum = GEZIN;
        }
        aktifNesne = null;
    }













    // Girdi

    void tusBasildi(int k) {
        if (durum == GEZIN) {
            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) sol = true;
            if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) sag = true;
            if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) yukari = true;
            if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) asagi = true;
            if (k == KeyEvent.VK_E) {
                Nesne n = yakinNesne();
                if (n != null) etkilesim(n);
            }
            if (k == KeyEvent.VK_I) {
                durum = ENVANTER;
                envanterSecim = 0;
            }
        } else if (durum == DIYALOG || durum == OZET) {
            if (k == KeyEvent.VK_E || k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) diyalogKapat();
        } else if (durum == UYU_SOR) {
            if (k == KeyEvent.VK_E || k == KeyEvent.VK_ENTER) gunuBitir();
            else if (k == KeyEvent.VK_ESCAPE) durum = GEZIN;
        } else if (durum == PANO) {
            panoTus(k);
        } else if (durum == ENVANTER) {
            envanterTus(k);
        }
    }

    void envanterTus(int k) {
        int adet = envanter.size();
        if (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_I) durum = GEZIN;
        else if (adet == 0) return;
        else if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) envanterSecim = (envanterSecim + adet - 1) % adet;
        else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) envanterSecim = (envanterSecim + 1) % adet;
        else if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) envanterSecim = Math.max(0, envanterSecim - 4);
        else if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) envanterSecim = Math.min(adet - 1, envanterSecim + 4);
    }

    void tusBirakildi(int k) {
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) sol = false;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) sag = false;
        if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) yukari = false;
        if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) asagi = false;
    }

    void tiklandi(Point p) {
        if (durum == GEZIN) {
            for (Nesne n : odalar.get(suankiOda).nesneler) {
                if (gun >= n.gerekenGun && n.alan.contains(p) && yakin(n)) {
                    etkilesim(n);
                    return;
                }
            }
        } else if (durum == DIYALOG || durum == OZET) {
            diyalogKapat();
        }
    }

    void panoTus(int k) {
        int adet = envanter.size();
        if (k == KeyEvent.VK_LEFT) panoSlot = (panoSlot + 5) % 6;
        else if (k == KeyEvent.VK_RIGHT) panoSlot = (panoSlot + 1) % 6;
        else if (k == KeyEvent.VK_UP && adet > 0) panoSecim = (panoSecim + adet - 1) % adet;
        else if (k == KeyEvent.VK_DOWN && adet > 0) panoSecim = (panoSecim + 1) % adet;
        else if (k == KeyEvent.VK_ENTER && adet > 0) {
            int id = envanter.get(panoSecim);
            for (int i = 0; i < 6; i++) if (pano[i] == id) pano[i] = 0;
            pano[panoSlot] = id;
        } else if (k == KeyEvent.VK_BACK_SPACE) pano[panoSlot] = 0;
        else if (k == KeyEvent.VK_ESCAPE) {
            durum = GEZIN;   // pano değerleri dizide kaldığı için ayrıca kayıt gerekmez
            aktifNesne = null;
        }
    }











    // Çizim

    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (durum == SON) {
            sonCiz(g);
            return;
        }
        odaCiz(g);
        oyuncuCiz(g);
        hudCiz(g);
        if (durum == DIYALOG || durum == OZET || durum == UYU_SOR) kutuCiz(g);
        if (durum == PANO) panoCiz(g);
        if (durum == ENVANTER) envanterCiz(g);
    }

    void odaCiz(Graphics2D g) {
        Oda oda = odalar.get(suankiOda);
        g.setColor(oda.zemin);
        g.fillRect(0, 0, W, H);
        g.setColor(new Color(70, 55, 45));
        g.setStroke(new BasicStroke(20));
        g.drawRect(10, 10, W - 20, H - 20);
        g.setStroke(new BasicStroke(1));

        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (Kapi k : oda.kapilar) {
            boolean acik = gun >= k.gerekenGun && (!k.anahtarGerekir || anahtar);
            g.setColor(acik ? new Color(120, 80, 40) : new Color(90, 90, 90));
            g.fillRect(k.alan.x, k.alan.y, k.alan.width, k.alan.height);
            g.setColor(Color.WHITE);
            g.drawString(k.ad, k.alan.x + 8, k.alan.y + 30);
        }

        for (Nesne n : oda.nesneler) {
            if (gun < n.gerekenGun) continue;
            g.setColor(n.renk);
            g.fillRect(n.alan.x, n.alan.y, n.alan.width, n.alan.height);
            g.setColor(Color.BLACK);
            g.drawRect(n.alan.x, n.alan.y, n.alan.width, n.alan.height);
            g.drawString(n.ad, n.alan.x, n.alan.y - 6);
            if (yeniDelilVar(n)) {
                g.setColor(new Color(230, 160, 0));
                g.drawString("!", n.alan.x + n.alan.width / 2, n.alan.y - 20);
            }
        }
    }

    boolean yeniDelilVar(Nesne n) {
        for (int id : n.delilIdler) if (!envanter.contains(id)) return true;
        return false;
    }

    void oyuncuCiz(Graphics2D g) {
        Image resim = idleResim;
        if (yuruyor) {
            resim = (animSayac / 10) % 2 == 0 ? yuruResim1 : yuruResim2;
        }
        if (resim == null) {
            // resim bulunamazsa eski turuncu kutu çizilir
            g.setColor(new Color(230, 140, 40));
            g.fillRect(oyuncu.x, oyuncu.y, oyuncu.width, oyuncu.height);
            return;
        }
        int gen = resim.getWidth(null), yuk = resim.getHeight(null);
        if (sagaBakiyor) {
            g.drawImage(resim, oyuncu.x, oyuncu.y, oyuncu.x + oyuncu.width, oyuncu.y + oyuncu.height, 0, 0, gen, yuk, null);
        } else {
            // sola bakarken resim aynalanır
            g.drawImage(resim, oyuncu.x + oyuncu.width, oyuncu.y, oyuncu.x, oyuncu.y + oyuncu.height, 0, 0, gen, yuk, null);
        }
    }

    void hudCiz(Graphics2D g) {
        String saat = String.format("%02d:%02d", (dakika / 60) % 24, dakika % 60);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(25, 25, 560, 28);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString(odalar.get(suankiOda).ad + "   Gün " + gun + "   " + saat
                + "   Delil: " + envanter.size() + "/" + delilListesi.size()
                + "   Kayıp çocuk: " + kayipCocuk + "   I: envanter", 35, 44);
    }

    void kutuCiz(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 215));
        g.fillRect(40, 400, 720, 170);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        if (durum == UYU_SOR) {
            metinCiz(g, "Uyumak istiyor musun? Gün biter, panodaki yerleşim kontrol edilir ve yeni gün 06:00'da başlar.\n\nE: uyu     ESC: vazgeç", 60, 435, 680);
        } else {
            metinCiz(g, mesaj + "\n\n[E: devam]", 60, 435, 680);
        }
    }

    void panoCiz(Graphics2D g) {
        g.setColor(new Color(40, 30, 25));
        g.fillRect(0, 0, W, H);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("Delil panosu", 60, 60);

        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int i = 0; i < 6; i++) {
            int x = 60 + i * 118, y = 100;
            g.setColor(new Color(190, 150, 100));
            g.fillRect(x, y, 105, 120);
            if (pano[i] == 0) {
                g.setColor(Color.BLACK);
                g.drawString("Boş", x + 8, y + 25);
            } else {
                delilCiz(g, pano[i], x, y, 105, 120);
            }
            g.setColor(i == panoSlot ? Color.YELLOW : Color.BLACK);
            g.setStroke(new BasicStroke(i == panoSlot ? 4 : 1));
            g.drawRect(x, y, 105, 120);
            g.setStroke(new BasicStroke(1));
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Envanter", 60, 270);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        for (int i = 0; i < envanter.size(); i++) {
            g.setColor(i == panoSecim ? Color.YELLOW : Color.WHITE);
            g.drawString((i == panoSecim ? "> " : "   ") + delilBul(envanter.get(i)).ad, 60, 295 + i * 22);
        }
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("Sol/Sağ: kutu     Yukarı/Aşağı: delil seç     ENTER: yerleştir     BACKSPACE: boşalt     ESC: kapat", 40, 570);
    }

    void delilCiz(Graphics2D g, int id, int x, int y, int w, int h) {
        Image resim = delilResimleri.get(id);
        if (resim != null) {
            g.drawImage(resim, x, y, w, h, null);
        } else {
            g.setColor(new Color(235, 230, 210));
            g.fillRect(x, y, w, h);
            g.setColor(Color.BLACK);
            metinCiz(g, delilBul(id).ad, x + 6, y + 20, w - 12);
        }
    }

    void envanterCiz(Graphics2D g) {
        g.setColor(new Color(30, 30, 40, 235));
        g.fillRect(40, 40, 720, 520);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("Envanter", 70, 80);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int i = 0; i < delilListesi.size(); i++) {
            int x = 70 + (i % 4) * 170;
            int y = 100 + (i / 4) * 130;
            g.setColor(new Color(60, 60, 75));
            g.fillRect(x, y, 150, 110);
            if (i < envanter.size()) {
                delilCiz(g, envanter.get(i), x, y, 150, 110);
            }
            g.setColor(i == envanterSecim ? Color.YELLOW : Color.GRAY);
            g.setStroke(new BasicStroke(i == envanterSecim ? 4 : 1));
            g.drawRect(x, y, 150, 110);
            g.setStroke(new BasicStroke(1));
        }
        if (!envanter.isEmpty()) {
            int id = envanter.get(envanterSecim);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.drawString(delilBul(id).ad, 70, 390);
            g.setFont(new Font("SansSerif", Font.PLAIN, 15));
            metinCiz(g, delilNotlari.get(id), 70, 418, 640);
        }
        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString("WASD ya da oklar: gez     I ya da ESC: kapat", 70, 540);
    }

    void sonCiz(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, W, H);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        metinCiz(g, mesaj, 100, 250, 600);
    }

    void metinCiz(Graphics2D g, String metin, int x, int y, int genislik) {
        FontMetrics fm = g.getFontMetrics();
        for (String satir : metin.split("\n")) {
            String simdiki = "";
            for (String kelime : satir.split(" ")) {
                if (fm.stringWidth(simdiki + kelime) > genislik) {
                    g.drawString(simdiki, x, y);
                    y += 22;
                    simdiki = "";
                }
                simdiki += kelime + " ";
            }
            g.drawString(simdiki, x, y);
            y += 22;
        }
    }
}














// Kaynaklar:
// https://www.javalimit.com/game-java/
// https://codingtechroom.com/tutorial/java-creating-rpg-inventory-system-java
// https://gamedesigning.org/learn/java/
// https://github.com/topics/java-game
// https://docs.oracle.com/javase/tutorial/2d/basic2d/index.html
// https://docs.oracle.com/javase/tutorial/uiswing/misc/action.html
// https://stackoverflow.com/questions/14824786/using-wasd-and-arrow-keys-simultaneously
// Ders notları