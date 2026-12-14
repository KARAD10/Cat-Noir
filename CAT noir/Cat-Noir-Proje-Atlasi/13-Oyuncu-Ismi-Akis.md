# Oyuncu adı giriş sistemi — Baştan sona akış

Bu bölüm yalnızca yüklenen kaynak kodda bulunan oyuncu adı sistemini açıklar.

## Kullanılan dosyalar

1. `OyunDurumu.java:5` — `ISIM_GIRISI` ekran türü.
2. `GamePanel.java:59-60` — ad ve yazma tamponu.
3. `GamePanel.java:416-429` — isim ekranının çizimi.
4. `GamePanel.java:525-527` — oyuncu adının konum başlığına eklenmesi.
5. `GamePanel.java:1170-1178` — ESC, Backspace ve Enter.
6. `GamePanel.java:1232-1238` — karakter filtresi ve beş karakter sınırı.
7. `GamePanel.java:1247-1250` — ana menüde yeni oyunun isim ekranını açması.

## İki değişken neden var?

```java
private String oyuncuAdi = "";
private final StringBuilder isimGirisi = new StringBuilder(5);
```

`isimGirisi`, kullanıcı henüz yazarken değişen geçici içeriktir. `oyuncuAdi`, Enter ile onaylanan son değerdir. Böylece oyuncu Enter'a basmadan önce oyun içindeki başlıkta yarım kalmış ad gösterilmez.

`StringBuilder(5)` ifadesindeki 5 başlangıç kapasitesidir. Java açısından bu ifade tek başına en fazla beş karakter girilebileceği anlamına gelmez. Gerçek sınır 1235. satırdaki `isimGirisi.length() < 5` koşuludur.

## Karakter kabulü

```java
char c = e.getKeyChar();
if (Character.isLetterOrDigit(c) && isimGirisi.length() < 5)
    isimGirisi.append(c);
```

- `getKeyChar()` yazılabilir karakteri alır.
- `Character.isLetterOrDigit(c)` harf veya rakam olmasını ister.
- `&&` iki koşulun da doğru olmasını şart koşar.
- `length() < 5` mevcut metin beş karakterden kısa olmalıdır.
- `append(c)` karakteri sona ekler.

Boşluk ve noktalama karakterleri bu filtreye takılır. Harf ve rakamlar kabul edilir.

## Tuş ayrımı: keyPressed ve keyTyped

- `keyPressed`: Bir fiziksel tuşa basıldığında çalışır. Enter, ESC, Backspace ve yön tuşları burada denetlenir.
- `keyTyped`: Yazılabilir karakter üretildiğinde çalışır. Oyuncu adının harf/rakam girişi burada yapılır.
- `keyReleased`: Tuş bırakıldığında çalışır. Hareket bayraklarını kapatır.

## Enter işlemi

```java
if (tus == KeyEvent.VK_ENTER && isimGirisi.length() > 0) {
    oyuncuAdi = isimGirisi.toString();
    yeniOyunBaslat();
}
```

Enter sabit koduyla karşılaştırılır. İsim boş değilse StringBuilder metne dönüştürülür, `oyuncuAdi` alanına atanır ve oyun başlatılır.

## Backspace ve ESC

- Backspace: `deleteCharAt(isimGirisi.length() - 1)` son karakteri siler. `length() > 0` kontrolü negatif indeks hatasını önler.
- ESC: Ekran durumunu `ANA_MENU` yapar ve yeniden çizim ister. İsim giriş tamponu ana menüye dönüldüğünde burada ayrıca temizlenmez; yeni oyuna tekrar Oyna ile girildiğinde 1249. satırda `setLength(0)` ile temizlenir.

## Görüntüleme

`isimGirisiCiz()` henüz karakter yoksa `_ _ _ _ _` yer tutucusunu gösterir. Metin varsa `isimGirisi.toString()` ile ekrana basar. Oyun başladıktan sonra 526. satırda konum adı ile `oyuncuAdi` birleştirilir.

## Sistemin sınırları

- Ad en fazla beş harf/rakam karakteridir.
- Boşluk ve noktalama kabul edilmez.
- Kodda büyük/küçük harf dönüşümü yapılmaz.
- Ad diske kaydedilmez; `GamePanel` nesnesi yaşadığı sürece bellekte tutulur.
- `oyuncuAdi`, `Oyuncu` sınıfının alanı değildir; arayüz başlığında kullanılır.
