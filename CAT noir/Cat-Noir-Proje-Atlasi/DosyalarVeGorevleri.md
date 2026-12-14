# Cat Noir — Dosyalar ve Görevleri

Bu belge, arşivdeki güncel `Cat-Noir-main` proje yapısını esas alır. Proje tek bir Java Swing uygulamasıdır. Oyun ekranı, oyun döngüsü ve sistemlerin birbirine bağlanması `GamePanel` üzerinden yürütülür; diğer sınıflar belirli sorumlulukları üstlenir.

## 1. Genel klasör yapısı

```text
Cat-Noir-main/
├── src/
│   └── GameFiles/
│       ├── Main.java
│       ├── GamePanel.java
│       ├── OyunDurumu.java
│       ├── Oyuncu.java
│       ├── Harita.java
│       ├── Bina.java
│       ├── IcMekan.java
│       ├── Gorseller.java
│       ├── DiyalogYonetici.java
│       ├── HikayeAkisi.java
│       └── MuzikYonetici.java
├── png/
│   ├── Harita, bina ve iç mekân görselleri
│   ├── Kedi, çocuk ve diğer karakter görselleri
│   ├── Diyalog portreleri ve ipucu/kanıt görselleri
│   └── Menü, envanter ve oyun arayüzü görselleri
├── muzik/
│   └── Oyun ve mekân arka plan müzikleri
├── kayit/
│   └── Kayıt sistemi için ayrılmış klasör
├── .gitignore
└── README.md
```

`out/` derleme sırasında oluşturulan çıktı klasörüdür; kaynak kod değildir. Depoda bulunması zorunlu değildir.

## 2. Java dosyaları ve sorumlulukları

| Dosya | Görevi | Sınırı / birlikte çalıştığı alan |
|---|---|---|
| `Main.java` | Uygulamanın giriş noktasıdır. Swing penceresini oluşturur ve `GamePanel` bileşenini pencereye ekler. | Hikâye veya harita kurallarını burada tutmayın. |
| `GamePanel.java` | Ana oyun kontrol merkezidir: oyun döngüsü, çizim, klavye/fare girdileri, menüler, kamera, haritaların ve iç mekânların kurulumu, geçişler, etkileşimler, envanter/pano ve hikâye olaylarının bağlanması. | Çok fazla sorumluluk taşıdığı için yeni özellik eklerken önce mevcut sınıflardan birine ait olup olmadığını değerlendirin. Büyük bir refaktör yapılacaksa kontrollü ve ayrı adımlarla ilerleyin. |
| `OyunDurumu.java` | Aktif ekranı (`ANA_MENU`, `AYARLAR`, `ISIM_GIRISI`, `OYUN`), müzik tercihini ve WASD/ok tuşu kontrol tercihini tutar. | Harita veya hikâye ilerlemesini yönetmez. |
| `Oyuncu.java` | Oyuncunun konumunu, hareketini, sınır kutusunu ve çizimini yönetir. Harita ve iç mekân engellerine göre hareketi sınırlar. | Görev sırası, diyalog veya menü mantığı burada bulunmamalıdır. |
| `Harita.java` | Bir dış haritanın arka planını, binalarını ve engellerini tutar; çizim, derinlik sırası, çarpışma ve bina/giriş alanı sorgularını sağlar. | Harita nesnesinin genel davranışıdır; belirli haritaların koordinatları `GamePanel.haritalariHazirla()` içinde kurulur. |
| `Bina.java` | Dış haritadaki bir binanın görselini, konumunu, çizim alanını, çarpışma alanını, giriş alanını, hedef iç mekânını ve aktiflik durumunu temsil eder. | Bina verisini taşır; oda içindeki mobilyaları yönetmez. |
| `IcMekan.java` | İç mekânın arka planını, boyutlarını, oyuncu başlangıç konumunu, çıkış alanını, dekorlarını ve engellerini yönetir. | Oda tanımları ve dekor yerleşimleri `GamePanel.icMekanlariHazirla()` içinde yapılır. |
| `Gorseller.java` | PNG dosyalarını yükler ve `HashMap` önbelleğinde tutar. Kaynağı önce classpath üzerinden, gerekirse çalışma klasöründeki `png/` dizininden arar. | Yeni görsel eklerken dosya adının ve gerçek uzantının eşleştiğini kontrol edin. |
| `DiyalogYonetici.java` | Diyalog satırlarını, konuşmacı/metin bilgisini, aktif sahneyi ve satır ilerlemesini yönetir. | Diyalogların ne zaman başlayacağı ve tamamlanınca hangi olayın olacağı `GamePanel` tarafında bağlanır. |
| `HikayeAkisi.java` | Hikâyenin sıralı görev aşamalarını `Asama` enum'u ile tutar; beklenen aşama sağlandığında sonraki aşamaya geçer. | Aşama sırası oyunun mantığını etkiler. Enum elemanlarını gelişigüzel yeniden sıralamayın. |
| `MuzikYonetici.java` | `ffplay` sürecini kullanarak MP3 müziği başlatır, aynı parçayı gereksiz yere yeniden başlatmaz ve gerektiğinde durdurur. | Müzik dosyaları `muzik/` klasöründe bulunmalıdır. `ffplay` yoksa oyun müziksiz çalışabilir. |

