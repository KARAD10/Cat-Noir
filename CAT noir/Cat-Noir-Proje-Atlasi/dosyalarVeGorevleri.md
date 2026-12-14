# Cat Noir Dosyaları ve Görevleri

Bu belge, Cat Noir içindeki mevcut proje yapısının atlasıdır.

Amaç, bir dosyanın ne işe yaradığını, hangi sınıflara/verilere bağlı olduğunu ve oyunda hangi akışın nereden yönetildiğini açıklamaktır.

>>> Önemli kısımlardan biri --> Bu harita mevcut kaynak kodun yapısını açıklar. Kodda bulunmayan veya henüz kalıcı dosyaya kaydedilmeyen özellikleri varmış gibi göstermez.

## 1. Projenin genel yapısı

```text
Cat-Noir-main/
├── src/GameFiles/       Java kaynak kodları
├── png/                 Oyun görselleri ve arayüz görselleri
├── muzik/               Arka plan müzikleri
├── README.md            Projeyi çalıştırma ve genel açıklama
├── oyunHakkinda.md      Oyunun konusu ve kapsamı
├── proje gereksinimleri.md
├── notlar.md
├── MENU_GUNCELLEME.txt
├── GELISTIRME_NOTLARI.txt
├── KAPI_GECIS_NOTLARI.md
├── IC_MEKNALAR_NOTU.md
└── IC_MEKAN_DUZENLEMESI_NOTU.md
```

Oyunun çalışması için ana Java paketi `GameFiles`'tır. Başlangıç sınıfı `Main.java`, oyunun büyük bölümünü yöneten sınıf ise `GamePanel.java`'dır.

## 2. Java dosyaları | görevleri ve bağımlılıkları

### `Main.java` --> Programın giriş noktası

**Ne yapar?**
- Java uygulamasını başlatır.
- Swing penceresini (`JFrame`) oluşturur.
- `GamePanel` nesnesini pencerenin içerik alanına yerleştirir.
- Pencere boyutunu, konumunu ve kapatma davranışını ayarlar.
- Program kapanırken `MuzikYonetici.kapat()` çağrısını çalıştırır.

**Neye bağlıdır?**
- `GamePanel`: Oyunun ekrana çizilen ve kullanıcı girdilerini alan ana paneli.
- `MuzikYonetici`: Program kapanırken arka plan müziği sürecini kapatır.
- Java Swing (`JFrame`, `SwingUtilities`, `WindowConstants`).

**Ne zaman değiştirilir?**
- Pencerenin açılma davranışı, pencere başlığı veya başlangıç kurulumu değişecekse.

### `GamePanel.java` –-> Oyunun ana kontrol merkezi

Bu projedeki en önemli ve en fazla sorumluluğa sahip sınıftır. Menü, oyun döngüsü, çizim, harita geçişi, etkileşimler, envanter, pano, kasa, diyaloglar ve hikâye aşamalarının birbirine bağlanması burada yapılır.

**Başlıca sorumlulukları**
- Ana menüyü, ayarlar ekranını ve oyun sonu/teşekkür ekranını çizer.
- Oyun döngüsünü ve yaklaşık 60 FPS zamanlayıcıyı yönetir.
- Klavye ve fare girdilerini işler.
- Oyuncu hareketini, kamera konumunu ve harita/oda geçişlerini koordine eder.
- Yakındaki bina veya hikâye etkileşimini kontrol eder.
- Diyalogları başlatır ve bitince hikâye aşamasını ilerletir.
- Envanter, kanıt panosu, eşya büyütme ve kasa arayüzünü yönetir.
- Müzik için doğru parçayı seçip müzik yöneticisine bildirir.
- Yeni oyun, devam etme ve ana menüye dönme işlemlerini yönetir.

**Önemli alanlar**
- `gorseller`: PNG'leri yükleyen `Gorseller` nesnesi.
- `oyunDurumu`: Ekran türü, müzik tercihi ve kontrol tercihi.
- `diyalogYonetici`: O anda gösterilen diyalog satırları.
- `hikayeAkisi`: Hikâyenin hangi aşamada olduğunu tutar.
- `oyuncu`: Dedektif kedinin konumu ve hareketi.
- `kasaba`, `kasabaDisi`: Dış dünya haritaları.
- `aktifHarita`: Şu anda kullanılan dış harita.
- `aktifIcMekan`: Oyuncu bir binanın içindeyse o oda; dışarıdaysa `null`.
- `envanterEsya`: Oyuncunun taşıdığı PNG eşya adları.
- `panoEsya`: Panoya yerleştirilmiş eşya adları.
- `anahtarAlindi`, `sifreNotuAlindi`, `kurtTutuklandi`: İlgili hikâye/eşya durumları.
- `oyunKaydiVar`: Bu oturumda devam edilebilecek oyun ilerlemesi bulunup bulunmadığını belirtir.

