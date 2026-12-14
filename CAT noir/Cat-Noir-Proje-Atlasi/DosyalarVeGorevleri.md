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

⋆★⋆★⋆★⋆ ...Bu bölüm, yeni özellik eklerken dosya sorumluluklarının karışmasını önlemek için kullanılır... ⋆★⋆★⋆★⋆

1. **Önce mevcut yapıyı doğrula.** Değişiklikten önce ilgili sınıfı ve onu çağıran `GamePanel` akışını incele.
2. **Veri/sistem sorumluluğunu doğru sınıfa koy.** Oyuncu hareketi `Oyuncu`, genel harita davranışı `Harita`, bina verisi `Bina`, oda dekoru/engeli `IcMekan`, diyalog satırları `DiyalogYonetici`, aşama sırası `HikayeAkisi` içinde kalmalıdır.
3. **Sahneye özgü yerleşimleri kurulum metodunda tut.** Bina koordinatları ve dış engeller `haritalariHazirla()`; oda dekorları, oda engelleri, çıkış ve spawn koordinatları `icMekanlariHazirla()` içinde düzenlenmelidir.
4. **Etkileşimi hikâye koşuluna bağla.** Bir nesnenin görünmesi/etkileşime açılması gerekiyorsa yalnızca görsel eklemek yetmez; ilgili hikâye aşaması ve etkileşim koşulları da kontrol edilmelidir.
5. **Görsel ve müzik dosyalarını doğrula.** Kodda çağrılan dosyanın `png/` veya `muzik/` altında bulunduğunu, adının birebir aynı olduğunu kontrol et.
6. **Her değişiklikten sonra derle.** Derleme hatalarını, ardından oyunda ilgili sahneyi ve geçişleri test et.
7. **Regresyon kontrolü yap.** Bir iç mekân veya görev değişikliği diğer haritalara, envantere, panoya, menüye ve hikâye sırasına zarar vermemelidir.

## 6. Test kontrol listesi

-  Proje temiz derleniyor ve `GameFiles.Main` başlatılıyor.
-  Ana menü, ayarlar ve oyun ekranı açılıp kapanıyor.
-  WASD ve yön tuşu kontrolleri ayar tercihine göre çalışıyor.
-  Kasaba/kasaba dışı geçişi ve otobüs etkileşimi çalışıyor.
-  Bina girişleri doğru iç mekâna yönlendiriyor.
-  İç mekân çıkışları doğru dış haritaya dönüyor.
-  Oyuncu harita sınırlarından ve mobilya engellerinden geçemiyor.
-  Diyaloglar doğru sırada ilerliyor.
-  Hikâye aşamaları önceki görev tamamlanmadan atlanmıyor.
-  Envanter ve kanıt panosu eşya ekleme/çıkarma işlemlerini doğru yapıyor.
-  Vroom ofisi, kasa/şifre ve depo anahtarı akışı çalışıyor.
-  Depodaki çocukların kurtarılması ve bitiş akışı tamamlanıyor.
-  Müzik açık/kapalı tercihi ve `ffplay` bulunmaması durumları kontrol ediliyor!!!!!!!
  

---

## 7. Derleme ve çalıştırma

Proje ana klasöründe:

```bash
rm -rf out #tabi eğer bir güncelleme yapılmışsa burası uygulanır.
mkdir -p out
javac -encoding UTF-8 -d out src/GameFiles/*.java
java -cp out:. GameFiles.Main
```

FFmpeg kurulumu için:

Linux:
```bash
sudo pacman -S ffmpeg
```
Windows:
https://www.wikihow.com/Install-FFmpeg-on-Windows

!!!!!!`ffplay` bulunamazsa müzik başlamaz!!!!!!


---

# 8. Kod içinde hızlı gezinme rehberi

