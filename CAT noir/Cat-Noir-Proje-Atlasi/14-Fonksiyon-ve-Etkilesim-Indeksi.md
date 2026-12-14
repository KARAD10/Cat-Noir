# 14. Fonksiyon ve Etkileşim Bulucu İndeksi

Bu belge, “X nerede?”, “Nasıl çalışıyor?”, “Neye bağlı?”, “Hangi kodu değiştirirsem etkilerim?” gibi sorulara doğrudan cevap bulmak için hazırlanmıştır.

## Nasıl kullanılmalı?

1. Önce aşağıdaki konu başlığını bulun.
2. Belirtilen Java dosyasını açın.
3. Satır aralığını editörde arayın. Satır numaraları bu atlasla birlikte verilen kaynak kod sürümüne göredir; kod eklenirse kayabilir.
4. “Bağlı olduğu şeyler” bölümünü de okuyun. Bir özelliğin yalnızca çizim kodunu bulmak, davranışın tamamını bulmak değildir.

**Ana kural:** `GamePanel.java` çoğu özelliğin koordinasyonunu yapar. Fakat harita çarpışması, oyuncu hareketi, diyalog satırları, hikâye aşamaları ve görsel yükleme gibi işler ilgili yardımcı sınıflara dağıtılmıştır.

---

## 1. G tuşu ve etkileşim sistemi

### “G ile etkileşime geç” kutusu nerede çiziliyor?

- Dosya: `GamePanel.java`
- Satır: **556-559**
- Metot: `oyunEkraniCiz(Graphics2D g)` içinde
- Çizim: `pixelPanelCiz(...)` paneli, `pixelYazi(...)` metni oluşturur.

Kutunun görünmesi şu koşullara bağlıdır: kasa paneli, pano, envanter ve diyalog açık olmamalı; oyun duraklatılmamış olmalı; `etkilesimMumkunMu()` true dönmelidir.

### Etkileşim mümkün mü kontrolü nerede?

- `GamePanel.java`, **665-673**: `etkilesimMumkunMu()`
- `GamePanel.java`, **696-730**: `hikayeEtkilesimiMumkunMu()`

İlk metot hikâye etkileşimlerini ve bazı özel nesne etkileşimlerini birleştirir. İkinci metot mevcut harita/iç mekânı, hikâye aşamasını ve oyuncunun tanımlı dikdörtgen etkileşim alanına girip girmediğini kontrol eder.

### G tuşu nerede algılanıyor?

- `GamePanel.java`, **1166-1230**: `keyPressed(KeyEvent e)`
- Özellikle **1220**: `if (tus == KeyEvent.VK_G) binaEtkilesimi();`

`KeyEvent.VK_G`, klavyedeki G tuşunun Java sabitidir. `getKeyCode()` ile alınan tuş koduyla karşılaştırılır.

### G basılınca hangi metot çalışıyor?

- `GamePanel.java`, **1112-1133**: `binaEtkilesimi()`
- İç mekân özel etkileşimleri: **1136-1151**, `icMekanEtkilesimi()`

Önce `hikayeEtkilesimiBaslat()` denenir. Hikâye etkileşimi başlatıldıysa metot orada biter. Değilse iç mekân etkileşimi veya haritadaki yakın nesne değerlendirilir. Haritada otobüs geçişi de bu metottadır.

### Önemli bağımlılık zinciri

`oyunEkraniCiz()` → `etkilesimMumkunMu()` → `hikayeEtkilesimiMumkunMu()` → etkileşim alanı / hikâye aşaması

Klavye tarafında: `keyPressed()` → `binaEtkilesimi()` → `hikayeEtkilesimiBaslat()` → `hikayeDiyalogunuBaslat()`.

**Değişiklik yapacaksanız:** Kutunun görünümünü/konumunu değiştirmek için 556-559; görünme şartlarını değiştirmek için 665-730; G tuşunun davranışını değiştirmek için 1112-1151 ve 1220 civarını inceleyin.

---

## 2. Çocukları kurtarma: son G etkileşimi ve final

### Depoda çocuklarla etkileşim neye bağlı?

- `GamePanel.java`, **696-730**: `hikayeEtkilesimiMumkunMu()`
- Özellikle **726**: mekân adının `DEPO` ve aşamanın `COCUKLARI_KURTAR` olması
- **727**: `new Rectangle(10, 80, 560, 210)` alanının oyuncunun sınır kutusuyla kesişmesi

Yani yalnızca depoda bulunmak yetmez. Hikâye doğru aşamada olmalı, oyuncu tanımlı alana yaklaşmalı ve aktif bir diyalog zaten açık olmamalıdır.