**Önemli metotlar**
- `haritalariHazirla()`: Kasaba ve kasaba dışı binaları/engelleri oluşturur.
- `icMekanlariHazirla()`: Kafe, ev, karakol, market, ofis ve depo gibi iç mekânları kurar.
- `oyunDongusu()`: Her karede hareket, kamera, etkileşim ve yeniden çizim işlerini yürütür.
- `paintComponent(...)`: Aktif ekranı ve oyun dünyasını çizer.
- `anaMenuCiz(...)`, `ayarlarCiz(...)`, `bitisMenusuCiz(...)`: Menü ekranları.
- `oyunEkraniCiz(...)`: Haritayı, kediyi, UI'ı ve oyun içi pencereleri çizer.
- `hikayeEtkilesimiMumkunMu()`: Mevcut hikâye aşamasında hangi karakterle/nesneyle konuşulabileceğini belirler.
- `hikayeDiyalogunuBaslat()`: Her hikâye aşamasının konuşma satırlarını tanımlar.
- `hikayeEtkilesimiBaslat()`: Yakınlık ve aşama kontrollerinden sonra diyaloğu başlatır.
- `diyalogTamamlandi(...)`: Diyalog bitince ödül, eşya veya sonraki hikâye aşamasını işler.
- `binaEtkilesimi()`: G tuşuyla bina/otobüs/oda içi etkileşimlerini başlatır.
- `icMekanEtkilesimi()`: Karakol panosu ve ofis kasası gibi iç mekân etkileşimlerini kontrol eder.
- `envanterCiz(...)`, `panoVeEnvanterCiz(...)`: Envanter ve pano arayüzleri.
- `kasaPanelCiz(...)`, `kasaPanelTikla(...)`: Kasa şifre ekranı ve sayı girişleri.
- `anaMenuyeDon()`: Oyun nesnelerini sıfırlamadan ana menü ekranına döner.
- `oyunaDevamEt()`: Aynı çalışan oturumdaki ilerlemeyi sürdürür.
- `yeniOyunBaslat()`: Hikâye, oyuncu, envanter ve ilgili etkileşim durumlarını sıfırlar.

**Bağımlılık ilişkisi**
`GamePanel`, diğer oyun sınıflarının çoğunu kullanır: `Gorseller`, `OyunDurumu`, `DiyalogYonetici`, `HikayeAkisi`, `Oyuncu`, `Harita`, `Bina`, `IcMekan` ve `MuzikYonetici`.

> Bir hikâye olayı, etkileşim mesafesi, UI davranışı veya görev kilidi değiştirilecekse ilk bakılacak dosya genellikle `GamePanel.java`'dır. Ancak çizim/çarpışma gibi temel sınıf davranışları ilgili sınıfta tutulmalıdır.

### `Oyuncu.java` –-> Dedektif kedinin hareketi

**Ne yapar?**
- Kedinin dünya koordinatlarını (`x`, `y`) saklar.
- Yürüme hızını ve yönünü yönetir.
- `kediIdle.png`, `kediadim1.png`, `kediadim2.png` görselleriyle yürüme/boşta durma animasyonunu oluşturur.
- Sola bakarken karakter görselini yatay çevirir.
- Oyuncunun çarpışma/sınır kutusunu üretir.
- Hareketi yatay ve dikey ayrı deneyerek duvar kenarında kaymayı sağlar.

**Neye bağlıdır?**
- `Harita`: Dış haritadaki engellerle çarpışma kontrolü.
- `Gorseller`: Kedi animasyon PNG'lerini yükler.
- `GamePanel`: Hareket girdilerini ve aktif haritayı sağlar; oyuncuyu çizer.

**Ne zaman değiştirilir?**
- Hız, animasyon hızı, yön, karakter boyutu veya oyuncu çarpışma kutusu değişecekse.

### `Harita.java` –-> Dış dünya haritası