Bu bölüm, belirli bir davranışı değiştirmek istediğinizde hangi dosyadan ve hangi metottan başlamanız gerektiğini gösterir. Satır numaraları arşivdeki `Cat-Noir-main/src/GameFiles/` sürümüne göre verilmiştir. Kod eklendiğinde veya silindiğinde satırlar kayar; bu nedenle satır numarasını yaklaşık konum, metot adını ise asıl referans kabul edin.

## 8.1. Ana menü ve Oyna / Devam Et butonu

**İlgili dosya:** `src/GameFiles/GamePanel.java`

| Aranan davranış | Kod konumu | Ne değiştirilir? |
|---|---:|---|
| Oyna butonunun tıklama alanı | 42. satır, `baslaAlan` | `new Rectangle(x, y, genislik, yukseklik)` değerleri butonun fareyle algılanan alanını belirler. Görselin yeriyle bu alanın uyumlu olması gerekir. |
| Ayarlar ve Çıkış tıklama alanları | 43-44. satırlar | Ana menüdeki diğer butonların algılama dikdörtgenleri. |
| Buton görselinin seçilmesi ve çizilmesi | 385-414, özellikle 409-413 | Kayıt varsa `devamBtn.png`, yoksa `oynaBtn.png` çizilir. Görsel adı veya çizim alanı burada değiştirilir. |
| Fare tıklamasının Oyna alanına yönlendirilmesi | 1241-1254, özellikle 1247-1250 | Tıklama yeni oyun için isim girişine, mevcut oturum varsa `oyunaDevamEt()` metoduna gider. |
| Yeni oyunun başlatılması | 1074. satırdan başlayan `yeniOyunBaslat()` | Oyuncu, harita, hikâye, envanter ve görev başlangıç durumlarının sıfırlanması burada yapılır. |
| Mevcut oturuma dönülmesi | 1057. satırdan başlayan `oyunaDevamEt()` | Menüden oyuna geri dönüş davranışı. |
| Oyun tamamlandıktan sonraki menü | 431. satırdan başlayan `bitisMenusuCiz()` ve 402-406 | Hikâye tamamlandıysa normal Oyna/Ayarlar menüsü yerine bitiş ekranı çizilir. |

**Oyna butonunu değiştirme örnekleri:**
- Butonun ekrandaki yerini değiştirmek: `baslaAlan` koordinatlarını değiştirin; görsel çizimi de bu Rectangle üzerinden yapıldığı için ikisi birlikte taşınır.
- Butonun boyutunu değiştirmek: `baslaAlan` genişlik/yüksekliğini ve kullanılan PNG'nin görünüşünü kontrol edin.
- Tıklanınca başka işlem yapmak: yalnızca `anaMenuCiz()` içindeki çizimi değil, `mouseClicked()` içindeki `baslaAlan.contains(x, y)` dalını değiştirin.
- İlk açılışta Oyna, sonraki dönüşte Devam Et davranışı: `oyunKaydiVar`, `anaMenuyeDon()` ve `oyunaDevamEt()` akışını birlikte inceleyin.

## 8.2. GamePanel alanlarının görev grupları

`GamePanel.java` 1433 satırlık ana entegrasyon sınıfıdır. Yeni bir davranış eklemeden önce aşağıdaki gruptan doğru başlangıç noktasını bulun.

