# AL-BABA — Ticari Ürün Yol Haritası

## Ürün kararı
- Hedef: 3–10 yaş; yaşa göre ayrı içerik ve zorluk profilleri.
- Cihazlar: Android telefon, tablet ve Android TV.
- İş modeli: ücretsiz temel deneyim + ebeveyn tarafından yönetilen uygulama içi satın alma.
- Öğrenme zekâsı: tamamen cihaz üzerinde çalışan, deterministik ve açıklanabilir analiz. Ağ bağlantısı veya bulut AI gerektirmez.

## Sürüm kapıları
### P0 — Güvenilir temel
- Gerçek ve editoryal olarak doğrulanmış soru bankası; şablonla çoğaltılmış sorular gerçek içerik olarak sayılmayacak.
- Her soru için doğru seçenek indeksi, benzersiz seçenekler ve test.
- Etkinlik bazında beceri, cevap, süre ve tarih kaydı.
- Çocuk verisini cihazda tutma; gereksiz SDK ve izinleri kaldırma.
- Debug APK ile release AAB süreçlerini ayırma.
### P1 — Öğrenme motoru
- Beceri bazlı doğruluk, örneklem güveni ve zorluk önerisi.
- Ebeveyn panelinde güçlü yönler, destek alanları ve haftalık gelişim.
- Yaş grupları: 3–4, 5–6, 7–8, 9–10.
- İçerik editörlüğü ve yaş uygunluğu kontrol listesi.
### P2 — Çoklu cihaz deneyimi
- Dokunmatik cihazlarda erişilebilir hedef boyutları.
- Android TV'de D-pad/OK/Geri navigasyonu, görünür odak halkası ve kumanda testleri.
- Düşük RAM cihazlarda görsel/ses varlıklarını gerektiğinde yükleme ve bellek testi.
### P3 — Ticari altyapı
- Ücretsiz içerik sınırı ve Premium katalog.
- Google Play Billing; satın alma doğrulama, geri yükleme ve ebeveyn onayı.
- Çocuk ekranlarında satın alma çağrısı yok; ticari işlemler ebeveyn alanında.
- Gizlilik politikası, Data safety ve Families beyanları.
### P4 — Yayın kapısı
- Unit/UI/regresyon testleri ve gerçek cihaz matrisi.
- Release imzası, Play App Signing ve Android App Bundle.
- Mağaza görselleri, açıklama, yaş derecelendirmesi ve destek kanalı.

## İlk teknik teslimat — kodlandı
- Bulut AI bağımlılığı olmadan çalışan OfflineLearningEngine.
- Beceri bazlı genel ve yakın dönem başarı analizi, örneklem güveni ve ortalama cevap süresi.
- Ebeveyn panelinde açıklanabilir tekrar ve zorluk önerileri.
- 25 başlığın tamamında 100 özgün çevrimdışı soru; her başlıkta dört yaş bandına ayrılmış soru.
- Soru seçenekleri karıştırılırken doğru cevap indeksinin korunması.
- Öğrenme motoru, müfredat bütünlüğü ve günlük ekran süresi hesaplaması için birim testleri.

## Geliştirme sırası
- APK derlemeleri son planlı incelemeye kadar duraklatıldı; yalnızca son incelemede test ve derleme başlatılacak.
- Çoklu çocuk profilleri (en fazla 5) ve profil başına ayrı ilerleme/yaş seviyesi/öğrenme geçmişi kodlandı.
- Günlük ekran süresi, uygulama ön plandayken 15 saniyelik aralıklarla biriktiriliyor; limit dolunca öğrenme ekranı kapatılıyor ve ebeveyn kontrolü isteniyor.
- Ebeveyn panelinde çocuk profili değiştirme/oluşturma, günlük kullanım göstergesi ve raporlar bir araya getirildi.
- Ebeveyn doğrulamasından sonra beceri başarıları, son yanıt eğilimi, örneklem güveni, yanıt süresi ve günlük kullanım özetini içeren metin raporu paylaşılabilir; raporda bunun tanısal değerlendirme olmadığı açıkça belirtilir.
- Sorular ve cevap seçenekleri sesli okunabiliyor; harf kartları ve hayvan besleme seçenekleri için de ayrı sesli okuma kontrolleri eklendi.
- Birincil oyun düğmelerinde Android TV/klavye için görünür odak durumu eklendi.
- Sayı balonları, hafıza kartları, farklı olanı bul ve şekil eşleştirme oyunlarında seçenek/örüntü zorluğu yaş grubuna göre ayarlanır.
- Hafıza kartları ve farklı olanı bul ızgaraları telefon/tablet/TV ekran genişliğine uyum sağlar.
- Günlük kullanım sayacı uygulama ön plandayken 15 saniyelik aralıklarla birikir ve uygulama yeniden açıldığında gün değişimi kontrol edilir.
- Kalan işler: tüm ekranlarda D-pad uçtan uca erişilebilirlik, içeriklerin tüm desteklenen dillere çevrilmesi, görsel kaynak/lisans denetimi, oyun bazlı raporların derinleştirilmesi ve performans testleri.
- Bu aşamalar tamamlanınca tüm kod tek seferde gözden geçirilecek; ardından test, cihaz doğrulaması ve APK/AAB süreci başlatılacak.

## Yayın öncesi kabul ölçütleri
- Her soru doğru cevap indeksiyle tutarlı.
- İçerik başına gerçek, benzersiz soru; tekrarlı şablonlar sayıya dahil edilmez.
- Uygulamanın temel öğrenme akışı uçak modunda çalışır.
- TV'de tüm temel akış kumandayla tamamlanır.
- Satın alma yalnızca ebeveyn alanında ve Play Billing ile yapılır.
- Çocuk profili verileri reklam kimliği veya gereksiz kişisel veriyle ilişkilendirilmez.