### Son diyalog nerede tanımlanıyor?

- `GamePanel.java`, **920-921**
- Metot: `hikayeDiyalogunuBaslat()`
- Sahne kimliği: `cocuklariKurtar`
- Diyalog metni: “Hadi çocuklar, buradan kaçıyoruz!”

### Diyalog bitince final nasıl çalışıyor?

- `GamePanel.java`, **997-1001**: `diyalogTamamlandi(String sahne)` içindeki `cocuklariKurtar` durumu
- Hikâye `COCUKLARI_KURTAR` aşamasından `TAMAMLANDI` aşamasına geçirilir.
- `kasabaDisi.binaAktifYap("Gemi", true)` ile gemi aktif edilir.
- `anaMenuyeDon()` çağrılır.

### Diyalog nasıl ilerletiliyor?

- `GamePanel.java`, **1198-1203**: Diyalog açıksa Enter veya Space tuşu `diyalogYonetici.ilerlet()` çağırır.
- Diyalog tamamlanınca `diyalogTamamlandi(sahne)` çalışır.
- `DiyalogYonetici.java`, **12-40**: sahne başlatma, aktif satırı alma ve satır ilerletme işlemleri.

**Önemli ayrım:** G kutucuğu genel etkileşim kutusudur; yalnızca çocuk kurtarma sahnesine ait değildir. Çocuk kurtarma koşulu, etkileşim alanı ve hikâye aşaması kontrolünde tanımlanır.

---

## 3. Hikâye aşamaları ve görev sırası

- Dosya: `HikayeAkisi.java`
- **3-20**: `Asama` enum'u; hikâyenin aşama adları.
- **22-26**: mevcut aşamayı tutma ve okuma.
- **28-39**: beklenen mevcut aşama doğruysa sonraki aşamaya geçme.
- Ana etkileşim ve diyalog bağlantıları: `GamePanel.java`, **696-730**, **768-924**, **926-940**, **944-1005**.

Bir görevin ne zaman açıldığını araştırırken yalnızca `HikayeAkisi.java` dosyasına bakmayın. Aşamayı değiştiren yerler `diyalogTamamlandi()` içinde; o aşamaya göre etkileşimi açan yerler `hikayeEtkilesimiMumkunMu()` içindedir.

---

## 4. Diyalog sistemi

- Diyalog sınıfı: `DiyalogYonetici.java`
  - **12-20**: `Satir` sınıfı; konuşmacı ve metin bilgisi.
  - **22-29**: diyalog sahnesini başlatma.
  - **31-34**: aktif diyalog/satır kontrolü.
  - **36-40**: sonraki satıra geçme ve bitişi bildirme.
  - **42-48**: sahne ve aktif satır bilgisi.
  - **50-58**: diyalog durumunu temizleme.
- Diyalog içerikleri: `GamePanel.java`, **768-924**, `hikayeDiyalogunuBaslat()`.
- Diyalog çizimi: `GamePanel.java`, yaklaşık **732-765**, `diyalogCiz()`.
- Diyalog tuş kontrolü: `GamePanel.java`, **1198-1203**.
- Diyalog tamamlanma sonuçları: `GamePanel.java`, **944-1005**, `diyalogTamamlandi()`.

Yeni bir konuşma eklerken üç parçayı birlikte kontrol edin: sahnenin başlatıldığı `baslat(...)` çağrısı, o sahneye erişim koşulu ve sahne bitince yapılacak işlem.

---

## 5. Oyuncu hareketi ve çarpışma

- Tuşların basılı tutulma durumları ve klavye kontrolü: `GamePanel.java`, **1205-1230**, `keyPressed()`; tuş bırakma: **1228-1230** civarındaki `keyReleased()`.
- Hareketin zamanlayıcı/güncelleme döngüsünde uygulanması: `GamePanel.java`, **310-355** civarı.
- Oyuncunun gerçek hareket/çarpışma hesabı: `Oyuncu.java`, **yaklaşık 35-100**; `hareketEt(...)` metotları ve sınır kutusu metodu.
- Harita çarpışmaları: `Harita.java`, **yaklaşık 35-100**.
- İç mekân çarpışmaları: `IcMekan.java`, **yaklaşık 45-95**.

Hareketi değiştirmek için yalnızca klavye kodunu değiştirmek yeterli olmayabilir. `GamePanel` tuş durumlarını günceller; `Oyuncu` konumu ve çarpışmayı hesaplar; `Harita` veya `IcMekan` geçilebilir alanları belirler.

---

## 6. Bina kapıları, iç mekâna girme ve çıkma