| Konu | Alan / metot | Yaklaşık satır | Açıklama |
|---|---|---:|---|
| Ekran çözünürlüğü ve oyun zamanlayıcısı | `EKRAN_GENISLIK`, `EKRAN_YUKSEKLIK`, `FPS_ARALIGI` | 24-26 | Pencere içi oyun alanı ve Timer aralığı. Timer 16 ms aralıkla güncelleme çağırır. |
| Sistem nesneleri | `gorseller`, `oyunDurumu`, `diyalogYonetici`, `hikayeAkisi`, `oyuncu` | 28-32 | Oyunun alt sistemleri GamePanel içinde oluşturulur. |
| Harita referansları | `kasaba`, `kasabaDisi`, `aktifHarita`, `aktifIcMekan` | 34-37 | Dış harita ve iç mekân arasında hangi dünyanın etkin olduğunu belirler. |
| Menü buton alanları | `baslaAlan`, `ayarlarAlan`, `cikisAlan` | 41-44 | Fareyle tıklama alanları. |
| Oyun arayüzü durumları | `duraklatildi`, `oyunKaydiVar`, `envanterAcik`, `panoAcik` | 53-64 | Menüye dönme, envanter ve pano görünürlüğü gibi geçici durumlar. |
| Hikâye/kanıt durumları | `anahtarAlindi`, `sifreNotuAlindi`, `kurtTutuklandi`, vb. | 65-76 | Görev koşulları ve oyuncunun topladığı kanıtlar. |
| Envanter ve pano verisi | `envanterEsya`, `panoEsya` | 75-76 | Envanter dinamik liste; pano 10 yuvalı dizi. |
| Yakın etkileşim ve kamera | `yakinBina`, `yakinGiris`, `kameraX`, `kameraY` | 79-84 | Oyuncunun yakındaki binası/girişi ve kamera kaydırması. |
| Başlangıç bağlantıları | `GamePanel()` | 86-99 | Dinleyiciler eklenir, haritalar ve iç mekânlar hazırlanır, kamera güncellenir ve oyun Timer'ı başlatılır. |
| Dış harita tanımları | `haritalariHazirla()` | 101'den itibaren | Kasaba ve kasaba dışı harita, binalar, çarpışma ve giriş alanları. |
| İç mekân tanımları | `icMekanlariHazirla()` | 194'ten itibaren | Odalar, dekorlar, engeller, spawn ve çıkış noktaları. |
| İç mekân bulma/geçiş | `icMekanBul()`, `icMekanaGir()`, `icMekandanCik()` | 267-313 | Hedef odayı bulur, oyuncuyu içeri alır ve dışarı çıkışta konumunu geri yükler. |
| Oyun güncellemesi | `oyunDongusu()` | 314'ten itibaren | Tuş durumuna göre hareket, çarpışma, etkileşim yakınlığı, kamera ve yeniden çizim döngüsü. |
| Kamera | `kamerayiGuncelle()` | 356 | Dış haritada oyuncuyu ekranda takip eden ofsetleri hesaplar. |
| Ekran çizimi | `paintComponent()` | 364 | Swing çizim giriş noktası; aktif ekrana göre ilgili çizim metodunu çağırır. |
| Menü çizimi | `anaMenuCiz()` | 385 | Ana menü arka planı, maskot, başlık ve butonlar. |
| İsim girişi | `isimGirisiCiz()` | 416 | Yeni oyun başlamadan önce oyuncu adının gösterildiği ekran. |
| Bitiş menüsü | `bitisMenusuCiz()` | 431 | Hikâye tamamlandığında gösterilen son ekran. |
| Ayarlar | `ayarlarCiz()` ve yardımcı metotlar | 459-503 | Müzik ve kontrol tercihlerinin çizimi. |
| Oyun dünyası çizimi | `oyunEkraniCiz()` | 504 | Harita/iç mekân, oyuncu, üst arayüz, envanter, pano, diyalog ve G ipucu çizimleri. |
| Piksel arayüz | `pixelPanelCiz()`, `pixelYazi()` | 563-584 | Bej panel ve piksel tarzı metin çizimi. |
| Envanter/pano | `envanterCiz()`, `envanterYuvalariCiz()`, `panoVeEnvanterCiz()` | 585-645 | Eşya yuvaları ve kanıt panosu. |
| Kasa şifresi önizlemesi | `sifreGoruntuleCiz()` | 646 | Envanterden seçilen şifre görselinin büyütülerek gösterilmesi. |
| Etkileşim koşulları | `etkilesimMumkunMu()`, `binaGirisIzinli()`, `alanOyuncuyaYakin()` | 665-695 | G ipucunun ve bina girişinin hangi koşullarda mümkün olduğunu belirler. |
| Hikâye koşulları | `hikayeEtkilesimiMumkunMu()` | 696'den itibaren | Oyuncunun bulunduğu aşamaya göre hikâye etkileşimlerini sınırlar. |
| Diyalog çizimi/metni | `diyalogCiz()`, `metniSatirlaraBol()`, `d()` | 731-775 | Diyalog kutusu, satır kaydırma ve kısa diyalog satırı üretimi. |
| Hikâye diyalogları | `hikayeDiyalogunuBaslat()` | 776-925 | Karakter konuşmaları ve sahne metinleri. Yeni/ değişen diyalog metinleri öncelikle burada aranır. |
| Hikâye etkileşimini başlatma | `hikayeEtkilesimiBaslat()` | 926-941 | Yakındaki karakter/nesne ve mevcut aşamaya göre uygun sahneyi başlatır. |
| Diyalog sonrası olaylar | `diyalogTamamlandi()` | 942-1006 | Diyalog bitince hikâye aşaması ilerletilir, eşya/kapı/karakter durumu güncellenir. |
| Eşya ekleme | `esyaEkle()` | 1007-1010 | Envantere eşya eklemek için kullanılan ortak nokta. |
| Buton çizimi | `butonCiz()` | 1011-1021 | PNG tabanlı butonların ortak çizim metodu. |
| Menüye dönüş ve müzik | `anaMenuyeDon()`, `muzikGuncelle()` | 1022-1056 | Oturumun bellekte korunması, menüye geçiş ve müzik durumunun güncellenmesi. |
| Devam/yeni oyun | `oyunaDevamEt()`, `yeniOyunBaslat()` | 1057-1110 | Ekran durumunun değiştirilmesi ve oyun başlangıç verilerinin hazırlanması. |
| G etkileşimi | `binaEtkilesimi()` | 1111-1134 | Önce hikâye etkileşimini dener; ardından otobüs gibi dış dünya nesnelerini işler. |
| İç mekân G etkileşimi | `icMekanEtkilesimi()` | 1136-1151 | Polis merkezindeki pano ve Vroom ofisindeki kasa paneli. |
| Kurtun ofisten kaldırılması | `kurtuOfistenKaldir()`, `kurtTutuklandi()` | 1153-1165 | Kurt dekorunu ve ona bağlı engeli kaldırır. |
| Klavye girdileri | `keyPressed()`, `keyReleased()`, `keyTyped()` | 1168-1238 | Hareket, G, Enter/Space, Escape ve isim girişi. |
| Fare girdileri | `mouseClicked()` | 1241-1303 | Menü butonları, envanter, pano, kasa ve duraklatma paneli tıklamaları. |
| Kasa arayüzü | `kasaPanelCiz()`, `kodGorunumu()`, `kasaPanelTikla()` | 1305-1373 | Kod panelinin çizimi, girilen kodun görünümü ve tuşların işlenmesi. |
| Envanter/pano tıklamaları | `envanterSlotBul()`, `panoEsyaTikla()` | 1374-1410 | Slot koordinatını bulma ve kanıtı panoya yerleştirme/çıkarma davranışları. |
| Fareyle buton üstü algılama | `mouseMoved()`, `mouseExited()` | 1411-1433 | Menü butonlarının hover durumunu ve yeniden çizimi günceller. |

