# GamePanel.java — Oyunun ana kontrol merkezi

**Kaynak:** `src/GameFiles/GamePanel.java` · 1433 satır

Bu dosya menüleri, isim girişini, oyun döngüsünü, çizimi, klavye/fare girdisini, diyalogları, hikâye tetiklerini, envanteri, kanıt panosunu, kasayı, harita geçişlerini ve müziğin hangi parçayı çalacağını koordine eder. Bu nedenle dosyanın tamamını tek bir metot gibi okumak yerine aşağıdaki bölümlere ayır.

## 1. Paketler, importlar ve sınıf tanımı — 1-23

- 1: Sınıf `GameFiles` paketindedir.
- 3-11: Grafik çizimi, renk, boyut, yazı tipi, resim, dikdörtgen ve çizim ayarları için AWT sınıfları alınır.
- 12-16: Klavye, fare tıklaması ve fare hareketi olayları için dinleyici sınıfları alınır.
- 17-18: Liste ve ArrayList koleksiyonları alınır.
- 19-20: Swing paneli ve Timer alınır.
- 23: `GamePanel`, `JPanel` sınıfından miras alır (`extends`) ve klavye/fare dinleyicisi arayüzlerini uygular (`implements`).

**extends:** Bir sınıfın başka sınıfın özelliklerinden yararlanmasıdır. Burada GamePanel bir Swing panelidir.

**implements:** Sınıfın belirtilen arayüzlerin istediği metotları sağlamasıdır. `KeyListener`, `MouseListener` ve `MouseMotionListener` oyun girdilerini dinlemeyi sağlar.

## 2. Sabitler ve alanlar — 24-84

| Satırlar | Alanlar | Anlamı |
|---|---|---|
| 24-26 | `EKRAN_GENISLIK`, `EKRAN_YUKSEKLIK`, `FPS_ARALIGI` | Oyun paneli 1000×750; Timer aralığı 16 ms. 16 ms yaklaşık 60 güncelleme/saniye hedefidir. |
| 28-32 | `gorseller`, `oyunDurumu`, `diyalogYonetici`, `hikayeAkisi`, `oyuncu` | Oyunun yardımcı sınıf nesneleri. |
| 34-39 | `kasaba`, `kasabaDisi`, `aktifHarita`, `aktifIcMekan`, dışarı dönüş koordinatları | Harita ve iç mekân geçişi için kullanılan alanlar. |
| 42-51 | `Rectangle` buton alanları | Fare tıklamasının hangi menü seçeneğine denk geldiğini belirler. |
| 53-58 | Menü hover, duraklatma ve oyun kaydı bayrakları | `boolean` alanlar doğru/yanlış durumlarını tutar. `oyunKaydiVar` kalıcı dosya kaydı değil, oturum içi durum göstergesidir. |
| 59-60 | `oyuncuAdi`, `isimGirisi` | Oyuncu adı sistemi. `String` onaylanan metni; `StringBuilder` henüz yazılan metni tutar. Başlangıç kapasitesi 5'tir; gerçek karakter sınırı `keyTyped` içinde uygulanır. |
| 61-76 | Envanter, pano, kasa ve hikâye bayrakları | Açık arayüzler, alınan eşyalar ve görev koşulları. `List<String>` envanter eşyalarını; 10 elemanlı `String[]` pano yuvalarını tutar. |
| 77-78 | Eşya dosya adları | Anahtar ve kasa şifresi görselinin dosya adını sabit olarak tutar. |
| 79-84 | Yakın bina/giriş, kamera ve yön tuşu bayrakları | Oyuncunun etkileşim alanı ve hareket girdileri. |

**private:** Alan/metoda yalnızca tanımlandığı sınıfın içinden erişilmesini sağlar.

**final:** Referansın başka bir nesneye yeniden atanmasını engeller. Örneğin `final List` listesinin içeriği değişebilir; fakat alan başka bir listeye atanamaz.

**String:** Değiştirilemeyen metin nesnesi. Birleştirme/yeniden atama ile yeni metin elde edilir.

**StringBuilder:** Değiştirilebilir metin tamponu. `append()` karakter ekler, `deleteCharAt()` karakter siler, `setLength(0)` içeriği temizler, `toString()` normal String üretir. İsim ve kasa kodu girişinde kullanılır.