- Yakındaki bina/giriş alanını belirleme ve hareket sırasında kapı geçişi: `GamePanel.java`, **317-355**.
- Binaya hikâye gereği giriş izni: `GamePanel.java`, **675-693**, `binaGirisIzinli(Bina bina)`.
- İç mekâna geçişi ayarlayan metot: `GamePanel.java`, **yaklaşık 270-307**.
- Bina bilgileri ve giriş/çarpışma alanları: `Bina.java`, **1-88**.
- İç mekân boyutu, dekor, çıkış ve çarpışma: `IcMekan.java`, **1-95**.

Yeni bina ekleme veya kapı konumunu değiştirme işinde `Bina.java`, `IcMekan.java` ve `GamePanel.java` birlikte incelenmelidir. Görselin bulunduğu koordinat ile etkileşim/çarpışma dikdörtgeni aynı şey değildir.

---

## 7. Harita ve iç mekân çizimi

- Harita sınıfı: `Harita.java`, **1-101**.
- Harita arka planı ve bina çizimi: `Harita.java` içindeki çizim metotları.
- İç mekân sınıfı: `IcMekan.java`, **1-95**.
- Aktif harita/iç mekân seçimi ve ekrana çizim: `GamePanel.java`, **507-527**.
- Harita/oda değişimlerinde aktif nesnelerin atanması: `GamePanel.java`, **270-307**, **1112-1133**.

---

## 8. Envanter ve eşya toplama

- Eşya listesinin tutulduğu alanlar: `GamePanel.java`, alan tanımları **20-80** civarı.
- Eşya ekleme: `GamePanel.java`, **1005 sonrası**, `esyaEkle(String dosyaAdi)`.
- Envanter çizimi ve eşya görselleri: `GamePanel.java`, envanter çizim metotları; ana ekran çizimindeki **548-552** dallanması.
- Envanter açma/kapama ve tıklama: `GamePanel.java`, **1270-1300** civarı.
- Delillerin envanterde olup olmadığına bağlı polis aşaması: `GamePanel.java`, **926-940**.

Bir eşyanın nereden kazanıldığını bulmak için `esyaEkle(` araması yapın. Eşyanın nerede gösterildiğini bulmak için envanter çizim metodunu; ne zaman kullanılabildiğini bulmak için ilgili hikâye/etkileşim kontrolünü inceleyin.

---

## 9. Kanıt panosu ve polis aşaması

- Pano çizimi ve aç/kapat durumu: `GamePanel.java`, **548-552**, **1136-1144**, **1280** civarı.
- Panonun G ile açılma koşulu: `GamePanel.java`, **1137-1144**.
- Polis etkileşim alanı ve envanter koşulu: `GamePanel.java`, **718-721** civarı.
- İlk hatırlatma ve asıl polis diyaloğu: `GamePanel.java`, **926-940**.

Asıl polis konuşması, hatırlatma yapılmış olmasına ek olarak envanterdeki delillerin boşaltılmış olmasına bağlıdır. Pano açma kodu ile polis diyaloğunun açılma koşulu farklı yerlerdedir.

---

## 10. Kasa ve şifre

- Kasa etkileşim alanı: `GamePanel.java`, **668-672**.
- G ile kasa panelini açma: `GamePanel.java`, **1136-1151**.
- Şifre panelinin çizimi ve tuş girişi: `GamePanel.java`, kasa paneli çizim/girdi metotları; `keyPressed()` içindeki kasa açık kontrolü.
- Şifre notunun envantere verilmesi: `GamePanel.java`, **989-995** civarı, `kasaPolis` sahnesinin tamamlanması.
- Kasa/anahtar hikâye ilerlemesi: `GamePanel.java`, kasa doğrulama ve hikâye aşaması geçişleri.

Kasa açılmıyorsa şu sırayla kontrol edin: hikâye aşaması `KASA_SIFRE` mi, anahtar henüz alınmamış mı, oyuncu kasa alanında mı, iç mekân gerçekten Vroom Ofisi mi?

---

## 11. Oyuncu adı girişi

- Ekran durumu: `OyunDurumu.java`, **5** (`ISIM_GIRISI`).
- İsim değişkenleri: `GamePanel.java`, **59-60**.
- Ekran çizimi: **416-429**, `isimGirisiCiz()`.
- Ekran yönlendirmesi: **364-381**, `paintComponent(...)`.
- Tuşlar: **1166-1178**, `keyPressed(...)`.
- Harf/rakam kabulü ve 5 karakter sınırı: **1232-1238**, `keyTyped(...)`.
- Oyna butonunun isim ekranına geçişi: **1247-1250**.
- İsmin oyun ekranında gösterilmesi: **525-527**.