## 8.3. Sınıf bazında metot rehberi

Aşağıdaki satırlar aynı `Cat-Noir-main` kaynak sürümüne aittir. Bir sınıfın genel davranışını değiştirecekseniz önce o sınıfta, sahneye özgü değerleri değiştirecekseniz `GamePanel` kurulum metotlarında çalışın.

### `Main.java` (28 satır)
- `main()` (13): Swing pencere/uygulama başlangıcı. Pencere oluşturma, başlık, kapatma davranışı ve `GamePanel` ekleme işlemleri burada.

### `Oyuncu.java` (133 satır)
- `hareketEt(dx, dy, Harita)` (27): Dış haritada hareketi ve harita çarpışmasını uygular.
- `hareketEt(dx, dy, IcMekan)` (57): İç mekânda hareketi ve oda engellerini uygular.
- `sinirlaX()` / `sinirlaY()` (79-83): Oyuncunun dünya/oda sınırları içinde kalmasını sağlar.
- `sinirKutusu()` (122): Çarpışma ve yakınlık kontrollerinin kullandığı oyuncu dikdörtgenini verir.
- `ciz()` (95): Oyuncu sprite'ını çizer. Yön/animasyon görseliyle ilgili değişikliklerde bu metodu inceleyin.
- `setKonum()` (129): Harita veya oda geçişlerinde oyuncu konumunu ayarlar.