**Ne yapar?**
- Haritanın adını ve arka plan PNG'sini tutar.
- Haritaya `Bina` nesneleri ekler.
- Elle tanımlanan engel dikdörtgenlerini saklar.
- Arka planı ve binaları çizer.
- Oyuncunun bina/engel çarpışmasını kontrol eder.
- Oyuncuya yakın binayı veya bina giriş alanını bulur.
- Binaların oyuncunun önünde/arkasında çizilmesini ayak Y koordinatına göre ayarlar.
- Bir binayı hikâyeye göre aktif/pasif yapabilir.

**Neye bağlıdır?**
- `Bina`: Harita üzerindeki her bina, otobüs veya geçiş nesnesi.
- `Gorseller`: Arka plan ve bina görselleri.
- `Oyuncu`: Çarpışma ve derinlik için oyuncu sınır kutusu/ayak Y değeri.
- `GamePanel`: Haritayı kurar, aktif haritayı seçer ve çizim sırasını çağırır.

### `Bina.java` –-> Harita üzerindeki tek bir yapı veya geçiş

**Ne yapar?**
- Bina adı, PNG adı, konum ve boyut bilgisini tutar.
- Hedef harita adını saklar.
- Aktif/pasif durumunu yönetir.
- Görselin çizilip çizilmeyeceğini belirler.
- Bina gövdesi ve giriş/kapı alanı için dikdörtgenler oluşturur.
- Oyuncu yakında mı veya giriş alanında mı kontrol eder.
- Görselin taban Y değerini derinlik sıralamasına verir.

**Neye bağlıdır?**
- `Gorseller`: Bina PNG'si.
- `Harita`: Binaları listeler, çizer ve çarpışma sorgusu yapar.
- `GamePanel`: Binanın hikâye kilidini ve hedef haritaya geçişini yönetir.

### `IcMekan.java` –-> Bina içi oda düzeni

**Ne yapar?**
- İç mekânın adını, arka plan görselini, genişlik/yüksekliğini ve giriş/çıkış konumlarını tutar.
- Odaya dekor PNG'leri ekler.
- Dekorları gizleyebilir veya görünür listeden kaldırabilir.
- İç mekân engellerini ekler/kaldırır.
- Oyuncunun oda içindeki çarpışmasını ve çıkış alanına yakınlığını kontrol eder.
- Dekorları arka plan üzerine çizer.

**Neye bağlıdır?**
- `Gorseller`: Oda arka planı ve dekor PNG'leri.
- `GamePanel`: Oda nesnelerini oluşturur, oyuncuyu içeri/dışarı taşır ve etkileşimleri yönetir.
- `Oyuncu`: Oda içi çarpışma kutusu ve çıkış kontrolü.

### `Gorseller.java` –-> Görsel yükleme ve önbellek

**Ne yapar?**
- `png/` klasöründeki görselleri yükler.
- Bir görsel bir kez yüklendikten sonra `HashMap` içinde tutar; tekrar tekrar diskten okunmasını önler.
- Önce classpath içindeki `/png/...` kaynağını, bulunamazsa çalışma klasöründeki `png/` dizinini kontrol eder.
- Arşivde özel kodlanmış iki dosya adı için eşleştirme yapar: `babaninNotu2.png` ve `tavsaninNotu2.png`.

**Neye bağlıdır?**
- `png/` klasöründeki dosya adlarına.
- `GamePanel`, `Oyuncu`, `Harita`, `Bina` ve `IcMekan` tarafından kullanılır.

**Dikkat:** PNG dosyasını yeniden adlandırırsan Java kodundaki ilgili dosya adı da aynı şekilde güncellenmelidir.

### `DiyalogYonetici.java` –-> Diyalog satırlarının sıralanması

**Ne yapar?**
- Bir konuşmayı `Satir` nesnelerinden oluşan liste olarak saklar.
- Her satır için konuşmacı ve metin tutar.
- Aktif konuşmanın adını/sahne kimliğini saklar.
- ENTER veya SPACE ile sonraki satıra geçer.
- Konuşma bittiğinde aktif durumu temizler.

**Neye bağlıdır?**
- Diyalog içeriklerini `GamePanel.hikayeDiyalogunuBaslat()` tanımlar.
- `GamePanel` aktif satırı çizdirir ve diyalog bittiğinde `diyalogTamamlandi(...)` metodunu çağırır.