**Rectangle:** X/Y koordinatı, genişlik ve yükseklikten oluşan dikdörtgen alan. `contains()` tıklama koordinatının içeride olup olmadığını; `intersects()` iki dikdörtgenin kesişip kesişmediğini kontrol eder.

## 3. Kurucu ve dünya hazırlığı — 86-313

### `GamePanel()` — 86-99

- 87: Panelin tercih edilen boyutunu belirler.
- 88-90: Arka planı siyah yapar, panelin opak ve klavye odağı alabilir olmasını sağlar.
- 91-93: Klavye, fare tıklaması ve fare hareketi dinleyicilerini bu sınıfa bağlar.
- 95-96: Dış haritaları ve iç mekânları hazırlar.
- 97: Kamerayı oyuncuya göre konumlandırır.
- 98: Her 16 ms'de `oyunDongusu()` çağıran Swing Timer başlatır.

### `haritalariHazirla()` — 101-191

Kasaba ve kasaba dışı haritalardaki binaları tanımlar, ardından çarpışma dikdörtgenlerini ekler.

- 103-113: Kasabadaki ev, kayıp çocuk evi, karakol, market, kafe ve otobüs tanımlanır.
- 115-122: Kasaba dışındaki Vroom ofisi, depo, otobüs ve başlangıçta pasif gemi tanımlanır.
- 124-150: Kasabadaki bina gövdeleri, kapı yanları, otobüs/durak gibi engeller eklenir.
- 152-162: Ağaç gövdelerinin çarpışma alanları eklenir.
- 164-177: Kasaba dışındaki ofis, depo, otobüs, iskele/su sınırı engelleri eklenir.
- 179-189: Kasaba dışındaki ağaç gövdeleri eklenir.

`new Bina(...)` her bina için bir nesne oluşturur. `new Rectangle(...)` görselin kendisini değil, oyuncunun geçemeyeceği fiziksel alanı tarif eder. Görsel ile çarpışma alanı ayrı tutulduğu için kapı boşluğu bırakılabilir.

### `icMekanlariHazirla()` — 193-263

Altı iç mekânı `IcMekan` nesnesi olarak kurar: kafe, kayıp çocuğun evi, polis merkezi, market, Vroom ofisi ve depo. Sonraki satırlarda iç mekân dekorları ve mobilya/duvar engelleri yerleştirilir.

### İç mekân dizisi ve bulma — 265-275

- 265: Altı iç mekânı tutan dizi.
- 267-275: Verilen arka plan dosya adına göre ilgili `IcMekan` nesnesini arar; bulamazsa `null` döndürür.

### `icMekanaGir()` — 277-302

Oyuncunun mevcut haritadan iç mekâna geçmesini sağlar. Dışarı dönüş konumunu saklar, aktif iç mekânı ayarlar, oyuncuyu odanın başlangıç koordinatına taşır ve kamera/etkileşim durumlarını günceller.

### `icMekandanCik()` — 304-312

Aktif iç mekânı kapatır; oyuncuyu saklanan dış dünya koordinatına geri taşır ve kamerayı günceller.

## 4. Oyun döngüsü ve kamera — 314-363

### `oyunDongusu()` — 314-354

Timer'ın düzenli çağırdığı ana güncelleme metodudur.

- Oyun ekranında ve duraklatılmamışken hareket tuşlarının durumuna göre `dx` ve `dy` oluşturur.
- Oyuncu iç mekândaysa `Oyuncu.hareketEt(dx, dy, IcMekan)`; dış haritadaysa `Oyuncu.hareketEt(dx, dy, Harita)` çağırır.
- Bina giriş alanını, otobüs yakınlığını ve G ile etkileşim ipuçlarını günceller.
- İç mekân çıkış alanına gelindiyse dışarı çıkar.
- Kamerayı günceller ve `repaint()` ile yeniden çizim ister.
- Müzik durumunu günceller.

**Timer:** Belirli aralıklarla olay üreten Swing sınıfı. Burada oyun güncelleme döngüsünü tetikler.

**repaint():** Swing'e paneli yeniden çizmesi gerektiğini bildirir; çizimi doğrudan o satırda yapmaz.

### `kamerayiGuncelle()` — 356-362

Kameranın X/Y konumunu oyuncunun etrafında tutar ve harita sınırlarını aşmasını engeller. Böylece 2000×2000 haritanın yalnızca 1000×750 boyutundaki görünen bölümü gösterilir.

## 5. Çizim sistemi — 364-664

### `paintComponent()` — 364-383