### `Harita.java` (101 satır)
- `binaEkle()` (24), `engelEkle()` (30): Harita kurulumuna bina ve engel ekler.
- `arkaPlanCiz()` (34): Harita arka plan görselini çizer.
- `binalariCiz()` (43): Binaları oyuncunun önünde/arkasında çizilecek şekilde ayırır.
- `oyuncuDerinliginiAyarla()` (57): Oyuncunun Y konumuna göre bina çizim derinliğini ayarlar.
- `carpisiyor()` (61): Oyuncu alanının harita engelleriyle kesişip kesişmediğini kontrol eder.
- `yakinBinaBul()` / `girisAlaniBul()` (71-90): Yakındaki bina ve kapı giriş alanını bulur.
- `binaAktifYap()` (94): Belirli binanın görünür/aktif durumunu değiştirir.

### `Bina.java` (88 satır)
- `ciz()` (39): Bina sprite'ını çizer.
- `yakinMi()` (47): Oyuncunun bina etkileşim mesafesinde olup olmadığını kontrol eder.
- `getCarpismaAlani()` (54): Görselden bağımsız çarpışma dikdörtgenini verir.
- `girisAlaniIcerisinde()` (66): Oyuncunun kapı giriş alanına girip girmediğini denetler.
- `getTabanY()` (79): Derinlik sıralamasında kullanılan taban Y değerini verir.
- `isAktif()` / `setAktif()` (86-87): Binanın aktiflik durumunu okur/değiştirir.

### `IcMekan.java` (95 satır)
- `dekorEkle()` / `dekorGizle()` (50-55): Odaya dekor ekler veya belirli görseli gizler.
- `engelEkle()` / `engelKaldir()` (59-63): Oda içi çarpışma alanlarını ekler/kaldırır.
- `ciz()` (67): Oda arka planı ve dekorlarını çizer.
- `carpisiyor()` (74): Oyuncu alanının oda engellerine çarpıp çarpmadığını denetler.
- `cikisaYakinMi()` (84): Oyuncunun oda çıkış alanına ulaşıp ulaşmadığını kontrol eder.
- `getBaslangicX/Y()` (91-92): Odaya girişte oyuncunun doğacağı koordinatları verir.
- `getOfsetX/Y()` (93-94): Oda görselinin ekran içinde ortalanacağı ofseti hesaplar.

### `DiyalogYonetici.java` (59 satır)
- `baslat()` (27): Yeni bir diyalog sahnesini ve satırlarını başlatır.
- `aktifMi()` (33): Diyalog açık mı kontrol eder.
- `ilerlet()` (38): Sonraki satıra geçer; sahne tamamlandıysa tamamlanma bilgisini döndürür.
- `getAktifSatir()` / `getAktifSahne()` (48-52): Ekrana çizilecek satır ve sahne adını verir.
- `temizle()` (54): Aktif diyaloğu sıfırlar.

### `HikayeAkisi.java` (42 satır)
- `Asama` enum'u (8): Görevlerin sıralı aşamalarını tanımlar. Aşamaların sırası ve isimleri görev mantığının parçasıdır.
- `getAsama()` (29): Mevcut hikâye aşamasını döndürür.
- `ilerle(beklenen, sonraki)` (31): Yalnızca beklenen aşamadaysa sonraki aşamaya geçer.
- `enAz()` (35): Mevcut aşamanın hedef aşamaya ulaşıp ulaşmadığını kontrol eder.
- `tamamlandiMi()` / `sifirla()` (39-41): Hikâyenin tamamlanma kontrolü ve başlangıca sıfırlama.