**Önemli ayrım:** `DiyalogYonetici` hikâyenin hangi sırada ilerleyeceğine karar vermez; yalnızca kendisine verilen konuşmayı satır satır oynatır. Hikâye sırası `HikayeAkisi` ve `GamePanel` tarafından yönetilir.

### `HikayeAkisi.java` –-> Ana görev sırası ve aşama kilitleri

**Ne yapar?**
Hikâyeyi bir `Asama` enum değeriyle temsil eder. Mevcut aşamalar:

1. `KOMSU_1`
2. `KOMSU_2`
3. `TAVSAN_SIPARIS`
4. `TEMIZLIKCI_ILK`
5. `TAVSAN_SORGU`
6. `KASIYER`
7. `TEMIZLIKCI_SON`
8. `POLIS`
9. `VROOM`
10. `TELSIZ`
11. `DESTEK`
12. `KASA_SIFRE`
13. `KASA_ANAHTAR`
14. `DEPO`
15. `COCUKLARI_KURTAR`
16. `TAMAMLANDI`

- `ilerle(beklenen, sonraki)`: Yalnızca beklenen aşama aktifse bir sonraki aşamaya geçer.
- `enAz(hedef)`: Mevcut aşamanın hedef aşamaya ulaşıp ulaşmadığını ordinal sıralamayla kontrol eder.
- `tamamlandiMi()`: Oyunun tamamlanıp tamamlanmadığını söyler.
- `sifirla()`: Yeni oyun başlatılırken ilk aşamaya döner.

**Neye bağlıdır?**
- `GamePanel`: Etkileşimlerin açılmasını, diyalogların başlamasını ve diyalog bitişinde aşama ilerlemesini yönetir.

**Dikkat:** Yeni bir görev aşaması eklenecekse enum sırası ve `GamePanel` içindeki aşama kontrolleri birlikte güncellenmelidir. `ordinal()` karşılaştırmaları kullanıldığı için enum elemanlarının sırası oyun davranışını etkiler.

### `OyunDurumu.java` –-> Ekran ve kullanıcı tercihleri

**Ne yapar?**
- Ekranın `ANA_MENU`, `AYARLAR` veya `OYUN` olduğunu tutar.
- Müzik açık/kapalı tercihini saklar.
- WASD veya ok tuşlarıyla kontrol tercihini saklar.

**Neye bağlıdır?**
- `GamePanel`: Menü geçişlerinde ve klavye/fare girdilerinde okur/günceller.
- `MuzikYonetici`: Müzik tercihi kapalıysa müziği durdurur.

**Not:** Bu sınıfın mevcut hali tercihleri yalnızca çalışan uygulama belleğinde tutar; ayarları diske kalıcı olarak yazan bir dosya sistemi içermez.

### `MuzikYonetici.java` –-> Arka plan müziği

**Ne yapar?**
- `muzik/` klasöründeki MP3 dosyasını `ffplay` adlı harici programla çalar.
- Aynı parçanın gereksiz yere yeniden başlatılmasını önler.
- Müzik kapatılırsa oynatıcı sürecini durdurur.
- Program kapanırken oynatıcıyı kapatır.

**Neye bağlıdır?**
- `muzik/` klasöründeki MP3 dosyaları.
- Sistemde `ffplay` komutunun bulunması (genellikle FFmpeg paketiyle gelir).
- `GamePanel`: Aktif ekran/harita/iç mekâna göre parça seçer ve müzik açık tercihini gönderir.
- `Main`: Uygulama kapanırken `kapat()` çağırır.

**Müzik dosyaları**
- `muzikGirisEkrani.mp3`
- `muzikKasaba1.mp3`
- `muzikKasaba2.mp3`
- `MuzikKafe.mp3`
- `MuzikSupermarket.mp3`
- `MuzikOfis.mp3`
- `MuzikDepo.mp3`

## 3. Ana sınıfların birbirine bağlanma haritası

```text
Main
 ├── JFrame oluşturur
 ├── GamePanel oluşturur
 └── kapanışta MuzikYonetici.kapat()

GamePanel
 ├── OyunDurumu
 │    └── ANA_MENU / AYARLAR / OYUN, müzik, kontrol tercihi
 ├── Oyuncu
 │    └── hareket, yön, animasyon, çarpışma kutusu
 ├── Harita
 │    └── Bina listesi, arka plan, engeller, derinlik
 │         └── Bina
 ├── IcMekan
 │    └── oda arka planı, dekorlar, engeller, çıkış
 ├── Gorseller
 │    └── png/ dosyalarını yükler ve önbelleğe alır
 ├── DiyalogYonetici
 │    └── konuşma satırlarını sırayla gösterir
 ├── HikayeAkisi
 │    └── görev aşamasını ve kilitleri tutar
 └── MuzikYonetici
      └── muzik/ MP3 dosyalarını çalar
```