Swing'in panel çizim metodudur. Önce `super.paintComponent(grafik)` çağrılır, sonra `Graphics2D` elde edilir. Ekran durumuna göre ana menü, isim girişi, ayarlar, bitiş veya oyun ekranı çizilir. `Graphics2D` çizim için kullanılan gelişmiş grafik bağlamıdır.

### Ekran çizim metotları

| Metot / satır | Görevi |
|---|---|
| `anaMenuCiz()` 385-414 | Ana menü arka planını ve butonlarını çizer. |
| `isimGirisiCiz()` 416-429 | Oyuncu adı giriş panelini, yazılan adı ve tuş açıklamalarını çizer. |
| `bitisMenusuCiz()` 431-452 | Oyun tamamlanınca teşekkür ve ekip bilgilerini gösterir. |
| `ortaliMetinCiz()` 454-457 | Metni verilen merkez X koordinatına göre ortalar. |
| `ayarlarCiz()` 459-486 | Müzik ve WASD/ok tuşu seçeneklerini çizer. |
| `ayarMetni()` 488-494 | Ayar ekranındaki metin biçimini seçer. |
| `secenekCiz()` 496-502 | Seçili/seçili olmayan ayar seçeneğini çizer. |
| `oyunEkraniCiz()` 504-561 | Harita/iç mekân, karakter, üst panel, envanter, pano, diyalog ve etkileşim arayüzünü çizer. |
| `pixelPanelCiz()` 563-576 | Keskin köşeli piksel tarzı panel çizer. |
| `pixelYazi()` 578-583 | Piksel yazı tipiyle metin çizer. |
| `envanterCiz()` 585-591 | Envanter penceresini ve yuvalarını çizer. |
| `envanterYuvalariCiz()` 593-620 | Verilen satır/sütun ölçülerinde eşya yuvalarını çizer. |
| `panoVeEnvanterCiz()` 622-644 | Kanıt panosu ve envanteri birlikte çizer. |
| `sifreGoruntuleCiz()` 646-663 | Seçilen şifre notunu büyüterek gösterir. |

İsim ekranının önemli satırları:
- 416: Metodun başlangıcı.
- 417-419: `girissayfabg.png` arka planını yükleyip çizer; resim yoksa düz renk kullanır.
- 420-422: Panel, başlık ve yazma alanını çizer.
- 423-426: Yazı fontunu/rengini ayarlar; metin boşsa yer tutucu, doluysa `isimGirisi.toString()` gösterilir.
- 427-428: Beş karakter sınırı ve Enter/ESC bilgisi gösterilir.
- 429: Metot biter.

## 6. Etkileşim ve hikâye yardımcıları — 665-1009

| Metot / satır | Görevi |
|---|---|
| `etkilesimMumkunMu()` 665-674 | Oyuncunun o anda etkileşim yapabilecek durumda olup olmadığını denetler. |
| `binaGirisIzinli()` 676-690 | Binanın hikâye/aktiflik koşullarına göre girilebilir olup olmadığını kontrol eder. |
| `alanOyuncuyaYakin()` 692-694 | Bir etkileşim dikdörtgeninin oyuncu çarpışma kutusuyla kesişmesini kontrol eder. |
| `hikayeEtkilesimiMumkunMu()` 696-729 | Diyalog, sahne ve oyuncu durumu uygunsa hikâye etkileşimine izin verir. |
| `diyalogCiz()` 731-750 | Aktif diyalog satırını ekrana çizer. |
| `metniSatirlaraBol()` 752-774 | Uzun metni panel genişliğine göre satırlara böler. |
| `hikayeDiyalogunuBaslat()` 776-924 | Hikâye aşamasına ve oyuncunun konumuna göre uygun konuşma satırlarını başlatır. |
| `hikayeEtkilesimiBaslat()` 926-940 | Oyuncunun yakınındaki karakter/nesne için hikâye diyaloğu başlatmayı dener. |
| `diyalogTamamlandi()` 942-1005 | Bir diyalog bittiğinde hikâye aşamasını ilerletir, eşya verir veya sahne durumunu değiştirir. |
| `esyaEkle()` 1007-1009 | Eşya dosya adını envanter listesine ekler. |

`Satir...` gibi değişken sayıda parametreler Java'da **varargs** olarak adlandırılır. Diyalog yöneticisi rehberinde ayrıntılı açıklanır.

## 7. Menü, müzik ve oyun başlatma — 1011-1110

