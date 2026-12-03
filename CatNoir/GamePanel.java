package GameFiles;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener {

    // ---------- Ayarlanabilir değerler ----------
    static final int S = 1600;                    // oyun alanı 1600x1600, pencereye göre küçülür
    static final int HIZ = 6;
    static final int ENV_LIMIT = 15;
    static final int PANO_N = 12;
    static final int ANAHTAR_ID = 13;
    static final String KASA_SIFRESI = "1234";    // kasasifre.png içindeki şifreyle aynı olmalı
    static final String BTN_A = "yeniOyunBtn.png";  // menüdeki 1. buton resmi
    static final String BTN_B = "devamBtn.png";     // menüdeki 2. buton resmi
    static final String KAYIT = "kayit.properties";
    static final boolean SPRITE_SAGA_BAKAR = true;
    static final int BASLANGIC_X = 930, BASLANGIC_Y = 1280;
    static final Rectangle PANO_ALANI = new Rectangle(150, 120, 1300, 800);
    static final String[] MENU_DOSYA = {"baslaBtn.png", "ayarlarBtn.png", "cikisBtn.png"};
    static boolean DEBUG = false;                 // F3 ile kapı ve çarpışma alanlarını gösterir

    static final int ST_MENU = 0, ST_BASLA = 1, ST_AYARLAR = 2, ST_OYUN = 3, ST_DIYALOG = 4, ST_ENV = 5,
            ST_PANO = 6, ST_CARK = 7, ST_UYU = 8, ST_OZET = 9, ST_SIFRE_GOSTER = 10, ST_SIFRE_GIR = 11, ST_SON = 12;

    int durum = ST_MENU;
    Timer timer = new Timer(16, this);
    boolean yukari, asagi, sol, sag;
    double fareX, fareY, olcek = 1, offX = 0, offY = 0;
    boolean fareBasili = false;
    HashMap<String, Double> zoom = new HashMap<>();

    HashMap<String, Sahne> sahneler = new HashMap<>();
    Sahne sahne;
    String donusSahne = "KASABA";
    int donusX = BASLANGIC_X, donusY = BASLANGIC_Y;
    boolean kapiTetik = false;

    int kx, ky, kw = 60, kh = 80;
    boolean yuruyor = false, sagaBakiyor = true;
    int animSayac = 0;

    ArrayList<Delil> delilListesi = new ArrayList<>();
    ArrayList<Integer> envanter = new ArrayList<>();
    int[] pano = new int[PANO_N];
    int panoSecim = 0, envDetay = -1;

    int gun = 1, dakika = 360, tick = 0;
    boolean kurtTutuklandi = false, sifreGoruldu = false;
    boolean muzikAcik = true, wasd = true;
    Clip muzik;

    String[] diyalog = new String[0];
    int dSatir = 0, dHarf = 0, dTick = 0;
    Bina dBina = null;
    String toast = "";
    int toastSure = 0;
    String ozet = "";
    String sifreGirdisi = "";

    public GamePanel() {
        setFocusable(true);
        delilleriKur();
        sahneleriKur();
        Image idle = Gorseller.al("kediIdle.png");
        if (idle != null) {
            kw = idle.getWidth(null);
            kh = idle.getHeight(null);
        }
        sahne = sahneler.get("KASABA");
        yerlestir(BASLANGIC_X, BASLANGIC_Y);

        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { tusBasildi(e); }
            public void keyReleased(KeyEvent e) { tusBirakildi(e.getKeyCode()); }
        });
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { fareGuncelle(e); fareBasili = true; }
            public void mouseReleased(MouseEvent e) { fareGuncelle(e); fareBasili = false; tiklandi(fareX, fareY); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) { fareGuncelle(e); }
            public void mouseDragged(MouseEvent e) { fareGuncelle(e); }
        });
        timer.start();
    }

    // ---------- Veri ----------

    void delilleriKur() {
        // Delil(id, ad, resim dosyası, not, panoya asılması gerekir mi)
        delilListesi.add(new Delil(1, "Garsonun notu", "garsonNotu.png", "Garson, patronun son günlerde garip davrandığını söyledi.", true));
        delilListesi.add(new Delil(2, "Tavşanın saatleri", "tavsanNotu.png", "Tavşan, ebeveynler masadan kalkınca 15:40 ve 17:10'da saate bakıp mutfağa çekilmiş.", true));
        delilListesi.add(new Delil(3, "Temizlikçi notu 1", "temizlikciNotu1.png", "Baba oğlunu masanın yanında oyuncağıyla bırakmış, bir anda kaybolmuş.", true));
        delilListesi.add(new Delil(4, "Temizlikçi notu 2", "temizlikciNotu2.png", "Tavşan o gün babaya erken çıkması için ısrar etmiş.", true));
        delilListesi.add(new Delil(5, "Komşunun notu", "komsununNotu.png", "Gece sokakta V harfiyle başlayan yazılı kapalı kasalı bir kamyonet durmuş.", true));
        delilListesi.add(new Delil(6, "Kamera kaydı 1", "kamera1.png", "Bir çocuk ve ona benzemeyen bir adam kasaya doğru yürüyor.", true));
        delilListesi.add(new Delil(7, "Kamera kaydı 2", "kamera2.png", "Bir baba çocuğuyla alışveriş yapıyor. Yanıltıcı olabilir.", true));
        delilListesi.add(new Delil(8, "Çocuğun çizimi", "cizim.png", "Çocuk, kara bir figürle el ele tutuşurken çizilmiş.", true));
        delilListesi.add(new Delil(9, "Saç teli", "sacTeli.png", "Köpek polislerin izini sürebileceği bir saç teli.", true));
        delilListesi.add(new Delil(10, "Çorap", "corap.png", "Kayıp çocuğa ait tek bir çorap.", true));
        delilListesi.add(new Delil(11, "Oyuncak", "oyuncak.png", "Marketteki kayıtta görünen çocuğun oyuncağının aynısı, deponun yakınında bulundu.", true));
        delilListesi.add(new Delil(12, "Kasiyerin ifadesi", "kasiyerNotu.png", "Kasiyer, kayıttaki adamın kasada hiçbir şey almadan çıktığını söylüyor.", true));
        delilListesi.add(new Delil(ANAHTAR_ID, "Depo anahtarı", "AnahtarBtn.png", "Vroom deposunun anahtarı.", false));
    }

    void sahneleriKur() {
        Sahne k = new Sahne("KASABA", "boskasaba.png");
        k.nesneler.add(new Bina("Ev 1", "ev1Btn.png", "KAPI_KONUS", 170, 25, 265, 340).kapi(270, 355, 80, 40).diyalog(
                "Kedi: Merhaba? Kimse var mı? Kayıp çocuklar hakkında birkaç sorum olacaktı.",
                "Kapının ardından boğuk bir ses: Şimdi olmaz! Kapıyı açamam.",
                "Kedi: Bir dakikanızı alacağım sadece. Geçen hafta sokakta garip bir şey fark ettiniz mi?",
                "Ses: Hayır! Hiçbir şey görmedim, git artık!",
                "Kedi: Peki, peki. Başka kapıyı çalarım..."));
        k.nesneler.add(new Bina("Ev 2", "ev2Btn.png", "GIR", 330, 485, 255, 325).kapi(420, 800, 100, 40).hedef("EV2"));
        k.nesneler.add(new Bina("Ev 3", "ev3Btn.png", "KAPI_KONUS", 130, 725, 250, 320).kapi(225, 1035, 90, 40).delil(5).diyalog(
                "Kedi: Merhaba! Ben dedektif kedi. Kayıp çocuklar için buradayım.",
                "Komşu: Aaa, dedektif mi? Dur, kapıyı biraz aralayayım. Hâlâ ellerim titriyor.",
                "Kedi: Ne gördüğünüzü anlatır mısınız?",
                "Komşu: Gece yarısı sokağın başında kapalı kasalı bir kamyonet durdu. Kapısında V harfiyle başlayan bir yazı vardı!",
                "Kedi: V harfi mi? Plakasını hatırlıyor musunuz?",
                "Komşu: Hayır, ama içinden bir çocuk ağlaması geliyordu. Hemen şuraya yazıp vereyim.",
                "Kedi: Teşekkürler! Bu çok işime yarayacak."));
        k.nesneler.add(new Bina("Polis", "polisBtn.png", "GIR", 105, 1130, 507, 342).kapi(315, 1462, 100, 40).hedef("POLIS"));
        k.nesneler.add(new Bina("Market", "marketBtn.png", "GIR", 1250, 180, 210, 250).kapi(1365, 420, 90, 40).hedef("MARKET"));
        k.nesneler.add(new Bina("Kafe", "kafeBtn.png", "GIR", 1040, 680, 390, 275).kapi(1260, 945, 100, 40).hedef("KAFE"));
        k.nesneler.add(new Bina("Durak", "", "DURAK", 1150, 1205, 130, 120).kapi(1150, 1205, 130, 120).hedef("DIS").spawn(700, 715).gecilebilir());
        sahneler.put("KASABA", k);

        Sahne d = new Sahne("DIS", "boskasabanindisi.png");
        d.nesneler.add(new Bina("Vroom Ofisi", "ofisBtn.png", "GIR", 145, 85, 310, 515).kapi(255, 590, 90, 40).hedef("OFIS")
                .kilit("GUN5", "Kedi: Vroom'dan şüpheleniyorum ama önce panodaki delilleri tamamlamam lazım. Ofise şimdi giremem."));
        d.nesneler.add(new Bina("Depo", "depobinasiBtn.png", "GIR", 1020, 5, 510, 560).kapi(1390, 555, 90, 40).hedef("DEPO")
                .kilit("ANAHTAR", "Kedi: Kapı kilitli! Anahtarı bulmam gerekiyor."));
        d.nesneler.add(new Bina("Oyuncak", "oyuncak.png", "KONUS", 1300, 640, 60, 60).delil(11).gecilebilir().diyalog(
                "Kedi: Hmm? Çimlerin arasında bir oyuncak var.",
                "Kedi: Marketteki kayıtta çocuğun elindeki oyuncakla birebir aynı! Demek buraya getirildi.",
                "Kedi: Bunu not alıyorum."));
        d.nesneler.add(new Bina("Durak", "", "DURAK", 655, 560, 120, 115).kapi(655, 560, 120, 115).hedef("KASABA").spawn(1215, 1350).gecilebilir());
        d.engeller.add(new Rectangle(0, 1100, 590, 500));
        d.engeller.add(new Rectangle(915, 1100, 685, 500));
        d.engeller.add(new Rectangle(590, 1430, 330, 170));
        sahneler.put("DIS", d);

        Sahne polis = new Sahne("POLIS", "polisHarita.png");
        polis.nesneler.add(new Bina("Delil panosu", "panoBtn.png", "PANO", 200, 250, 350, 250));
        polis.nesneler.add(new Bina("Çalışma masası", "", "MASA", 700, 800, 300, 160).gecilebilir());
        polis.nesneler.add(new Bina("Kangal komiser", "kangalKomiser.png", "KONUS", 1150, 400, 100, 140).diyalog(
                "Kangal komiser: Bugün de yeni ihbarlar var, dedektif. Bu kasaba bizi bekliyor!",
                "Kedi: Delilleri panoya asıyorum komiserim. Dört gün içinde hepsini tamamlayacağım.",
                "Kangal komiser: Dört gün mü? Sana güveniyorum ama acele et!"));
        polis.nesneler.add(new Bina("Çıkış", "", "CIKIS", 650, 1480, 300, 100).kapi(650, 1480, 300, 100).gecilebilir());
        sahneler.put("POLIS", polis);

        Sahne kafe = new Sahne("KAFE", "kafeHarita.png");
        kafe.nesneler.add(new Bina("Tavşan", "tavsan.png", "KONUS", 1100, 450, 100, 140).delil(2).diyalog(
                "Kedi: Günaydın! Bir kahve ve birkaç soru istiyorum.",
                "Tavşan: Tabii canım, tabii! Kahve benden. Ama çok yoğunum, kısa tutalım olur mu?",
                "Kedi: Çocuklar tuvalet sırasında masada tek başına kalmış. Sizce bu nasıl olur?",
                "Tavşan: Ben mi? Hiçbir şey görmedim! Hep tezgâhın başındayım ben!",
                "Kedi (kendi kendine): Ebeveynler masadan kalkınca saate bakıyor. 15:40, 17:10... Not alıyorum."));
        kafe.nesneler.add(new Bina("Garson", "garson.png", "KONUS", 450, 650, 100, 140).delil(1).diyalog(
                "Kedi: Selam! Burada çalışıyorsun, değil mi? Kayıp çocukları duydun mu?",
                "Garson: Duymaz olur muyum! Herkes kaygılı. Ama sana bir şey söyleyeyim mi?",
                "Kedi: Söyle, söyle!",
                "Garson: Patron son zamanlarda çok garip! Saate bakıyor, telefonda fısıldaşıyor, kapıyı da sürekli kontrol ediyor.",
                "Kedi: İlginç... Bunu aklımda tutacağım."));
        kafe.nesneler.add(new Bina("Temizlikçi", "temizlikci.png", "KONUS", 800, 950, 100, 140).delil(3, 4).diyalog(
                "Kedi: Merhaba, ben dedektif kedi. Oğlunuz için geldim.",
                "Temizlikçi: Oğlum... Dün akşam buradaydık. Ben yerleri siliyordum, o oyuncağıyla oynuyordu. Başımı kaldırdım, yoktu!",
                "Kedi: Çok üzgünüm. Son gördüğünüz anı biraz daha anlatabilir misiniz?",
                "Temizlikçi: Tavşan o gün bana erken çıkmamı söylemişti. Israr etmişti hem de! Neden şimdi aklıma geliyor ki?",
                "Kedi: Bunu kesinlikle not alıyorum. Oğlunuzu bulacağız, söz!"));
        kafe.nesneler.add(new Bina("Çıkış", "", "CIKIS", 650, 1480, 300, 100).kapi(650, 1480, 300, 100).gecilebilir());
        sahneler.put("KAFE", kafe);

        Sahne market = new Sahne("MARKET", "marketHarita.png");
        market.nesneler.add(new Bina("Kasiyer", "kasiyer.png", "KONUS", 1000, 500, 100, 140).delil(6, 7, 12).diyalog(
                "Kedi: İyi günler! Güvenlik kameralarına bakmam gerekiyor.",
                "Kasiyer: Polis misin sen? Neyse, ne gerekiyorsa... Hafta başından iki kayıt çıkardım, al.",
                "Kedi: İki kayıt mı? Teşekkürler! Peki bu kayıttaki adam ne aldı?",
                "Kasiyer: Hiçbir şey! Kasaya geldi, çocuğa bakıp çıktı gitti. Tuhaf değil mi?",
                "Kedi: Çok tuhaf. Bunları yanıma alıyorum."));
        market.nesneler.add(new Bina("Çıkış", "", "CIKIS", 650, 1480, 300, 100).kapi(650, 1480, 300, 100).gecilebilir());
        sahneler.put("MARKET", market);

        Sahne ev2 = new Sahne("EV2", "ev2Harita.png");
        ev2.nesneler.add(new Bina("Çizim", "cizim.png", "KONUS", 500, 700, 120, 100).delil(8).diyalog(
                "Kedi: Bu çocuğun çizimi... Kara bir figürle el ele tutuşuyor.",
                "Kedi: Kim bu? Çocuk onu tanıyor, korkmuyor bile! Bunu almam lazım."));
        ev2.nesneler.add(new Bina("Saç teli", "sacTeli.png", "KONUS", 900, 850, 80, 60).delil(9).diyalog(
                "Kedi: Yastığın üstünde bir saç teli. Köpek polisler izini sürebilir!"));
        ev2.nesneler.add(new Bina("Çorap", "corap.png", "KONUS", 1150, 650, 80, 60).delil(10).diyalog(
                "Kedi: Yatağın altında tek bir çorap. Biri çocuğu aceleyle almış olmalı."));
        ev2.nesneler.add(new Bina("Çıkış", "", "CIKIS", 650, 1480, 300, 100).kapi(650, 1480, 300, 100).gecilebilir());
        sahneler.put("EV2", ev2);

        Sahne ofis = new Sahne("OFIS", "ofisHarita.png");
        ofis.nesneler.add(new Bina("Kurt", "kurt.png", "KURT", 700, 450, 150, 200).kosul("KURT").diyalog(
                "Kurt: Ooo, dedektif! Beni nasıl buldun?",
                "Kedi: Vroom Lojistik... Kamyonetler, kayıp çocuklar, kara para. Hepsi burada bitiyor!",
                "Kurt: Saçmalama! Hiçbir kanıtın yok!",
                "Kedi: Panoda on iki delilim var ve hepsi seni gösteriyor.",
                "Kurt: (kükrer) Çıkın buradan! Yoksa...",
                "Kangal komiser: Kıpırdama kurt! Şivava, kelepçeyi getir!",
                "Şivava polis: Tamam komiserim! Tutukladım, tutukladım!"));
        ofis.nesneler.add(new Bina("Kangal komiser", "kangalKomiser.png", "KONUS", 1000, 450, 100, 140).kosul("TUTUKLU").diyalog(
                "Kangal komiser: Güzel iş çıkardın dedektif. Kurdun kasası şu köşede.",
                "Kedi: Şifre için masadaki kâğıda bakmam lazım. Sonra kasayı açıp depo anahtarını alacağım!"));
        ofis.nesneler.add(new Bina("Şifre kâğıdı", "kasasifreBtn.png", "SIFRE", 300, 500, 100, 100).kosul("TUTUKLU"));
        ofis.nesneler.add(new Bina("Kasa", "kasaBtn.png", "KASA", 1200, 600, 150, 150).kosul("TUTUKLU"));
        ofis.nesneler.add(new Bina("Çıkış", "", "CIKIS", 650, 1480, 300, 100).kapi(650, 1480, 300, 100).gecilebilir());
        sahneler.put("OFIS", ofis);

        Sahne depo = new Sahne("DEPO", "depoHarita.png");
        depo.nesneler.add(new Bina("Çocuklar", "cocuklar.png", "COCUKLAR", 600, 600, 400, 300).diyalog(
                "Kedi: Korkmayın! Her şey bitti, buradayım!",
                "Çocuk: Kedi abi? Gerçekten sen misin? Çok korktuk!",
                "Kedi: Artık güvendesiniz. Polisler dışarıda, hepinizi evlerinize götüreceğiz."));
        depo.nesneler.add(new Bina("Çıkış", "", "CIKIS", 650, 1480, 300, 100).kapi(650, 1480, 300, 100).gecilebilir());
        sahneler.put("DEPO", depo);
    }

    Delil delilBul(int id) {
        for (Delil d : delilListesi) if (d.id == id) return d;
        return null;
    }

    // ---------- Oyun durumu ----------

    void yeniOyun() {
        gun = 1; dakika = 360; tick = 0;
        envanter.clear();
        pano = new int[PANO_N];
        kurtTutuklandi = false; sifreGoruldu = false;
        sahne = sahneler.get("KASABA");
        yerlestir(BASLANGIC_X, BASLANGIC_Y);
        kapiTetik = false;
        durum = ST_OZET;
        ozet = "Gün 1, saat 06:00.\nKasabada çocuk kayıpları artıyor. Kafeye, eve ve markete bakarak başla.\nDört gün içinde tüm delilleri panoya asmalısın.";
        muzikGuncelle();
    }

    boolean kayitVar() {
        return new File(KAYIT).exists();
    }

    String csv(ArrayList<Integer> liste) {
        StringBuilder sb = new StringBuilder();
        for (int i : liste) sb.append(sb.length() > 0 ? "," : "").append(i);
        return sb.toString();
    }

    void kaydet() {
        Properties p = new Properties();
        p.setProperty("gun", "" + gun);
        p.setProperty("dakika", "" + dakika);
        p.setProperty("sahne", sahne.ad);
        p.setProperty("kx", "" + kx);
        p.setProperty("ky", "" + ky);
        p.setProperty("donusSahne", donusSahne);
        p.setProperty("donusX", "" + donusX);
        p.setProperty("donusY", "" + donusY);
        p.setProperty("envanter", csv(envanter));
        ArrayList<Integer> panoListe = new ArrayList<>();
        for (int i : pano) panoListe.add(i);
        p.setProperty("pano", csv(panoListe));
        p.setProperty("tutuklu", "" + kurtTutuklandi);
        p.setProperty("sifre", "" + sifreGoruldu);
        p.setProperty("muzik", "" + muzikAcik);
        p.setProperty("wasd", "" + wasd);
        try (FileOutputStream f = new FileOutputStream(KAYIT)) {
            p.store(f, "Cat Noir kayit");
        } catch (IOException e) {
            System.out.println("Kayıt yazılamadı: " + e.getMessage());
        }
    }

    void yukle() {
        Properties p = new Properties();
        try (FileInputStream f = new FileInputStream(KAYIT)) {
            p.load(f);
        } catch (IOException e) {
            toastGoster("Kayıt okunamadı!");
            return;
        }
        gun = Integer.parseInt(p.getProperty("gun", "1"));
        dakika = Integer.parseInt(p.getProperty("dakika", "360"));
        sahne = sahneler.getOrDefault(p.getProperty("sahne", "KASABA"), sahneler.get("KASABA"));
        kx = Integer.parseInt(p.getProperty("kx", "" + BASLANGIC_X));
        ky = Integer.parseInt(p.getProperty("ky", "" + BASLANGIC_Y));
        donusSahne = p.getProperty("donusSahne", "KASABA");
        donusX = Integer.parseInt(p.getProperty("donusX", "" + BASLANGIC_X));
        donusY = Integer.parseInt(p.getProperty("donusY", "" + BASLANGIC_Y));
        envanter.clear();
        for (String s : p.getProperty("envanter", "").split(",")) if (!s.isEmpty()) envanter.add(Integer.parseInt(s));
        pano = new int[PANO_N];
        String[] ps = p.getProperty("pano", "").split(",");
        for (int i = 0; i < ps.length && i < PANO_N; i++) if (!ps[i].isEmpty()) pano[i] = Integer.parseInt(ps[i]);
        kurtTutuklandi = Boolean.parseBoolean(p.getProperty("tutuklu", "false"));
        sifreGoruldu = Boolean.parseBoolean(p.getProperty("sifre", "false"));
        muzikAcik = Boolean.parseBoolean(p.getProperty("muzik", "true"));
        wasd = Boolean.parseBoolean(p.getProperty("wasd", "true"));
        kapiTetik = true;
        durum = ST_OYUN;
        muzikGuncelle();
    }

    void muzikGuncelle() {
        try {
            if (muzikAcik) {
                if (muzik == null) {
                    String yol = Gorseller.yol("muzik.wav");
                    if (yol == null) return;
                    muzik = AudioSystem.getClip();
                    muzik.open(AudioSystem.getAudioInputStream(new File(yol)));
                }
                muzik.loop(Clip.LOOP_CONTINUOUSLY);
            } else if (muzik != null) {
                muzik.stop();
            }
        } catch (Exception e) {
            System.out.println("Müzik çalınamadı: " + e.getMessage());
        }
    }

    void toastGoster(String s) {
        toast = s;
        toastSure = 150;
    }

    void delilVer(int id) {
        if (envanter.contains(id)) return;
        if (envanter.size() >= ENV_LIMIT) {
            toastGoster("Envanter dolu!");
            return;
        }
        envanter.add(id);
        Delil d = delilBul(id);
        toastGoster(d.kanit ? "Bir delil daha!" : d.ad + " alındı!");
    }

    boolean panoTam() {
        for (Delil d : delilListesi) {
            if (!d.kanit) continue;
            boolean asili = false;
            for (int i : pano) if (i == d.id) asili = true;
            if (!asili) return false;
        }
        return true;
    }

    int asiliSayisi() {
        int n = 0;
        for (int i : pano) if (i != 0) n++;
        return n;
    }

    void gunuBitir() {
        if (gun == 4) {
            if (!panoTam()) {
                son("Dört gün doldu ve pano eksik kaldı.\nZanlının kurt olduğunu kanıtlayamadın, çocuklar kurtarılamadı.");
                return;
            }
            gun = 5;
            ozet = "Pano tamamlandı.\nTüm izler Vroom Lojistik'e çıkıyor.\nGün 5, saat 06:00. Artık Vroom'un ofisine girebilirsin.";
        } else {
            gun++;
            ozet = "Gün " + gun + ", saat 06:00.\nKasabada yeni bir çocuk kayboldu.";
        }
        dakika = 360;
        tick = 0;
        sahne = sahneler.get("POLIS");
        yerlestir(850, 1000);
        kapiTetik = true;
        durum = ST_OZET;
        kaydet();
    }

    void son(String metin) {
        ozet = metin;
        durum = ST_SON;
    }

    // ---------- Oyun döngüsü ----------

    public void actionPerformed(ActionEvent e) {
        if (toastSure > 0) toastSure--;
        if (durum == ST_OYUN) {
            hareket();
            kapilariKontrol();
            zaman();
        } else if (durum == ST_DIYALOG) {
            dTick++;
            if (dTick % 2 == 0 && dSatir < diyalog.length && dHarf < diyalog[dSatir].length()) dHarf++;
        }
        repaint();
    }

    void zaman() {
        if (gun >= 5) return;
        if (++tick >= 40) {
            tick = 0;
            dakika++;
        }
        if (dakika >= 27 * 60) gunuBitir();
    }

    Rectangle ayak() {
        return new Rectangle(kx + kw / 5, ky + kh - 24, kw * 3 / 5, 24);
    }

    void yerlestir(int ayakMerkezX, int ayakUstY) {
        kx = ayakMerkezX - kw / 2;
        ky = ayakUstY - (kh - 24);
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

        kx += dx;
        if (carpisma()) kx -= dx;
        ky += dy;
        if (carpisma()) ky -= dy;
    }

    boolean carpisma() {
        Rectangle a = ayak();
        if (a.x < 0 || a.x + a.width > S || a.y + a.height > S || ky < 0) return true;
        for (Rectangle r : sahne.engeller) if (a.intersects(r)) return true;
        for (Bina b : sahne.nesneler) {
            if (gorunur(b) && b.solid && a.intersects(alan(b))) return true;
        }
        return false;
    }

    boolean gorunur(Bina b) {
        if (b.kosul.equals("TUTUKLU")) return kurtTutuklandi;
        if (b.kosul.equals("KURT")) return !kurtTutuklandi;
        return true;
    }

    Rectangle alan(Bina b) {
        Image im = Gorseller.al(b.resim);
        int w = im != null ? im.getWidth(null) : b.w;
        int h = im != null ? im.getHeight(null) : b.h;
        return new Rectangle(b.x, b.y, w, h);
    }

    boolean kilitli(Bina b) {
        if (b.kilitKod.equals("GUN5")) return gun < 5;
        if (b.kilitKod.equals("ANAHTAR")) return !envanter.contains(ANAHTAR_ID);
        return false;
    }

    boolean kapiTuru(Bina b) {
        return b.tur.equals("GIR") || b.tur.equals("DURAK") || b.tur.equals("CIKIS") || b.tur.equals("KAPI_KONUS");
    }

    boolean etkilesimTuru(Bina b) {
        return !kapiTuru(b);
    }

    void kapilariKontrol() {
        Rectangle ayak = ayak();
        Bina degen = null;
        for (Bina b : sahne.nesneler) {
            if (!gorunur(b) || !kapiTuru(b) || b.kapiW == 0) continue;
            if (ayak.intersects(new Rectangle(b.kapiX, b.kapiY, b.kapiW, b.kapiH))) {
                degen = b;
                break;
            }
        }
        if (degen == null) {
            kapiTetik = false;
            return;
        }
        if (kapiTetik) return;
        kapiTetik = true;
        if (kilitli(degen)) {
            konus(new String[]{degen.kilitMesaj}, null);
            return;
        }
        switch (degen.tur) {
            case "GIR":
                donusSahne = sahne.ad;
                donusX = degen.kapiX + degen.kapiW / 2;
                donusY = degen.kapiY + degen.kapiH + 24;
                sahneyeGit(degen.hedef, 800, 1330);
                break;
            case "DURAK":
                sahneyeGit(degen.hedef, degen.hedefX, degen.hedefY);
                break;
            case "CIKIS":
                sahneyeGit(donusSahne, donusX, donusY);
                break;
            default:
                konus(degen.diyalog, degen);
        }
    }

    void sahneyeGit(String ad, int ayakX, int ayakY) {
        sahne = sahneler.get(ad);
        yerlestir(ayakX, ayakY);
        kapiTetik = true;
    }

    // ---------- Etkileşim ve diyalog ----------

    boolean yakin(Bina b) {
        Rectangle genis = alan(b);
        genis.grow(60, 60);
        return ayak().intersects(genis);
    }

    Bina yakinNesne() {
        for (Bina b : sahne.nesneler) {
            if (gorunur(b) && etkilesimTuru(b) && yakin(b)) return b;
        }
        return null;
    }

    void etkilesim(Bina b) {
        switch (b.tur) {
            case "PANO":
                durum = ST_PANO;
                panoSecim = 0;
                break;
            case "MASA":
                if (gun >= 5) konus(new String[]{"Kedi: Uyumak için vakit yok. Vroom'a gitmeliyim!"}, null);
                else durum = ST_UYU;
                break;
            case "SIFRE":
                sifreGoruldu = true;
                durum = ST_SIFRE_GOSTER;
                break;
            case "KASA":
                if (envanter.contains(ANAHTAR_ID)) {
                    konus(new String[]{"Kedi: Kasa boş. Anahtar zaten bende."}, null);
                } else {
                    sifreGirdisi = "";
                    durum = ST_SIFRE_GIR;
                }
                break;
            default:
                konus(b.diyalog, b);
        }
    }

    void konus(String[] satirlar, Bina b) {
        if (satirlar.length == 0) {
            dBina = b;
            diyalogBitir();
            return;
        }
        diyalog = satirlar;
        dBina = b;
        dSatir = 0;
        dHarf = 0;
        dTick = 0;
        durum = ST_DIYALOG;
    }

    void diyalogIlerle() {
        int uzunluk = diyalog[dSatir].length();
        if (dHarf < uzunluk) {
            dHarf = uzunluk;
            return;
        }
        dSatir++;
        dHarf = 0;
        if (dSatir >= diyalog.length) diyalogBitir();
    }

    void diyalogBitir() {
        Bina b = dBina;
        dBina = null;
        durum = ST_OYUN;
        if (b == null) return;
        for (int id : b.delil) delilVer(id);
        if (b.tur.equals("KURT")) {
            kurtTutuklandi = true;
            toastGoster("Kurt tutuklandı!");
        }
        if (b.tur.equals("COCUKLAR")) son("Çocuklar kurtarıldı.\nDedektif kedi kasabayı kurtardı.");
    }

    // ---------- Girdi ----------

    void olcekHesapla() {
        olcek = Math.min(getWidth(), getHeight()) / (double) S;
        offX = (getWidth() - S * olcek) / 2;
        offY = (getHeight() - S * olcek) / 2;
    }

    void fareGuncelle(MouseEvent e) {
        olcekHesapla();
        fareX = (e.getX() - offX) / olcek;
        fareY = (e.getY() - offY) / olcek;
    }

    void tusBasildi(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_F3) DEBUG = !DEBUG;
        switch (durum) {
            case ST_OYUN:
                if (k == (wasd ? KeyEvent.VK_W : KeyEvent.VK_UP)) yukari = true;
                if (k == (wasd ? KeyEvent.VK_S : KeyEvent.VK_DOWN)) asagi = true;
                if (k == (wasd ? KeyEvent.VK_A : KeyEvent.VK_LEFT)) sol = true;
                if (k == (wasd ? KeyEvent.VK_D : KeyEvent.VK_RIGHT)) sag = true;
                if (k == KeyEvent.VK_E) {
                    Bina b = yakinNesne();
                    if (b != null) etkilesim(b);
                }
                if (k == KeyEvent.VK_I) durum = ST_ENV;
                if (k == KeyEvent.VK_ESCAPE) durum = ST_CARK;
                break;
            case ST_DIYALOG:
                if (k == KeyEvent.VK_E || k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) diyalogIlerle();
                break;
            case ST_ENV:
                if (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_I) durum = ST_OYUN;
                break;
            case ST_PANO:
            case ST_CARK:
            case ST_UYU:
                if (k == KeyEvent.VK_ESCAPE) durum = ST_OYUN;
                break;
            case ST_OZET:
            case ST_SIFRE_GOSTER:
                if (k == KeyEvent.VK_E || k == KeyEvent.VK_ENTER || k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_SPACE) durum = ST_OYUN;
                break;
            case ST_SIFRE_GIR:
                sifreTusu(e);
                break;
            case ST_BASLA:
            case ST_AYARLAR:
                if (k == KeyEvent.VK_ESCAPE) durum = ST_MENU;
                break;
            default:
                break;
        }
    }

    void tusBirakildi(int k) {
        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) yukari = false;
        if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) asagi = false;
        if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) sol = false;
        if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) sag = false;
    }

    void sifreTusu(KeyEvent e) {
        int k = e.getKeyCode();
        char c = e.getKeyChar();
        if (k == KeyEvent.VK_ESCAPE) {
            durum = ST_OYUN;
        } else if (k == KeyEvent.VK_BACK_SPACE && sifreGirdisi.length() > 0) {
            sifreGirdisi = sifreGirdisi.substring(0, sifreGirdisi.length() - 1);
        } else if (c >= '0' && c <= '9' && sifreGirdisi.length() < KASA_SIFRESI.length()) {
            sifreGirdisi += c;
        } else if (k == KeyEvent.VK_ENTER) {
            if (sifreGirdisi.equals(KASA_SIFRESI)) {
                durum = ST_OYUN;
                delilVer(ANAHTAR_ID);
            } else {
                sifreGirdisi = "";
                toastGoster("Yanlış şifre!");
            }
        }
    }

    // ---------- Tıklama ----------

    Rectangle menuBtn(int i) {
        int y = 600;
        for (int j = 0; j < i; j++) y += menuBoyut(MENU_DOSYA[j]).height + 40;
        Dimension d = menuBoyut(MENU_DOSYA[i]);
        return new Rectangle(1150 - d.width / 2, y, d.width, d.height);
    }

    Dimension menuBoyut(String dosya) {
        Image im = Gorseller.al(dosya);
        if (im == null) return new Dimension(420, 120);
        int w = im.getWidth(null), h = im.getHeight(null);
        double f = Math.min(1.0, 220.0 / h);
        return new Dimension((int) (w * f), (int) (h * f));
    }

    Rectangle panelAlani() {
        Image im = Gorseller.al("menu.png");
        int w = 700, h = 800;
        if (im != null) {
            w = im.getWidth(null);
            h = im.getHeight(null);
            double f = Math.min(1.0, Math.min(1000.0 / w, 1000.0 / h));
            w = (int) (w * f);
            h = (int) (h * f);
        }
        return new Rectangle((S - w) / 2, (S - h) / 2, w, h);
    }

    Rectangle panelBtn(int i) {
        Rectangle p = panelAlani();
        return new Rectangle(p.x + (p.width - 420) / 2, p.y + p.height / 2 - 100 + i * 150, 420, 110);
    }

    Rectangle geriBtn() {
        Rectangle p = panelAlani();
        return new Rectangle(p.x + (p.width - 420) / 2, p.y + p.height - 190, 420, 110);
    }

    Rectangle radio(int satir, int sutun) {
        Rectangle p = panelAlani();
        return new Rectangle(p.x + 70 + sutun * 270, p.y + 230 + satir * 170, 250, 54);
    }

    Rectangle carkAlani() { return new Rectangle(S - 120, 20, 100, 100); }
    Rectangle cantaAlani() { return new Rectangle(S - 240, 20, 100, 100); }
    Rectangle envHucre(int i) { return new Rectangle(305 + (i % 5) * 220, 300 + (i / 5) * 220, 190, 190); }
    Rectangle envDetayAlani() { return new Rectangle(600, 1170, 400, 400); }
    Rectangle panoHucre(int i) { return new Rectangle(210 + (i % 6) * 200, 270 + (i / 6) * 260, 180, 220); }
    Rectangle seritHucre(int i) { return new Rectangle(20 + i * 104, 1000, 96, 96); }
    Rectangle panoKapat() { return new Rectangle(650, 1150, 300, 80); }

    void tiklandi(double x, double y) {
        switch (durum) {
            case ST_MENU:
                for (int i = 0; i < 3; i++) {
                    if (!menuBtn(i).contains(x, y)) continue;
                    if (i == 0) durum = ST_BASLA;
                    else if (i == 1) durum = ST_AYARLAR;
                    else System.exit(0);
                }
                break;
            case ST_BASLA:
                if (panelBtn(0).contains(x, y)) yeniOyun();
                else if (panelBtn(1).contains(x, y) && kayitVar()) yukle();
                else if (!panelAlani().contains(x, y)) durum = ST_MENU;
                break;
            case ST_AYARLAR:
                if (radio(0, 0).contains(x, y)) { muzikAcik = true; muzikGuncelle(); }
                if (radio(0, 1).contains(x, y)) { muzikAcik = false; muzikGuncelle(); }
                if (radio(1, 0).contains(x, y)) wasd = true;
                if (radio(1, 1).contains(x, y)) wasd = false;
                if (geriBtn().contains(x, y)) durum = ST_MENU;
                break;
            case ST_OYUN:
                if (carkAlani().contains(x, y)) { durum = ST_CARK; break; }
                if (cantaAlani().contains(x, y)) { durum = ST_ENV; envDetay = -1; break; }
                for (Bina b : sahne.nesneler) {
                    if (gorunur(b) && etkilesimTuru(b) && alan(b).contains(x, y) && yakin(b)) {
                        etkilesim(b);
                        break;
                    }
                }
                break;
            case ST_DIYALOG:
                diyalogIlerle();
                break;
            case ST_ENV:
                if (cantaAlani().contains(x, y)) { durum = ST_OYUN; break; }
                if (carkAlani().contains(x, y)) { durum = ST_CARK; break; }
                for (int i = 0; i < envanter.size(); i++) {
                    if (envHucre(i).contains(x, y)) envDetay = i;
                }
                break;
            case ST_PANO:
                panoTikla(x, y);
                break;
            case ST_CARK:
                if (panelBtn(0).contains(x, y)) durum = ST_OYUN;
                else if (panelBtn(1).contains(x, y)) {
                    kaydet();
                    System.exit(0);
                }
                break;
            case ST_UYU:
                if (panelBtn(0).contains(x, y)) gunuBitir();
                else if (panelBtn(1).contains(x, y)) durum = ST_OYUN;
                break;
            case ST_OZET:
            case ST_SIFRE_GOSTER:
                durum = ST_OYUN;
                break;
            case ST_SON:
                durum = ST_MENU;
                break;
            default:
                break;
        }
    }

    void panoTikla(double x, double y) {
        if (panoKapat().contains(x, y)) {
            durum = ST_OYUN;   // seçimler dizide durduğu için ayrıca kayıt gerekmez
            return;
        }
        for (int i = 0; i < envanter.size(); i++) {
            if (seritHucre(i).contains(x, y)) {
                int id = envanter.get(i);
                if (!delilBul(id).kanit) return;
                panoSecim = panoSecim == id ? 0 : id;
                return;
            }
        }
        for (int i = 0; i < PANO_N; i++) {
            if (!panoHucre(i).contains(x, y)) continue;
            if (panoSecim != 0) {
                for (int j = 0; j < PANO_N; j++) if (pano[j] == panoSecim) pano[j] = 0;
                pano[i] = panoSecim;
                panoSecim = 0;
            } else {
                pano[i] = 0;
            }
            return;
        }
    }

    // ---------- Çizim ----------

    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());
        olcekHesapla();
        g.translate(offX, offY);
        g.scale(olcek, olcek);

        if (durum == ST_SON) {
            sonCiz(g);
        } else if (durum <= ST_AYARLAR) {
            menuCiz(g);
        } else {
            sahneCiz(g);
            switch (durum) {
                case ST_DIYALOG: diyalogCiz(g); break;
                case ST_ENV: envanterCiz(g); break;
                case ST_PANO: panoCiz(g); break;
                case ST_CARK: panelCiz(g, "Duraklatıldı", "Devam et", "Oyundan çık", true); break;
                case ST_UYU: panelCiz(g, "Uyumak istiyor musun?", "Uyu", "Vazgeç", true); break;
                case ST_OZET: ozetCiz(g); break;
                case ST_SIFRE_GOSTER: sifreGosterCiz(g); break;
                case ST_SIFRE_GIR: sifreGirCiz(g); break;
                default: break;
            }
            hudCiz(g);
            toastCiz(g);
        }
    }

    Font yazi(int boyut, boolean kalin) {
        return new Font("SansSerif", kalin ? Font.BOLD : Font.PLAIN, boyut);
    }

    void sigdir(Graphics2D g, Image im, Rectangle r) {
        double f = Math.min(r.width / (double) im.getWidth(null), r.height / (double) im.getHeight(null));
        int w = (int) (im.getWidth(null) * f), h = (int) (im.getHeight(null) * f);
        g.drawImage(im, r.x + (r.width - w) / 2, r.y + (r.height - h) / 2, w, h, null);
    }

    void ortala(Graphics2D g, String s, int cx, int y) {
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    void metinSar(Graphics2D g, String metin, int x, int y, int genislik, int satirYuk) {
        FontMetrics fm = g.getFontMetrics();
        for (String satir : metin.split("\n")) {
            String simdiki = "";
            for (String kelime : satir.split(" ")) {
                if (fm.stringWidth(simdiki + kelime) > genislik && !simdiki.isEmpty()) {
                    g.drawString(simdiki, x, y);
                    y += satirYuk;
                    simdiki = "";
                }
                simdiki += kelime + " ";
            }
            g.drawString(simdiki, x, y);
            y += satirYuk;
        }
    }

    /** Üstüne gelince ve basılınca büyüyen buton. */
    void butonCiz(Graphics2D g, String anahtar, String dosya, Rectangle r, String ustYazi, String yedekYazi, boolean aktif) {
        boolean ustunde = aktif && r.contains(fareX, fareY);
        double hedef = !ustunde ? 1.0 : (fareBasili ? 1.2 : 1.12);
        double z = zoom.getOrDefault(anahtar, 1.0);
        z += (hedef - z) * 0.3;
        zoom.put(anahtar, z);
        int w = (int) (r.width * z), h = (int) (r.height * z);
        Rectangle b = new Rectangle(r.x + (r.width - w) / 2, r.y + (r.height - h) / 2, w, h);
        Composite eski = g.getComposite();
        if (!aktif) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        Image im = Gorseller.al(dosya);
        if (im != null) {
            sigdir(g, im, b);
        } else {
            g.setColor(new Color(90, 60, 40));
            g.fillRoundRect(b.x, b.y, b.width, b.height, 30, 30);
            g.setColor(Color.WHITE);
            g.drawRoundRect(b.x, b.y, b.width, b.height, 30, 30);
        }
        String t = ustYazi != null ? ustYazi : (im == null ? yedekYazi : null);
        if (t != null) {
            g.setColor(Color.WHITE);
            g.setFont(yazi(40, true));
            ortala(g, t, b.x + b.width / 2, b.y + b.height / 2 + 14);
        }
        g.setComposite(eski);
    }

    void menuCiz(Graphics2D g) {
        Image bg = Gorseller.al("girissayfabg.png");
        if (bg != null) g.drawImage(bg, 0, 0, S, S, null);
        else {
            g.setColor(new Color(25, 25, 45));
            g.fillRect(0, 0, S, S);
        }
        Image mask = Gorseller.al("girissayfasikedimaskot.png");
        if (mask != null) sigdir(g, mask, new Rectangle(80, 300, 850, 1000));
        String[] yedek = {"Başla", "Ayarlar", "Çıkış"};
        for (int i = 0; i < 3; i++) butonCiz(g, "menu" + i, MENU_DOSYA[i], menuBtn(i), null, yedek[i], durum == ST_MENU);
        if (durum == ST_BASLA) {
            panelCiz(g, "Oyun", "Yeni oyun", "Devam et", kayitVar());
        } else if (durum == ST_AYARLAR) {
            ayarlarCiz(g);
        }
    }

    void panelZemin(Graphics2D g, String baslik) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, S, S);
        Rectangle p = panelAlani();
        Image im = Gorseller.al("menu.png");
        if (im != null) g.drawImage(im, p.x, p.y, p.width, p.height, null);
        else {
            g.setColor(new Color(60, 45, 40));
            g.fillRoundRect(p.x, p.y, p.width, p.height, 40, 40);
            g.setColor(Color.WHITE);
            g.drawRoundRect(p.x, p.y, p.width, p.height, 40, 40);
        }
        g.setColor(Color.WHITE);
        g.setFont(yazi(52, true));
        ortala(g, baslik, p.x + p.width / 2, p.y + 120);
    }

    void panelCiz(Graphics2D g, String baslik, String a, String b, boolean ikinciAktif) {
        panelZemin(g, baslik);
        butonCiz(g, "pa", BTN_A, panelBtn(0), a, null, true);
        butonCiz(g, "pb", BTN_B, panelBtn(1), b, null, ikinciAktif);
    }

    void radioCiz(Graphics2D g, Rectangle r, String s, boolean secili) {
        g.setColor(new Color(0, 0, 0, 110));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);
        g.setColor(Color.WHITE);
        g.fillOval(r.x + 8, r.y + 7, 40, 40);
        g.setColor(Color.BLACK);
        g.drawOval(r.x + 8, r.y + 7, 40, 40);
        if (secili) g.fillOval(r.x + 18, r.y + 17, 20, 20);
        g.setColor(Color.WHITE);
        g.setFont(yazi(34, false));
        g.drawString(s, r.x + 64, r.y + 38);
    }

    void ayarlarCiz(Graphics2D g) {
        panelZemin(g, "Ayarlar");
        Rectangle p = panelAlani();
        g.setColor(Color.WHITE);
        g.setFont(yazi(38, true));
        g.drawString("Müzik", p.x + 70, p.y + 215);
        radioCiz(g, radio(0, 0), "Açık", muzikAcik);
        radioCiz(g, radio(0, 1), "Kapalı", !muzikAcik);
        g.setColor(Color.WHITE);
        g.setFont(yazi(38, true));
        g.drawString("Hareket tuşları", p.x + 70, p.y + 385);
        radioCiz(g, radio(1, 0), "WASD", wasd);
        radioCiz(g, radio(1, 1), "Oklar", !wasd);
        butonCiz(g, "geri", BTN_A, geriBtn(), "Geri", null, true);
    }

    void sahneCiz(Graphics2D g) {
        Image bg = Gorseller.al(sahne.arkaPlan);
        if (bg != null) g.drawImage(bg, 0, 0, S, S, null);
        else {
            g.setColor(new Color(60, 90, 60));
            g.fillRect(0, 0, S, S);
            g.setColor(Color.WHITE);
            g.setFont(yazi(36, false));
            g.drawString(sahne.ad + " (arka plan resmi bulunamadı: " + sahne.arkaPlan + ")", 40, 90);
        }
        int kediAlt = ky + kh;
        for (Bina b : sahne.nesneler) {
            if (gorunur(b) && b.y + alan(b).height <= kediAlt) nesneCiz(g, b);
        }
        kediCiz(g);
        for (Bina b : sahne.nesneler) {
            if (gorunur(b) && b.y + alan(b).height > kediAlt) nesneCiz(g, b);
        }
        Bina yakin = durum == ST_OYUN ? yakinNesne() : null;
        if (yakin != null) {
            Rectangle r = alan(yakin);
            g.setColor(Color.WHITE);
            g.setFont(yazi(36, true));
            g.drawString("E", r.x + r.width / 2 - 10, r.y - 10);
        }
        if (DEBUG) debugCiz(g);
    }

    void nesneCiz(Graphics2D g, Bina b) {
        if (b.resim.isEmpty()) return;
        Image im = Gorseller.al(b.resim);
        Rectangle r = alan(b);
        if (im != null) {
            g.drawImage(im, b.x, b.y, null);
        } else {
            g.setColor(new Color(120, 110, 100, 190));
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(Color.WHITE);
            g.setFont(yazi(28, true));
            g.drawString(b.ad, r.x + 8, r.y + 34);
        }
        for (int id : b.delil) {
            if (!envanter.contains(id)) {
                g.setColor(new Color(255, 200, 0));
                g.setFont(yazi(48, true));
                g.drawString("!", r.x + r.width / 2 - 8, r.y - 28);
                break;
            }
        }
    }

    void kediCiz(Graphics2D g) {
        Image im = Gorseller.al("kediIdle.png");
        if (yuruyor) im = Gorseller.al((animSayac / 8) % 2 == 0 ? "kediadim1.png" : "kediadim2.png");
        if (im == null) {
            g.setColor(new Color(230, 140, 40));
            g.fillRect(kx, ky, kw, kh);
            return;
        }
        int gen = im.getWidth(null), yuk = im.getHeight(null);
        boolean duz = sagaBakiyor == SPRITE_SAGA_BAKAR;
        if (duz) g.drawImage(im, kx, ky, kx + kw, ky + kh, 0, 0, gen, yuk, null);
        else g.drawImage(im, kx + kw, ky, kx, ky + kh, 0, 0, gen, yuk, null);
    }

    void debugCiz(Graphics2D g) {
        g.setStroke(new BasicStroke(3));
        g.setColor(Color.RED);
        for (Bina b : sahne.nesneler) {
            if (b.solid) { Rectangle r = alan(b); g.drawRect(r.x, r.y, r.width, r.height); }
        }
        for (Rectangle r : sahne.engeller) g.drawRect(r.x, r.y, r.width, r.height);
        g.setColor(Color.CYAN);
        for (Bina b : sahne.nesneler) if (b.kapiW > 0) g.drawRect(b.kapiX, b.kapiY, b.kapiW, b.kapiH);
        g.setColor(Color.YELLOW);
        Rectangle a = ayak();
        g.drawRect(a.x, a.y, a.width, a.height);
        g.setStroke(new BasicStroke(1));
    }

    void hudCiz(Graphics2D g) {
        String saat = String.format("%02d:%02d", (dakika / 60) % 24, dakika % 60);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(20, 20, 620, 64, 20, 20);
        g.setColor(Color.WHITE);
        g.setFont(yazi(34, true));
        g.drawString("Gün " + gun + "   " + saat + "   Delil " + envanter.size() + "/" + ENV_LIMIT, 40, 64);
        butonCiz(g, "cark", "ayarlarBtn.png", carkAlani(), null, "Ayar", durum == ST_OYUN || durum == ST_ENV);
        butonCiz(g, "canta", "cantaBtn.png", cantaAlani(), null, "Çanta", durum == ST_OYUN || durum == ST_ENV);
    }

    void toastCiz(Graphics2D g) {
        if (toastSure <= 0) return;
        g.setFont(yazi(60, true));
        int w = g.getFontMetrics().stringWidth(toast) + 80;
        g.setColor(new Color(0, 0, 0, 190));
        g.fillRoundRect(S / 2 - w / 2, 1090, w, 100, 30, 30);
        g.setColor(new Color(255, 215, 60));
        ortala(g, toast, S / 2, 1160);
    }

    void diyalogCiz(Graphics2D g) {
        Rectangle r = new Rectangle(150, 1200, 1300, 320);
        Image im = Gorseller.al("kediBubble.png");
        if (im != null) {
            g.drawImage(im, r.x, r.y, r.width, r.height, null);
        } else {
            g.setColor(new Color(255, 255, 255, 235));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 50, 50);
            g.setColor(Color.BLACK);
            g.drawRoundRect(r.x, r.y, r.width, r.height, 50, 50);
        }
        g.setColor(Color.BLACK);
        g.setFont(yazi(40, false));
        String s = diyalog[dSatir].substring(0, Math.min(dHarf, diyalog[dSatir].length()));
        metinSar(g, s, r.x + 80, r.y + 100, r.width - 160, 54);
        g.setFont(yazi(26, false));
        g.drawString("E / tıklama: devam", r.x + r.width - 360, r.y + r.height - 40);
    }

    void delilCiz(Graphics2D g, int id, Rectangle r) {
        Delil d = delilBul(id);
        Image im = Gorseller.al(d.dosya);
        if (im != null) {
            sigdir(g, im, r);
        } else {
            g.setColor(new Color(240, 230, 200));
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(Color.BLACK);
            g.setFont(yazi(22, true));
            metinSar(g, d.ad, r.x + 8, r.y + 30, r.width - 16, 26);
        }
    }

    void envanterCiz(Graphics2D g) {
        g.setColor(new Color(20, 20, 30, 235));
        g.fillRoundRect(245, 170, 1110, 800, 40, 40);
        g.setColor(Color.WHITE);
        g.setFont(yazi(48, true));
        g.drawString("Envanter " + envanter.size() + "/" + ENV_LIMIT, 300, 250);
        for (int i = 0; i < ENV_LIMIT; i++) {
            Rectangle r = envHucre(i);
            g.setColor(new Color(60, 60, 80));
            g.fillRect(r.x, r.y, r.width, r.height);
            if (i < envanter.size()) delilCiz(g, envanter.get(i), r);
            g.setStroke(new BasicStroke(i == envDetay ? 6 : 2));
            g.setColor(i == envDetay ? Color.YELLOW : Color.GRAY);
            g.drawRect(r.x, r.y, r.width, r.height);
            g.setStroke(new BasicStroke(1));
        }
        if (envDetay >= 0 && envDetay < envanter.size()) {
            Delil d = delilBul(envanter.get(envDetay));
            Rectangle p = envDetayAlani();
            Image im = Gorseller.al("inventory.png");
            if (im != null) g.drawImage(im, p.x, p.y, p.width, p.height, null);
            else {
                g.setColor(new Color(50, 40, 40));
                g.fillRoundRect(p.x, p.y, p.width, p.height, 30, 30);
                g.setColor(Color.WHITE);
                g.drawRoundRect(p.x, p.y, p.width, p.height, 30, 30);
            }
            delilCiz(g, d.id, new Rectangle(p.x + 100, p.y + 40, 200, 150));
            g.setColor(Color.WHITE);
            g.setFont(yazi(30, true));
            ortala(g, d.ad, p.x + p.width / 2, p.y + 230);
            g.setFont(yazi(24, false));
            metinSar(g, d.not, p.x + 40, p.y + 270, p.width - 80, 30);
        }
    }

    void panoCiz(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, S, S);
        Rectangle p = PANO_ALANI;
        Image im = Gorseller.al("Pano.png");
        if (im != null) g.drawImage(im, p.x, p.y, p.width, p.height, null);
        else {
            g.setColor(new Color(150, 110, 70));
            g.fillRect(p.x, p.y, p.width, p.height);
        }
        g.setStroke(new BasicStroke(3));
        for (int i = 0; i < PANO_N; i++) {
            Rectangle r = panoHucre(i);
            g.setColor(new Color(0, 0, 0, 60));
            g.fillRect(r.x, r.y, r.width, r.height);
            if (pano[i] != 0) delilCiz(g, pano[i], r);
            g.setColor(Color.WHITE);
            g.drawRect(r.x, r.y, r.width, r.height);
        }
        g.setStroke(new BasicStroke(1));
        g.setColor(Color.WHITE);
        g.setFont(yazi(36, true));
        g.drawString("Asılan: " + asiliSayisi() + "/" + PANO_N, 150, 100);
        g.setFont(yazi(26, false));
        g.drawString("Delili seç, sonra panodaki kutuya tıkla. Asılı delile tıklarsan geri alınır.", 20, 980);
        for (int i = 0; i < envanter.size(); i++) {
            int id = envanter.get(i);
            Rectangle r = seritHucre(i);
            g.setColor(new Color(60, 60, 80));
            g.fillRect(r.x, r.y, r.width, r.height);
            delilCiz(g, id, r);
            boolean asili = false;
            for (int v : pano) if (v == id) asili = true;
            if (asili) {
                g.setColor(new Color(0, 0, 0, 140));
                g.fillRect(r.x, r.y, r.width, r.height);
            }
            g.setStroke(new BasicStroke(id == panoSecim ? 6 : 2));
            g.setColor(id == panoSecim ? Color.YELLOW : Color.GRAY);
            g.drawRect(r.x, r.y, r.width, r.height);
            g.setStroke(new BasicStroke(1));
        }
        butonCiz(g, "panokapat", BTN_B, panoKapat(), "Kapat", null, true);
    }

    void ozetCiz(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, S, S);
        g.setColor(Color.WHITE);
        g.setFont(yazi(48, true));
        metinSar(g, ozet, 200, 600, 1200, 70);
        g.setFont(yazi(30, false));
        g.drawString("E / tıklama: devam", 200, 1300);
    }

    void sifreGosterCiz(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, S, S);
        Image im = Gorseller.al("kasasifre.png");
        if (im != null) sigdir(g, im, new Rectangle(250, 250, 1100, 1000));
        else {
            g.setColor(Color.WHITE);
            g.setFont(yazi(60, true));
            ortala(g, "Kasa şifresi: " + KASA_SIFRESI, S / 2, 800);
        }
        g.setColor(Color.LIGHT_GRAY);
        g.setFont(yazi(30, false));
        ortala(g, "E / tıklama: kapat", S / 2, 1350);
    }

    void sifreGirCiz(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, S, S);
        g.setColor(Color.WHITE);
        g.setFont(yazi(52, true));
        ortala(g, "Kasa şifresi", S / 2, 600);
        String s = sifreGirdisi;
        while (s.length() < KASA_SIFRESI.length()) s += "_";
        g.setFont(yazi(110, true));
        ortala(g, s.replace("", " ").trim(), S / 2, 800);
        g.setFont(yazi(30, false));
        ortala(g, "Rakamlara bas, ENTER: aç, ESC: vazgeç", S / 2, 950);
    }

    void sonCiz(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, S, S);
        g.setColor(Color.WHITE);
        g.setFont(yazi(52, true));
        metinSar(g, ozet, 200, 700, 1200, 76);
        g.setFont(yazi(30, false));
        g.drawString("Tıkla: ana menüye dön", 200, 1200);
    }
}