## 4. Oyun akışında hangi dosyaya bakılır?

| Oyunda değiştirmek istediğin şey | Öncelikle bakılacak dosya |
|---|---|
| Ana menü, teşekkür ekranı, ayarlar | `GamePanel.java`, `OyunDurumu.java` |
| Menü butonlarının konumu ve tıklama alanları | `GamePanel.java` |
| Diyalog metinleri | `GamePanel.java` içindeki `hikayeDiyalogunuBaslat()` |
| Diyalog satırlarının ilerlemesi | `DiyalogYonetici.java` |
| Görev sırası ve kilitler | `HikayeAkisi.java` + `GamePanel.java` |
| Karakterin konumu, hızı, animasyonu | `Oyuncu.java` |
| Dış harita binaları ve engeller | `GamePanel.haritalariHazirla()` + `Harita.java` |
| Bina giriş alanı ve görsel tabanı | `Bina.java` |
| İç mekân dekorları ve duvarları | `GamePanel.icMekanlariHazirla()` + `IcMekan.java` |
| PNG yükleme veya eksik görsel | `Gorseller.java` + `png/` |
| Envanter ve eşya büyütme | `GamePanel.java` |
| Kanıt panosu | `GamePanel.java` |
| Kasa şifre ekranı ve 435 kontrolü | `GamePanel.java` |
| Müzik seçimi ve çalma | `GamePanel.java` + `MuzikYonetici.java` |
| Oyunun bitiş koşulu ve kredi ekranı | `HikayeAkisi.java` + `GamePanel.java` |

## 5. PNG dosyalarının gruplara göre anlamı

PNG'ler Java sınıfı değildir; oyunun kullandığı görsel varlıklardır. Hangi görselin nerede çizildiğini Java kodu belirler.

### Ana menü ve UI
- `girissayfabg.png`: Menü arka planı.
- `girissayfasikedimaskot.png`: Menüdeki kedi maskotu.
- `oynaBtn.png`, `devamBtn.png`, `ayarlarBtn.png`, `cikisBtn.png`: Menü butonları.
- `menu.png`: Ayarlar ekranının sol parşömen/panel görseli.
- `cantaBtn.png`, `ayarlarIcon.png`: Oyun içi envanter ve ayarlar simgeleri.
- `inventory.png`: Envanter penceresinin görseli.
- `menuBtn.png`: Oyun içi menüye dönüş butonu.
- `Btn.png`: Genel buton görseli; kullanımı ilgili çizim koduna bağlıdır.

### Oyuncu
- `kediIdle.png`: Boşta durma.
- `kediadim1.png`, `kediadim2.png`: Yürüme animasyonu.

### Dış haritalar ve bina görselleri
- `kasaba.png`, `Kasabanindisi.png`: Dış harita arka planları.
- `ev1Btn.png`, `ev3Btn.png`, `cocuguneviBtn.png`: Evler.
- `kafebinasi.png`, `marketbinasiBtn.png`, `polisbinasiBtn.png`: Kasaba binaları.
- `ofisBtn.png`, `depobinasiBtn.png`: Vroom ofisi ve depo.
- `otobusBtn.png`: Haritalar arası geçiş.
- `gemiBtn.png`: İskele/gemi geçişi.
- `sar#U0131kamyon.png`: Sarı kamyon görseli.

### İç mekân arka planları
- `kafeHarita.png`
- `cocugunevHarita.png`
- `polisHarita.png`
- `marketHarita.png`
- `ofisHarita.png`
- `depoHarita.png`

### Karakterler ve konuşma görselleri
- `tavsanBtn.png`, `temizlikciBtn.png`, `kasiyerBtn.png`
- `polis1Btn.png`, `polis2Btn.png`, `sekreterBtn.png`
- `kurtBtn.png`
- `tavsanBubble.png`, `temizlikciBubble.png`, `kasiyerBubble.png`
- `polis1Bubble.png`, `polis2Bubble.png`, `sekreterBubble.png`, `kediBubble.png`

