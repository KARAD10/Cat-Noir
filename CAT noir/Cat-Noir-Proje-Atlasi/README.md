# Cat Noir

Cat Noir, Java Swing ve AWT ile gelistirilen 2D piksel sanatli dedektiflik oyunudur.

## Gereksinimler

- Java JDK 17 veya uzeri
- CachyOS/Linux, Windows veya macOS
- Arka plan MP3 muzikleri icin `ffplay` (FFmpeg paketi). `ffplay` bulunamazsa oyun sessiz calisir.

## Derleme ve calistirma

Proje ana klasorunde terminal acin:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/GameFiles/*.java
java -cp out:. GameFiles.Main
```

CachyOS uzerinde `ffplay` kurulu degilse muzik destegi icin:

```bash
sudo pacman -S ffmpeg
```

## Ana menu ve ayarlar

- `oynaBtn.png`: yeni oyunu baslatir.
- `ayarlarBtn.png`: ses/muzik ve hareket kontrolu ayarlarini acar. Ayarlar acikken giris ekranindaki kedi maskotu gizlenir.
- `cikisBtn.png`: oyunu kapatir.
- Ses/muzik ayari arka plan muziklerini acip kapatir.
- Kontroller bolumunden WASD veya yon tuslari secilebilir.

## Oyun ici kontroller

- WASD veya yon tuslari: hareket (Ayarlar menusunden secilebilir).
- G: yakinindaki otobus, karakter veya nesneyle etkilesim.
- ENTER / SPACE: acik diyalogda sonraki satira gec.
- ESC: diyalog disinda oyunu duraklatir; ayarlar ekranindan ana menuye doner.
- `devamBtn.png`: duraklatma panelini kapatir ve oyuna devam eder.
- `menuBtn.png`: ana menuye doner.

## Oyun akisi

- Oyun kasaba disindaki iskelede baslar.
- Kasaba ve kasaba disi arasinda otobusle gecis yapilir.
- Hikaye olaylari belirlenen sirayla ilerler; onceki olay tamamlanmadan sonraki olay acilmaz.
- Vroom ofisindeki kasa icin sifre 435'tir. Anahtar alindiktan sonra depo acilir.
- Depodaki dort cocuk kurtarildiginda oyun tamamlanir ve ana menuye donulur.
- Gun ve saat sayaci bulunmaz.

## Kaynaklar

- `src/GameFiles/`: Java kaynak kodlari.
- `png/`: harita, karakter, bina ve arayuz gorselleri.
- `muzik/`: arka plan muzikleri.
- `kayit/`: ileride kullanilabilecek kayit klasoru.

Bina konumlari ve carpisma alanlari `GamePanel.java` icindeki `haritalariHazirla()` metodunda tanimlidir.