## 3. GamePanel içindeki ana kurulum ve akış noktaları

Aşağıdaki metotlar ayrı Java dosyaları değildir; `GamePanel.java` içindeki ana sorumluluk noktalarıdır.

| Metot / alan | Sorumluluk |
|---|---|
| `haritalariHazirla()` | Kasaba ve kasaba dışı haritalarını, bina konumlarını, giriş alanlarını ve dış harita engellerini kurar. |
| `icMekanlariHazirla()` | Kafe, kayıp çocuğun evi, karakol, market, Vroom ofisi ve depo gibi iç mekânları; dekorlarını, engellerini, çıkış ve başlangıç alanlarını kurar. |
| `icMekanaGir()` / `icMekandanCik()` | Dış harita ile iç mekân arasında geçiş yapar ve oyuncunun konumunu ayarlar. |
| `oyunDongusu()` | Oyun güncellemelerinin düzenli aralıklarla çalışmasını sağlar. |
| `kamerayiGuncelle()` | Oyuncunun konumuna göre kamera/ofset değerlerini günceller. |
| `paintComponent()` ve çizim metotları | Aktif ekranı, haritayı, binaları, oyuncuyu, diyalogları ve arayüzü çizer. |
| `hikayeDiyalogunuBaslat()` / `hikayeEtkilesimiBaslat()` | Uygun hikâye koşulunda diyalog ve etkileşimi başlatır. |
| `diyalogTamamlandi()` | Bir diyalog sahnesi bitince ilgili hikâye aşamasını ve sonraki olayları işler. |
| `binaEtkilesimi()` / `icMekanEtkilesimi()` | Bina ve iç mekân etkileşimlerini işler. |
| `anaMenuyeDon()` / `oyunaDevamEt()` / `yeniOyunBaslat()` | Menüye dönüş, mevcut oturuma devam etme ve yeni oyun başlatma akışlarını yönetir. |
| `kurtTutuklandi()` | Kurtun ofis dekoru/engeli üzerindeki etkisini kaldırarak ilgili alana erişimi sağlar. |

## 4. Görsel ve ses varlıklarının düzeni

### `png/`

Görseller tek bir klasörde tutulur. Dosyaları işlevlerine göre adlandırmak ve mevcut adları kodla birebir eşleştirmek önemlidir.

- Haritalar: `kasaba.png`, `Kasabanindisi.png` ve ilgili mekân haritaları.
- İç mekânlar: `kafeHarita.png`, `cocugunevHarita.png`, `polisHarita.png`, `marketHarita.png`, `ofisHarita.png`, `depoHarita.png`.
- Bina ve geçiş görselleri: `*Btn.png` dosyaları.
- Karakterler ve portreler: kedi, çocuklar, polisler, tavşan, temizlik görevlisi, kasiyer ve kurt görselleri.
- Arayüz ve kanıtlar: menü düğmeleri, envanter, pano, notlar, kamera kayıtları ve kasa şifresi görselleri.

### `muzik/`

Ana menü ve oyun mekânlarına ait MP3 dosyaları burada bulunur. Kodda kullanılan dosya adları ile klasördeki adlar büyük/küçük harf dâhil eşleşmelidir.

### `kayit/`

