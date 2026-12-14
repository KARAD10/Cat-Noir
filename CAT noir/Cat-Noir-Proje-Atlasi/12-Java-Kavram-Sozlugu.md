# Java kavram sözlüğü — Cat Noir kodunda geçenler

Bu sözlük, atlasın dosya rehberlerinde kullanılan temel terimleri toplar.

| Kavram | Kısa açıklama | Projedeki örnek |
|---|---|---|
| `class` | Nesne üretmek için şablon/tanım. | `GamePanel`, `Oyuncu`, `Harita` |
| nesne | Bir sınıftan oluşturulan örnek. | `new Oyuncu(950, 1450)` |
| constructor | Nesne oluşturulurken çalışan kurucu. | `public Oyuncu(...)` |
| `new` | Yeni nesne oluşturur. | `new Rectangle(...)` |
| `package` | Sınıfları isim alanında gruplar. | `package GameFiles;` |
| `import` | Başka paketlerdeki sınıfları kullanıma alır. | `import java.awt.Rectangle;` |
| `public` | Her yerden erişilebilir. | `public class Oyuncu` |
| `private` | Yalnızca tanımlı sınıf içinden erişilebilir. | `private String oyuncuAdi` |
| `protected` | Paket ve alt sınıflar için erişim sağlar. | `paintComponent` bildirimi |
| `static` | Nesneye değil sınıfa ait. | `main`, sabitler, müzik metotları |
| `final` | Değişkenin yeniden atanmasını veya sınıf/metot davranışını sınırlar; kullanım yerine göre anlamı değişir. | `final String`, `static final int` |
| `void` | Metot değer döndürmez. | `yeniOyunBaslat()` |
| `return` | Metottan çıkar veya değer döndürür. | `return null`, `return true` |
| `String` | Değiştirilemeyen metin. | `oyuncuAdi` |
| `StringBuilder` | Değiştirilebilir metin tamponu. | `isimGirisi`, `kasaGirilenKod` |
| `append(x)` | StringBuilder sonuna ekler. | `isimGirisi.append(c)` |
| `deleteCharAt(i)` | Belirtilen karakteri siler. | Son karakteri silme |
| `setLength(0)` | StringBuilder içeriğini boşaltır. | Yeni isim/kasa girişi öncesi |
| `toString()` | Nesneyi String biçimine dönüştürür. | `isimGirisi.toString()` |
| `char` | Tek karakter tutan ilkel tür. | `char c = e.getKeyChar()` |
| `int` | Tam sayı. | Ekran koordinatları |
| `double` | Ondalıklı sayı. | Oyuncu X/Y konumu |
| `boolean` | `true`/`false`. | `duraklatildi` |
| `enum` | Sabit seçenek kümesi. | `Ekran`, `Asama` |
| dizi | Sabit uzunluklu eleman grubu. | `String[10] panoEsya` |
| `List` | Sıralı koleksiyon arayüzü. | Envanter |
| `ArrayList` | Dinamik liste uygulaması. | Diyalog ve envanter |
| `Map` | Anahtar-değer eşlemesi. | Görsel önbelleği |
| `HashMap` | Map'in hash tabanlı uygulaması. | PNG cache |
| getter | Alan değerini okuyan metot. | `getEkran()` |
| setter | Alan değerini değiştiren metot. | `setEkran(...)` |
| overload | Aynı isimli metodun farklı parametrelerle tanımlanması. | `hareketEt` |
| override | Üst sınıf/arayüz metodunu yeniden tanımlama. | `paintComponent`, `keyPressed` |
| interface | Sınıfın uygulayabileceği metot sözleşmesi. | `KeyListener` |
| inheritance | Bir sınıfın başka sınıftan türemesi. | `GamePanel extends JPanel` |
| encapsulation | Veriyi gizleyip metotlarla erişim sağlama. | `private` alan + getter/setter |
| `null` | Referansın nesne göstermemesi. | Aktif diyalog yokken sahne adı |
| `==` | İlkel değer veya referans karşılaştırması. | Enum durum karşılaştırması |
| `.equals()` | Nesne içeriği/değer eşitliği kontrolü. | Bina adları |
| `&&` | Mantıksal VE. İki koşul da doğru olmalı. | İsim 5 karakterden kısa ve karakter geçerli |
| `||` | Mantıksal VEYA. En az biri doğru olmalı. | Hareket yönü kontrolleri |
| `!` | Mantıksal DEĞİL. | `!oyunKaydiVar` |
| `if/else` | Koşullu dallanma. | Ekrana göre çizim |
| `for` | Sayaçlı döngü. | 1-9 kasa tuşlarını çizme |
| for-each | Koleksiyon elemanlarını dolaşma. | `for (Bina bina : binalar)` |
| lambda | Kısa fonksiyon davranışı. | `dekor -> ...`, `e -> oyunDongusu()` |
| varargs | Değişken sayıda argüman. | `Satir... satirlar` |
| `try/catch` | Hataları yakalama. | PNG ve müzik yükleme |
| `Math.sqrt` | Karekök. | Çapraz hareketi normalize etme |
| `Math.min/max` | En küçük/en büyük değeri seçme. | Harita sınırında kalma |
| `Character.isLetterOrDigit` | Karakter harf veya rakam mı? | Oyuncu adı filtresi |
| `KeyEvent.VK_ENTER` | Enter tuşunun sabit kodu. | İsmi onaylama |
| `KeyEvent.VK_ESCAPE` | ESC tuşunun sabit kodu. | İsim ekranından dönme |
| `KeyEvent.VK_BACK_SPACE` | Backspace tuşunun sabit kodu. | Son karakteri silme |
| `repaint()` | Swing'den paneli yeniden çizmesini ister. | İsim yazıldığında |
| `Timer` | Belirli aralıklarla olay üretir. | Oyun döngüsü |
| `Rectangle.intersects` | İki dikdörtgen kesişiyor mu? | Çarpışma ve etkileşim |
| `Rectangle.contains` | Nokta/dikdörtgen alan içinde mi? | Fare buton tıklaması |
| `Graphics2D` | 2B çizim bağlamı. | Harita, karakter ve paneller |
| `AffineTransform` | Grafik dönüşümü. | Kediyi sola bakarken aynalama |
| `ProcessBuilder` | Harici program başlatır. | `ffplay` |
