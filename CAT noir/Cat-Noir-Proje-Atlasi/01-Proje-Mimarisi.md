# 01 — Proje mimarisi ve sınıfların ilişkisi

## Programın açılış sırası

1. Java, `Main.main()` metodunu çalıştırır.
2. `Main`, Swing arayüz iş parçacığında bir `JFrame` oluşturur.
3. `GamePanel` nesnesi oluşturulur ve pencerenin içeriği yapılır.
4. `GamePanel` kurucusu klavye/fare dinleyicilerini kaydeder, haritaları ve iç mekânları hazırlar, ardından yaklaşık her 16 milisaniyede çalışan `Timer` başlatır.
5. Timer `oyunDongusu()` metodunu çağırır. Swing de gerektiğinde `paintComponent()` metodunu çağırarak ekrana çizim yaptırır.

## Sınıfların görev paylaşımı

- **Main:** Uygulamayı başlatır. Oyun kurallarını yönetmez.
- **GamePanel:** Oyunun koordinatörü. Ekran çizimi, kullanıcı girdileri, sahne geçişleri, hikâye tetikleme, envanter ve oyun döngüsü burada bulunur.
- **OyunDurumu:** Hangi ekranın açık olduğunu ve müzik/tuş ayarlarını saklar.
- **Oyuncu:** Kedi karakterin konum ve hareket hesaplarını yapar.
- **Harita:** Kasaba ve kasaba dışı alanların bina/engel koleksiyonlarını tutar.
- **Bina:** Tek bir bina veya etkileşimli harita nesnesinin verisini ve alanlarını tutar.
- **IcMekan:** Kafe, ofis, depo gibi iç mekânların boyut, dekor, çıkış ve engellerini tutar.
- **Gorseller:** PNG yükleme ve önbellekleme işini yapar.
- **DiyalogYonetici:** Aktif konuşma sahnesini ve o sahnedeki satır sırasını tutar.
- **HikayeAkisi:** Hikâyenin sıralı görev aşamasını tutar.
- **MuzikYonetici:** `ffplay` sürecini açar/kapatır.

## Oyuncu adı sisteminin sınıflar arasındaki yolu

Oyuncu adı sistemi yalnızca iki Java dosyasına dokunur:

- `OyunDurumu.java:5`: `ISIM_GIRISI` yeni ekran türü olarak tanımlanır.
- `GamePanel.java:59-60`: Onaylanmış ad ve yazılmakta olan ad için değişkenler bulunur.
- `GamePanel.java:416-429`: İsim ekranı çizilir.
- `GamePanel.java:1170-1178`: ESC, Backspace ve Enter tuşları işlenir.
- `GamePanel.java:1232-1238`: Yazılan karakterler filtrelenir ve beş karakter sınırı uygulanır.
- `GamePanel.java:1247-1250`: Ana menüde yeni oyun seçilince isim ekranına geçilir.
- `GamePanel.java:525-527`: Onaylanan ad konum panelinde gösterilir.

İsim, `Oyuncu` sınıfına aktarılmaz. Çünkü karakterin adı karakterin fiziksel konum/hareket verisinden ziyade `GamePanel` arayüzünde gösterilen bir bilgidir. Şu an diske kaydedilmez; uygulama oturumu içindeki `GamePanel` nesnesinde tutulur.

## Temel akış şeması

```text
Main.main()
   |
   v
JFrame + GamePanel
   |
   +--> Timer --> oyunDongusu() --> Oyuncu.hareketEt()
   |                         |--> kamera / etkileşim / müzik
   |
   +--> paintComponent() --> menü / isim / oyun / ayarlar çizimi
   |
   +--> KeyListener --> hareket / G / diyalog / isim girişi
   |
   +--> MouseListener --> menü / envanter / pano / kasa
   |
   +--> Harita + Bina + IcMekan
   +--> HikayeAkisi + DiyalogYonetici
   +--> Gorseller + MuzikYonetici
```