Arşivde kayıt klasörü yer alır. Mevcut sürümde kalıcı kayıt/yükleme davranışı varmış gibi kabul edilmemelidir; kayıt sistemi geliştirilirse dosya biçimi, kayıt zamanı ve yükleme akışı ayrıca tanımlanmalıdır.

## 5. Geliştirme görevleri ve çalışma sırası

Bu bölüm, yeni özellik eklerken dosya sorumluluklarının karışmasını önlemek için kullanılır.

1. **Önce mevcut yapıyı doğrula.** Değişiklikten önce ilgili sınıfı ve onu çağıran `GamePanel` akışını incele.
2. **Veri/sistem sorumluluğunu doğru sınıfa koy.** Oyuncu hareketi `Oyuncu`, genel harita davranışı `Harita`, bina verisi `Bina`, oda dekoru/engeli `IcMekan`, diyalog satırları `DiyalogYonetici`, aşama sırası `HikayeAkisi` içinde kalmalıdır.
3. **Sahneye özgü yerleşimleri kurulum metodunda tut.** Bina koordinatları ve dış engeller `haritalariHazirla()`; oda dekorları, oda engelleri, çıkış ve spawn koordinatları `icMekanlariHazirla()` içinde düzenlenmelidir.
4. **Etkileşimi hikâye koşuluna bağla.** Bir nesnenin görünmesi/etkileşime açılması gerekiyorsa yalnızca görsel eklemek yetmez; ilgili hikâye aşaması ve etkileşim koşulları da kontrol edilmelidir.
5. **Görsel ve müzik dosyalarını doğrula.** Kodda çağrılan dosyanın `png/` veya `muzik/` altında bulunduğunu, adının birebir aynı olduğunu kontrol et.
6. **Her değişiklikten sonra derle.** Derleme hatalarını, ardından oyunda ilgili sahneyi ve geçişleri test et.
7. **Regresyon kontrolü yap.** Bir iç mekân veya görev değişikliği diğer haritalara, envantere, panoya, menüye ve hikâye sırasına zarar vermemelidir.

## 6. Test kontrol listesi

- Proje temiz derleniyor ve `GameFiles.Main` başlatılıyor.
- Ana menü, ayarlar ve oyun ekranı açılıp kapanıyor.
- WASD ve yön tuşu kontrolleri ayar tercihine göre çalışıyor.
- Kasaba/kasaba dışı geçişi ve otobüs etkileşimi çalışıyor.
- Bina girişleri doğru iç mekâna yönlendiriyor.
- İç mekân çıkışları doğru dış haritaya dönüyor.
- Oyuncu harita sınırlarından ve mobilya engellerinden geçemiyor.
- Diyaloglar doğru sırada ilerliyor.
- Hikâye aşamaları önceki görev tamamlanmadan atlanmıyor.
- Envanter ve kanıt panosu eşya ekleme/çıkarma işlemlerini doğru yapıyor.
- Vroom ofisi, kasa/şifre ve depo anahtarı akışı çalışıyor.
- Depodaki çocukların kurtarılması ve bitiş akışı tamamlanıyor.
- Müzik açık/kapalı tercihi ve `ffplay` bulunmaması durumları kontrol ediliyor!!!

## 7. Derleme ve çalıştırma

Proje ana klasöründe:

```bash
rm -rf out #(eğer değişiklik yapıldıysa ve yeniden derlenmesi gerekiyorsa. yine ALinux için çalışıyor fakat Windows için bu satır çalışır mı bilmiyorum)
mkdir -p out
javac -encoding UTF-8 -d out src/GameFiles/*.java #(LÜTFEN Cat-Noir-main içinde olduğunuza emin olun!!!!!!)
java -cp out:. GameFiles.Main
```

ALinux üzerinde MP3 desteği için FFmpeg kurulabilir (Windows için: https://www.wikihow.com/Install-FFmpeg-on-Windows):

```bash
sudo pacman -S ffmpeg
```

`ffplay` bulunamazsa müzik başlamaz; oyun bu nedenle kapanmamalıdır.

Oracle'dan Java 27+ kurulmuş olması gerekir, aksi halde `javac` çalışmayacaktır.

# Herkese kolaylıklar dilerim.                               <sub>Sude T.</sub>