- `butonCiz()` 1011-1020: Buton görselini ve üzerine gelme durumunu çizer.
- `anaMenuyeDon()` 1022-1037: Oyun ekranından ana menüye döner; oyun nesneleri bellekte kalır.
- `muzikGuncelle()` 1039-1055: Aktif harita/iç mekân/hikâye durumuna göre çalınacak müziği seçer ve müzik ayarını `MuzikYonetici`ye iletir.
- `oyunaDevamEt()` 1057-1072: Oturum içi oyun varsa onu sürdürür; yoksa yeni oyun başlatır.
- `yeniOyunBaslat()` 1074-1109: Başlangıç haritasını/konumunu ayarlar, hikâye ve envanter durumlarını sıfırlar, ofisteki kurt dekorunu başlangıç durumuna getirir ve oyun ekranını açar.

**Önemli:** `oyunKaydiVar` bir dosyaya yazılan kayıt değildir. `GamePanel` nesnesi yaşadığı sürece bellekte tutulan oturum içi devam bilgisidir.

## 8. Harita ve iç mekân etkileşimleri — 1112-1165

- `binaEtkilesimi()` 1112-1133: G tuşuyla otobüs gibi nesnelerle etkileşir; hikâye etkileşimini de önce kontrol eder.
- `icMekanEtkilesimi()` 1137-1151: Polis panosunu veya Vroom ofisindeki kasa panelini G ile açar.
- `kurtuOfistenKaldir()` 1154-1157: Ofisteki kurt görselini ve ona ait engeli kaldırır.
- `kurtTutuklandi()` 1159-1165: Kurt tutuklandı durumunu işler, dekoru kaldırır ve ekranı yeniler.

## 9. Klavye sistemi — 1167-1238

### `keyPressed()` — 1168-1221

Tuşa basıldığı anda çalışır.

**İsim ekranına özel bölüm: 1170-1178**

- 1170: Yalnızca isim giriş ekranındaysak bu bloğa girer.
- 1171: `KeyEvent.VK_ESCAPE` ESC tuşunun sabit kodudur; ana menüye döner.
- 1172: `KeyEvent.VK_BACK_SPACE` Backspace tuşudur. `length() > 0` kontrolü boş metinden karakter silinmesini engeller. `deleteCharAt(length - 1)` son karakteri siler.
- 1173: `KeyEvent.VK_ENTER` Enter tuşudur. İsim boş değilse devam eder.
- 1174: `toString()` ile `StringBuilder` içeriğini normal `String`e çevirip `oyuncuAdi` alanına atar.
- 1175: `yeniOyunBaslat()` çağrılır.
- 1177: Ekranın yeniden çizilmesini ister.
- 1178: `return`, metot yürütmesini bitirir; isim giriş tuşlarının normal oyun kontrollerine karışmasını engeller.

**Normal oyun klavyesi: 1180-1221**

- 1180-1197: ESC ile açık paneli kapatma, ayarlardan çıkma veya oyunu duraklatma işlemleri.
- 1198-1204: Diyalog açıkken Enter/Space ile sonraki satıra geçme.
- 1205-1207: Kasa, menü, envanter, pano veya diyalog açıkken karakter hareketinin engellenmesi.
- 1209-1219: Ayara göre WASD veya yön tuşları hareket bayraklarını `true` yapar.
- 1220: G tuşu `binaEtkilesimi()` çağırır.

### `keyReleased()` — 1224-1230

Tuş bırakıldığında ilgili hareket bayrağını `false` yapar. Basılı tutma hareketi bu iki metot ve oyun döngüsündeki bayraklar sayesinde işler.

### `keyTyped()` — 1232-1238

Karakter yazımı için çalışır. 1234'te basılan karakter `char` olarak alınır. 1235'te `Character.isLetterOrDigit(c)` harf veya rakam olup olmadığını kontrol eder; `isimGirisi.length() < 5` beş karakterden kısa olma şartıdır. İkisi de doğruysa `append(c)` karakteri ekler.

`Character.isLetterOrDigit(char)` Java'nın `Character` sınıfındaki statik yardımcı metottur. Harf veya rakam ise `true`, boşluk/noktalama gibi karakterlerde `false` döndürür. Türkçe harfler Unicode harf kategorisinde olduğu için genel olarak harf kabul edilir.