`StringBuilder` geçici metni oluşturur; `Character.isLetterOrDigit()` harf/rakam kontrolü yapar; `KeyEvent.VK_ENTER`, `VK_BACK_SPACE` ve `VK_ESCAPE` tuş sabitleridir.

---

## 12. Ana menü, duraklatma ve oyun sonu

- Ana menü çizimi: `GamePanel.java`, **yaklaşık 390-414**.
- Ayarlar çizimi: `GamePanel.java`, **yaklaşık 430-490**.
- ESC ile duraklatma/menü davranışı: `GamePanel.java`, **1180-1196**.
- Yeni oyun başlatma: `GamePanel.java`, **1074-1108**, `yeniOyunBaslat()`.
- Oyuna devam: `GamePanel.java`, **1057-1071**, `oyunaDevamEt()`.
- Ana menüye dönüş: `GamePanel.java`, **1020-1040** civarı, `anaMenuyeDon()`.
- Final sonrası gemiyi aktif etme: **997-1001**.

---

## 13. Müzik ve ses

- Müzik yönetim sınıfı: `MuzikYonetici.java`, **1-65**.
- Hangi harita/iç mekânda hangi müziğin seçildiği: `GamePanel.java`, **1040-1055** civarı.
- Müzik aç/kapat ayarı ve ayar ekranıyla bağlantısı: `GamePanel.java` içindeki ayar alanları ve ayar tuş/tıklama işlemleri.

---

## 14. Görsellerin yüklenmesi

- Görsel yükleyici: `Gorseller.java`, **1-44**.
- Görsel dosya adlarının kullanıldığı yerler: ilgili çizim metotları; örneğin `GamePanel.java` menü, harita, envanter ve diyalog çizimleri.

Bir PNG görünmüyorsa önce dosyanın doğru adla ve beklenen görsel klasöründe bulunup bulunmadığını, sonra `gorseller.yukle("dosyaAdi.png")` çağrısını kontrol edin.

---

## 15. Hızlı arama sözlüğü

IDE genel aramasında şu ifadeleri kullanın:

| Aranan özellik | Kodda aranacak ifade |
|---|---|
| G etkileşim kutusu | `G ile etkilesime gec` |
| G tuşu | `VK_G` |
| Etkileşim koşulları | `etkilesimMumkunMu` |
| Hikâye etkileşim alanları | `hikayeEtkilesimiMumkunMu` |
| G etkileşimini çalıştırma | `binaEtkilesimi` |
| Son çocuk kurtarma diyaloğu | `cocuklariKurtar` |
| Hikâye aşamaları | `COCUKLARI_KURTAR`, `TAMAMLANDI` |
| Diyalog başlatma | `diyalogYonetici.baslat` |
| Diyalog bitişi | `diyalogTamamlandi` |
| Eşya kazanma | `esyaEkle(` |
| Kayıp çocukların evi | `cocukEviIlkGiris` |
| Oyuncu adı | `oyuncuAdi`, `isimGirisi` |
| Kapı/giriş izni | `binaGirisIzinli` |
| Çarpışma | `sinirKutusu`, `hareketEt` |
| Görsel yükleme | `gorseller.yukle` |
| Müzik | `muzikYonetici`, `muzikCal` |

---

## 16. Bir özelliği değiştirirken izlenecek yöntem

Bir davranışı değiştirmeden önce dört noktayı bulun:

1. **Görünüm:** Oyuncu ekranda ne görüyor? Çizim metodu nerede?
2. **Tetikleyici:** Hangi tuş, tıklama, yakınlık veya olay başlatıyor?
3. **Koşul/bağımlılık:** Hangi hikâye aşaması, aktif harita, eşya veya boolean değişken gerekiyor?
4. **Sonuç:** Etkileşim bitince hangi metot çalışıyor, hangi değişken veya aşama değişiyor?

Örnek: “Çocukları kurtarma G etkileşimini değiştirmek istiyorum.”

- Görünüm: `GamePanel.java` 556-559.
- Görünme koşulu: 665-730.
- Tuş: 1220.
- Etkileşim çağrısı: 1112-1114.
- Depo/çocuk alanı: 726-727.
- Diyalog: 920-921.
- Final sonucu: 997-1001.

Bu zincirin tamamını kontrol etmeden yalnızca tek satırı değiştirmek, kutunun görünmesine rağmen G'nin çalışmaması veya G'nin çalışmasına rağmen kutunun görünmemesi gibi tutarsızlıklar oluşturabilir.