### `Gorseller.java` (44 satır)
- `yukle(dosyaAdi)` (14): Görseli yükler ve önbellekten sunar. Yeni PNG'nin yüklenmemesi durumunda önce dosya adı/yolu, sonra kaynak klasör düzeni kontrol edilmelidir.

### `MuzikYonetici.java` (65 satır)
- Müzik başlatma/durdurma ve çalışan `ffplay` sürecini yönetir. Parça isimleri ve harici süreç davranışında bu sınıfı inceleyin. Müzik tercihi `OyunDurumu`, hangi parçanın ne zaman çalacağı ise `GamePanel.muzikGuncelle()` ile ilişkilidir.

### `OyunDurumu.java` (17 satır)
- `Ekran` enum'u (5): `ANA_MENU`, `AYARLAR`, `ISIM_GIRISI`, `OYUN` ekran durumları.
- Getter/setter metotları (11-16): Ekran, müzik ve kontrol tercihlerini okur/yazar.

## 8.4. Sık yapılan değişikliklerde izlenecek yol

| Yapılacak değişiklik | İlk bakılacak yer | Birlikte kontrol edilecek yerler |
|---|---|---|
| Oyna butonunu taşımak/büyütmek | `GamePanel.baslaAlan` | `anaMenuCiz()`, `mouseClicked()` |
| Menüde Oyna yerine Devam Et göstermek | `anaMenuCiz()` | `oyunKaydiVar`, `anaMenuyeDon()`, `oyunaDevamEt()` |
| Yeni harita veya bina eklemek | `haritalariHazirla()` | `Harita`, `Bina`, `binaGirisIzinli()`, `icMekanaGir()` |
| Binanın duvar/çarpışma alanını düzeltmek | `haritalariHazirla()` içindeki ilgili `engelEkle`/bina alanı | `Bina.getCarpismaAlani()`, `Oyuncu.hareketEt()` |
| Binanın kapısından içeri girilmesini düzeltmek | `haritalariHazirla()` içindeki giriş alanı | `girisAlaniBul()`, `binaGirisIzinli()`, `icMekanaGir()` |
| Yeni iç mekân eklemek | `icMekanlariHazirla()` | `IcMekan`, `icMekanBul()`, `icMekanaGir()`, `icMekandanCik()` |
| Oda içi mobilya/dekor eklemek | `icMekanlariHazirla()` | `IcMekan.dekorEkle()` ve çizim sırası |
| Oda içinde yürünebilir alanı düzeltmek | `icMekanlariHazirla()` | `IcMekan.engelEkle()`/`engelKaldir()`, `Oyuncu.hareketEt()` |
| Odaya giriş spawn noktasını değiştirmek | `icMekanlariHazirla()` içindeki başlangıç X/Y | `IcMekan.getBaslangicX/Y()`, `icMekanaGir()` |
| Oda çıkışını değiştirmek | `icMekanlariHazirla()` içindeki çıkış alanı | `IcMekan.cikisaYakinMi()`, `icMekandanCik()` |
| Karakterin hızını veya hareketini değiştirmek | `Oyuncu.java` | `oyunDongusu()`, klavye tuş durumları |
| Kedi yön sprite'ını değiştirmek | `Oyuncu.ciz()` | Hareket yönünün nerede saklandığı ve sprite dosya adları |
| Yeni G etkileşimi eklemek | `binaEtkilesimi()` veya `icMekanEtkilesimi()` | `keyPressed()`, `etkilesimMumkunMu()`, ekrandaki G ipucu |
| G ipucunun görünme koşulunu değiştirmek | `etkilesimMumkunMu()` ve `oyunEkraniCiz()` | `binaEtkilesimi()`, `icMekanEtkilesimi()` |
| Yeni diyalog metni eklemek | `hikayeDiyalogunuBaslat()` | `hikayeEtkilesimiBaslat()`, `diyalogTamamlandi()` |
| Diyalog bitince görev ilerletmek | `diyalogTamamlandi()` | `HikayeAkisi.Asama`, `hikayeEtkilesimiBaslat()` |
| Yeni görev aşaması eklemek | `HikayeAkisi.Asama` | Tüm aşama karşılaştırmaları ve `diyalogTamamlandi()` |
| Envantere yeni eşya eklemek | `esyaEkle()` çağrısının yapıldığı olay | `envanterCiz()`, `mouseClicked()`, eşya görsel adı |
| Pano yuvası/kanıt davranışını değiştirmek | `panoVeEnvanterCiz()`, `panoEsyaTikla()` | `panoEsya[]`, `envanterEsya` |
| Kasa şifre panelini değiştirmek | `kasaPanelCiz()`, `kasaPanelTikla()` | `icMekanEtkilesimi()`, `diyalogTamamlandi()` ve kasa görevi koşulları |
| Müzik dosyasını veya davranışını değiştirmek | `muzikGuncelle()` | `MuzikYonetici.java`, `OyunDurumu.isMuzikAcik()` |
| Yeni ayar seçeneği eklemek | `OyunDurumu.java` ve `ayarlarCiz()` | `mouseClicked()`, gerekiyorsa klavye/oyun davranışı |