`KeyEvent.VK_ENTER`, `VK_ESCAPE`, `VK_BACK_SPACE`, `VK_A` gibi sabitler klavye tuşlarını sayısal kodlarla karşılaştırmak yerine okunabilir isimlerle kontrol etmeyi sağlar. `keyPressed` tuş kodu kullanır; `keyTyped` yazılabilir karakteri alır.

## 10. Fare, kasa ve pano — 1241-1408

- `mouseClicked()` 1241-1303: Tıklama koordinatını alır ve açık ekrana göre ana menü, ayarlar, devam, envanter, pano, kasa veya duraklatma işlemini yürütür.
- `kasaPanelCiz()` 1306-1327: Üç haneli kasa panelini ve rakam düğmelerini çizer.
- `kodGorunumu()` 1329-1336: Girilen kasa kodunu üç hücrelik görünüm olarak üretir; boş hücrelere `_` koyar.
- `kasaPanelTikla()` 1338-1372: Rakam seçimini, temizlemeyi ve 435 kodunun kontrolünü yapar. Doğru kodda anahtarı envantere ekler ve hikâyeyi ilerletir.
- `envanterSlotBul()` 1374-1384: Fare koordinatının envanter/pano ızgarasındaki hangi hücreye denk geldiğini bulur. Bulamazsa `-1` döndürür.
- `panoEsyaTikla()` 1386-1408: Envanterden kanıtı panoya taşır veya panodaki kanıtı envantere geri alır; dış alana tıklanırsa panoyu kapatır.

## 11. Fare hareketi ve boş dinleyiciler — 1411-1433

- `mouseMoved()` 1411-1419: Fare menü butonlarının üstündeyken hover durumlarını günceller.
- `mouseDragged()`, `mousePressed()`, `mouseReleased()`, `mouseEntered()` 1421-1424: Arayüzün zorunlu dinleyici metotlarıdır; şu anda gövdeleri boş.
- `mouseExited()` 1427-1432: Fare panelden çıkınca hover bayraklarını temizler.

## Oyuncu adı için hızlı başvuru

| İş | Satırlar |
|---|---:|
| Ekran türünün tanımlanması | `OyunDurumu.java:5` |
| İsim değişkenleri | 59-60 |
| İsim ekranını çizme | 416-429 |
| Konum yanında adı gösterme | 525-527 |
| ESC / Backspace / Enter | 1170-1178 |
| Harf-rakam filtresi ve 5 karakter sınırı | 1232-1238 |
| Oyna tıklanınca isim ekranını açma | 1247-1250 |

## Bu dosyadaki Java kavramları

- **Metot:** Belirli işi yapan kod bloğu. Örnek: `yeniOyunBaslat()`.
- **Alan/field:** Sınıfın içinde saklanan değişken. Örnek: `oyuncuAdi`.
- **Nesne:** Bir sınıftan `new` ile oluşturulan örnek. Örnek: `new Oyuncu(...)`.
- **Dizi:** Sabit uzunluklu sıralı alan. Örnek: `String[] panoEsya = new String[10]`.
- **ArrayList/List:** Eleman sayısı çalışma sırasında değişebilen koleksiyon. Envanterde kullanılır.
- **Enum:** Önceden tanımlı seçeneklerden biri. Ekran ve hikâye aşamalarında kullanılır.
- **Boolean bayrak:** Bir durumun açık/kapalı veya doğru/yanlış bilgisini tutar.
- **`null`:** Bir nesne referansının şu anda herhangi bir nesneyi göstermediğini belirtir.
- **`return`:** Metottan çıkmayı; değer döndüren metotta sonucu vermeyi sağlar.
- **`@Override`:** Üst sınıftan veya arayüzden gelen metodun yeniden yazıldığını belirtir.
- **`&&`:** Mantıksal VE; iki koşulun da doğru olması gerekir.
- **`||`:** Mantıksal VEYA; koşullardan en az biri doğru olmalıdır.
- **`==`:** İlkel türlerde değer karşılaştırır; nesnelerde referans karşılaştırır. Metin içeriği için genellikle `.equals()` kullanılır.
- **`isEmpty()`:** String/List gibi yapının boş olup olmadığını kontrol eder.
- **`length()`:** String/StringBuilder karakter sayısını verir; dizilerde `length` alanı kullanılır.
- **`append()`:** StringBuilder sonuna veri ekler.
- **`setLength(0)`:** StringBuilder içeriğini sıfırlar.
- **`toString()`:** Nesnenin metinsel karşılığını verir.
