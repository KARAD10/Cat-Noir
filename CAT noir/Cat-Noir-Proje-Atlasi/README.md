# Cat Noir

Cat Noir, Java Swing ve AWT ile geliştirilen 2D piksel sanatlı bir dedektiflik oyunudur. Oyuncu, kaybolan çocukları araştıran dedektif kediyi yönetir; kasaba ve kasaba dışındaki alanları keşfeder, karakterlerle konuşur, ipuçları toplar ve hikâyenin görev sırasını takip eder.

## Proje yapısı

```text
Cat-Noir-main/
├── src/GameFiles/   # Java kaynak kodları
├── png/             # Harita, bina, karakter ve arayüz görselleri
├── muzik/           # MP3 arka plan müzikleri
├── kayit/           # Kayıt sistemi için ayrılmış klasör
├── .gitignore
└── README.md
```

Derleme sırasında `out/` klasörü oluşturulur. Java sınıfları `src/GameFiles/` altında `GameFiles` paketindedir.

Ayrıntılı sınıf sorumlulukları, `GamePanel` metot haritası, satır bazlı kod gezinme rehberi, sık yapılan değişiklikler için başvuru yolları ve test kontrol listesi için `Cat-Noir-Proje-Atlasi/DosyalarVeGorevleri.md` belgesine bakın.

## Gereksinimler

- Java JDK 17 veya üzeri
- CachyOS/Linux, Windows veya macOS
- MP3 arka plan müziği için `ffplay` (FFmpeg paketi). `ffplay` bulunamazsa müzik çalmaz; oyun sessiz çalışabilir.

CachyOS üzerinde FFmpeg kurulumu:

```bash
sudo pacman -S ffmpeg
```

## Derleme ve çalıştırma

Komutları proje ana klasöründe çalıştırın:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/GameFiles/*.java
java -cp out:. GameFiles.Main
```

## Kontroller

- **WASD veya yön tuşları:** Oyuncuyu hareket ettirir. Kullanılacak kontrol biçimi ayarlardan seçilebilir.
- **G:** Yakındaki otobüs veya ilgili etkileşim nesnesiyle etkileşir. Bina girişleri ve iç mekân çıkışları kapı eşiğine yürüyerek yapılır.
- **ENTER / SPACE:** Açık diyalogda sonraki satıra geçer.
- **ESC:** Diyalog dışında duraklatma/ekran kapatma davranışını yürütür; ayarlar ekranında ana menüye dönüş için kullanılır. Açık envanter önizlemesi ve pano gibi ekranlarda ilgili kapatma davranışı uygulanır.
- **Devam Et / Menü:** Duraklatma panelinden oyuna devam etmeyi veya ana menüye dönmeyi sağlar.

## Oyun akışı

- Oyun kasaba dışındaki iskelede başlar.
- Kasaba ile kasaba dışı alanlar arasındaki ulaşım otobüs üzerinden yapılır.
- Oyuncu komşular, kafe, market ve karakol çevresindeki karakterlerle etkileşerek ipuçları toplar.
- Kanıtlar envanter ve polis merkezindeki pano akışında kullanılır.
- Hikâye görevleri `HikayeAkisi` tarafından sıralı aşamalar olarak takip edilir; sonraki olaylar gerekli önceki koşullar tamamlanmadan açılmaz.
- Vroom ofisi, kasa/şifre ve depo anahtarı görev akışının parçalarıdır.
- Depoda bulunan dört çocuk kurtarıldığında son diyalog ve bitiş akışı çalışır.

## Teknik yapı

- `Main.java` uygulamayı başlatır.
- `GamePanel.java` ana oyun panelini, oyun döngüsünü, çizimi, girdileri ve sistemlerin entegrasyonunu yönetir.
- `Oyuncu`, `Harita`, `Bina` ve `IcMekan` oyun dünyası ve çarpışma davranışlarını temsil eder.
- `OyunDurumu`, ekran ve kontrol/müzik tercihlerini tutar.
- `DiyalogYonetici` diyalog satırlarını; `HikayeAkisi` görev aşamalarını yönetir.
- `Gorseller` PNG yükleme/önbellekleme; `MuzikYonetici` harici `ffplay` süreciyle müzik yürütme işini üstlenir.

Bina konumları ve dış harita engelleri `GamePanel.java` içindeki `haritalariHazirla()` metodunda; iç mekân dekorları, engelleri ve giriş/çıkış konumları `icMekanlariHazirla()` metodunda tanımlanır.

## Geliştirme notları

- Bir sınıfın sorumluluğuna giren davranışı başka sınıfa kopyalamayın; önce mevcut sınıf/metot akışını inceleyin.
- Hikâye aşamalarının `enum` sırasını değiştirmek görev kontrolünü etkileyebilir.
- Görsel ve müzik dosya adları kodda kullanılan adlarla birebir eşleşmelidir.
- Her değişiklikten sonra derleyin ve ilgili sahnenin yanı sıra önceki/sonraki görev geçişlerini de test edin.
- `kayit/` klasörünün bulunması tek başına kalıcı kayıt/yükleme sisteminin tamamlandığı anlamına gelmez.

## Proje atlası

`Cat-Noir-Proje-Atlasi/` klasörü sınıf bazlı teknik notları, iç mekân ve kapı geçişi notlarını ve geliştirme belgelerini içerir.