### Deliller, envanter ve görev nesneleri
- `komsununNotu.png`
- `garsonunNotu.png`
- `babaninNotu1.png`, `babaninNotu2.png`
- `tavsaninNotu1.png`, `tavsaninNotu2.png`
- `kamerakaydi1.png`, `kamerakaydi2.png`
- `cocuguncizimi.png`, `cocuguncizimiBtn.png`
- `cocugunoyuncagiBtn.png`
- `kasasifre.png`, `kasasifreBtn.png`
- `AnahtarBtn.png`
- `kasaBtn.png`
- `Pano.png`, `panoBtn.png`

### Depodaki çocuklar
- `cocuk1.png`, `cocuk2.png`, `cocuk3.png`, `cocuk4.png`

> Görselin projede bulunması, şu anda mutlaka ekranda kullanıldığı anlamına gelmez. Gerçek kullanım yeri `GamePanel`, `Harita` veya `IcMekan` içindeki görsel adının çağrıldığı koddur.

## 6. Hikâye ve oyun mekaniği akışı

`HikayeAkisi.Asama` sırası, ana görev akışının temelidir. `GamePanel` bu aşamaya göre hangi karakterin/nesnenin etkileşime açık olacağını belirler.

```text
KOMSU_1
  ↓
KOMSU_2
  ↓
TAVSAN_SIPARIS
  ↓
TEMIZLIKCI_ILK
  ↓
TAVSAN_SORGU
  ↓
KASIYER
  ↓
TEMIZLIKCI_SON
  ↓
POLIS
  ↓
VROOM
  ↓
TELSIZ
  ↓
DESTEK
  ↓
KASA_SIFRE
  ↓
KASA_ANAHTAR
  ↓
DEPO
  ↓
COCUKLARI_KURTAR
  ↓
TAMAMLANDI
```

*Akışın kod tarafındaki karşılığı=*
1. Yakınlık alanları `hikayeEtkilesimiMumkunMu()` içinde kontrol edilir.
2. G girdisi `keyPressed()` üzerinden `binaEtkilesimi()` metoduna gider.
3. Hikâye etkileşimi uygunsa `hikayeEtkilesimiBaslat()` ilgili diyalogu başlatır.
4. Diyalog satırları `DiyalogYonetici` tarafından ilerletilir.
5. Son satır tamamlanınca `diyalogTamamlandi(sahne)` çalışır.
6. Bu metot `HikayeAkisi.ilerle(...)` çağrılarıyla sıradaki aşamaya geçer; gerekirse envantere eşya ekler veya harita/oda durumunu değiştirir.

## 7. Envanter, pano ve kasa arasındaki ilişki

### Envanter
- Eşyaların dosya adları `GamePanel.envanterEsya` listesinde tutulur.
- PNG'nin kendisi kopyalanmaz; yalnızca dosya adı saklanır.
- Çizim sırasında `Gorseller` ilgili PNG'yi yükler.
- Eşyaya tıklama `sifreIncelemede` ve `incelenenEsya` alanlarıyla büyütülmüş görüntüyü açar.
- ESC ile büyütülmüş görüntü kapatılır.

### Kanıt panosu
- Panodaki yerler `panoEsya` dizisinde tutulur.
- Envanterden panoya aktarırken eşya envanter listesinden çıkarılır ve ilk boş pano yuvasına eklenir.
- Panodaki eşyaya tekrar tıklanırsa envantere geri alınabilir.
- Polis aşamasında ilk hatırlatma diyaloğundan sonra ana polis konuşması, `envanterEsya` boş olduğunda açılır.

### Kasa
- Kasa arayüzü `GamePanel.kasaPanelCiz()` ile çizilir.
- Sayı butonları `kasaPanelTikla()` ile işlenir.
- En fazla üç rakam girilebilir.
- Doğru kod `435`'tir.
- Kod doğruysa `AnahtarBtn.png` envantere eklenir ve hikâye `DEPO` aşamasına ilerler.
- `kasasifre.png` telsiz/polis diyaloğu tamamlandığında envantere eklenir; kasa panelini açmadan önce incelenebilir.

## 8. Kayıt ve devam etme: mevcut sınır