## 8.5. Bir değişiklikte izlenecek kontrol zinciri

Özellikle `GamePanel` üzerinde değişiklik yaparken yalnızca ekranda görünen kısmı düzeltmek yeterli olmayabilir. Aynı davranışın çizim, girdi ve oyun mantığı tarafları birbirine bağlıdır.

1. **Veri/koordinat:** Nesnenin konumu, alanı, aktiflik durumu veya hikâye koşulu nerede tanımlanıyor?
2. **Çizim:** Görsel hangi metot tarafından çiziliyor? Çizim alanı ve kamera/ofset hesaba katılıyor mu?
3. **Girdi:** Klavye veya fare olayı hangi metotta yakalanıyor?
4. **Mantık:** Etkileşim gerçekleşince hangi durum değişkeni, liste, enum veya harita güncelleniyor?
5. **Geçiş:** İşlemden sonra oyuncu, kamera, ekran veya hikâye hangi duruma geçiyor?
6. **Regresyon:** Önceki ve sonraki görev aşamaları, diğer odalar ve menü akışı hâlâ çalışıyor mu?

Örnek: Bir bina kapısının yerini değiştirmek için yalnızca bina PNG'sini taşımayın. Binanın çizim alanı, çarpışma alanı, giriş alanı ve hedef iç mekân bağlantısını birlikte kontrol edin. Benzer şekilde Oyna butonunda görsel çizimi ile fare tıklama dikdörtgeni aynı alanı temsil etmelidir.

## 8.6. Belgeyi güncel tutma kuralı

- Yeni Java sınıfı eklendiğinde 2. bölümdeki sınıf tablosuna ve 8.3 bölümüne eklemelisiniz.
- Yeni `GamePanel` metodu eklendiğinde 8.2 tablosuna ve ilgili değişiklik yoluna ekleyin!!!
- Metot adı değiştiğinde bu belgede aratıp tüm eski adları güncelleyin.
- Satır numaraları değiştiğinde güncelleyin; fakat açıklamaları metot isimlerine göre tutun.
- Yeni harita, iç mekân, etkileşim veya görev eklendiğinde hem kurulum noktası hem de test kontrol listesi güncellenmeli.
- Bir özellik tamamlanmadıysa tamamlanmış gibi yazmayın; “planlandı”, “kısmen mevcut” veya “uygulandı” durumunu açıkça belirtin.

<sub>Herkese kolay gelsin. -ST</sub>
