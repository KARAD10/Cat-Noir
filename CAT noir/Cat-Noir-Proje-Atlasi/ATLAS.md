# CAT NOIR — JAVA PROJE ATLASI

Bu atlas, `Cat-Noir-oyuncu-ismi(1).zip` arşivindeki `src/GameFiles/` klasöründe bulunan 11 Java dosyasını temel alır. Satır numaraları yüklenen arşivdeki kaynak dosyaların satır numaralarıdır. Kod değişirse satır numaraları da değişebilir.

## Nasıl kullanılmalı?

1. Önce bu sayfayı ve **01-Proje-Mimarisi.md** dosyasını oku.
2. Ardından dosyaları aşağıdaki sırayla incele. Bu sıra, sınıfların birbirine bağımlılığını anlamayı kolaylaştırır.
3. `GamePanel.java` en uzun dosyadır. Onu en son, bölüm bölüm incele.
4. Her dosyanın kendi rehberinde satır aralıkları, metotların görevleri ve kullanılan kavramlar açıklanır.

## Dosyalar

| Sıra | Rehber | Kaynak dosya | Ana görevi |
|---:|---|---|---|
| 1 | [Main.java](Dosya-Rehberi/01-Main.md) | `Main.java` | Programı başlatır, pencereyi oluşturur. |
| 2 | [GamePanel.java](Dosya-Rehberi/02-GamePanel.md) | `GamePanel.java` | Oyun ekranlarını, akışı, girişleri ve etkileşimleri yönetir. |
| 3 | [OyunDurumu.java](Dosya-Rehberi/03-OyunDurumu.md) | `OyunDurumu.java` | Menü/oyun ekranı ve ayar tercihlerini tutar. |
| 4 | [Oyuncu.java](Dosya-Rehberi/04-Oyuncu.md) | `Oyuncu.java` | Kedinin konumunu, hareketini, çarpışmasını ve çizimini yönetir. |
| 5 | [Harita.java](Dosya-Rehberi/05-Harita.md) | `Harita.java` | Dış haritaları, binaları ve engelleri tutar. |
| 6 | [Bina.java](Dosya-Rehberi/06-Bina.md) | `Bina.java` | Haritadaki bina/otobüs/gemi gibi nesneleri tanımlar. |
| 7 | [IcMekan.java](Dosya-Rehberi/07-IcMekan.md) | `IcMekan.java` | Bina içi odaları, dekorları ve engelleri yönetir. |
| 8 | [Gorseller.java](Dosya-Rehberi/08-Gorseller.md) | `Gorseller.java` | PNG dosyalarını yükler ve bellekte saklar. |
| 9 | [DiyalogYonetici.java](Dosya-Rehberi/09-DiyalogYonetici.md) | `DiyalogYonetici.java` | Diyalog satırlarını sırayla yürütür. |
| 10 | [HikayeAkisi.java](Dosya-Rehberi/10-HikayeAkisi.md) | `HikayeAkisi.java` | Ana hikâyenin hangi aşamada olduğunu tutar. |
| 11 | [MuzikYonetici.java](Dosya-Rehberi/11-MuzikYonetici.md) | `MuzikYonetici.java` | Harici `ffplay` süreciyle müzik çalar/durdurur. |

## Büyük resim

`Main` pencereyi açar. Pencerenin içine `GamePanel` yerleştirilir. `GamePanel`, diğer sınıflardan nesneler kullanarak oyunu yönetir: `Oyuncu` karakteri, `Harita` dış alanları, `IcMekan` iç odaları, `Bina` girişleri, `Gorseller` resimleri, `DiyalogYonetici` konuşmaları, `HikayeAkisi` görev sırasını, `OyunDurumu` ise ekran ve ayar durumunu temsil eder. Müzik işlemleri `MuzikYonetici` üzerinden yürütülür.

## Önemli kapsam notu

Bu atlas kaynak kodu açıklar; kodun tasarım olarak en iyi yöntem olduğunu iddia etmez. Örneğin `GamePanel` çok sayıda sorumluluk taşıyor. Bu, mevcut projede işlerin tek merkezden yönetildiği anlamına gelir. İleride kodu sadeleştirmek istenirse bazı sorumluluklar ayrı sınıflara taşınabilir; ancak bu atlas mevcut yapıyı değiştirmeden açıklar.

## Fonksiyon ve etkileşim bulucu indeksi

`14-Fonksiyon-ve-Etkilesim-Indeksi.md`, “hangi özellik nerede, nasıl çalışıyor ve neye bağlı?” soruları için çapraz referans rehberidir. G etkileşimi, final, hikâye, diyalog, hareket, çarpışma, kapılar, envanter, pano, kasa, oyuncu adı, menü, müzik ve görsel yükleme başlıklarını içerir.