Mevcut devam sistemi **uygulama açık kaldığı sürece bellekteki oyun nesnelerini korur**:
- Ana menüye dönünce `anaMenuyeDon()` harita, oyuncu konumu, hikâye aşaması ve envanteri sıfırlamaz.
- `oyunaDevamEt()` aynı `GamePanel` nesnelerindeki durumu sürdürür.
- `yeniOyunBaslat()` oyun durumunu sıfırlar.

Ancak mevcut kaynaklarda oyunun konumunu, envanterini ve hikâye aşamasını bilgisayara kalıcı yazan bir `oyun_kaydi.txt`, JSON veya benzeri kayıt/yükleme sistemi bulunmuyor. Uygulama tamamen kapatılırsa bellekteki ilerleme kaybolur.

## 9. Yeni geliştirme yaparken güvenli çalışma sırası !!!!!!!!!! **ÖNEMLİ**

1. Değişiklikten önce ilgili `.java` dosyasının yedeğini al.
2. Önce davranışın hangi sınıfa ait olduğunu bu haritadan bul.
3. Hikâye kilidi değişiyorsa yalnızca diyalog metnini değil, `HikayeAkisi` ve `GamePanel` koşullarını da kontrol et.
4. Yeni PNG ekliyorsan `png/` klasörüne koy ve kodda dosya adını birebir eşleştir.
5. İç mekân dekoru/duvarı değiştiriyorsan çizim ve çarpışma alanını birlikte kontrol et.
6. Temiz derleme yap:
   ```bash
   rm -rf out
   mkdir -p out
   javac -encoding UTF-8 -d out src/GameFiles/*.java
   java -cp out:. GameFiles.Main
   ```
7. İlgili akışı oyunda test et. Derlemenin başarılı olması, etkileşimin oyun içinde doğru konumda çalıştığını tek başına kanıtlamaz.

## 10. Bir hata çıktığında nereden başlanmalı:

- **PNG görünmüyorsa:** Dosya adı, büyük/küçük harf, `Gorseller.java` ve `png/` klasörü.
- **Kedi duvardan geçiyorsa:** `Oyuncu.java`, `Harita.java` veya `IcMekan.java` çarpışma alanları.
- **Bina kapısı çalışmıyorsa:** `Bina.java` giriş alanı ve `GamePanel` kapı geçiş kontrolü.
- **G kutusu görünmüyorsa:** `GamePanel.etkilesimMumkunMu()` ve `hikayeEtkilesimiMumkunMu()`.
- **Diyalog başlamıyorsa:** Hikâye aşaması, karakterin etkileşim dikdörtgeni ve `hikayeEtkilesimiBaslat()`.
- **Diyalog bitince görev ilerlemiyorsa:** `diyalogTamamlandi(...)` içindeki sahne adı ve `HikayeAkisi.ilerle(...)`.
- **Eşya envantere gelmiyorsa:** `esyaEkle(...)` çağrısı ve ilgili diyalog tamamlanma durumu.
- **Kasa açılmıyorsa:** `KASA_SIFRE` aşaması, kasa etkileşim dikdörtgeni ve `kasaPanelTikla()`.
- **Müzik çalmıyorsa:** `MuzikYonetici.java`, MP3 dosya yolu ve sistemde `ffplay`.
- **Menüde yanlış buton görünüyorsa:** `anaMenuCiz()`, `bitisMenusuCiz()` ve `mouseClicked()`.

---> bunları bilmek her türlü hatayı düzeltecektir. Son olarak, her şeye karşın hazırlıklı olmak ve hızlı toparlama yapabilmek için 2 adet farklı Cat Noir klasörü ve bunların içinde 2 adet farklı Cat-Noir-main oyun klasörü kurulması, güncellemelerin artırımlı (birinde hata alınması halinde hemen yedek/eski oyuna dönülebilmesi için) devam ettirilmesini öneririm.

`GamePanel` oyunun recruiter'ı. Çoğu işlemlerimiz orada yer alıyor, diğer dosyalar oradan bilgi alıp derleme yapıyor. Duvarlardan diyaloglara her etken burada yer alıyor, büyük ihtimalle frontend kısmı da buradan başka bir yere dağılmayacaktır zaten.

Diğer sınıflar belirli işleri üstlenir. Yeni özellik eklerken mümkün olduğunca ilgili işi kendi sınıfında tutmak, `GamePanel`'in daha da büyüyüp yönetilmesi zor bir dosyaya dönüşmesini engeller.

>>> Okuduğunuz için teşekkür, çalışmanızda kolaylıklar dilerim.
