# Kaşifci — Son İnceleme Kontrol Listesi

Bu dosya, kodlama aşaması tamamlandıktan sonra yapılacak tek planlı doğrulama turunu tanımlar. APK/AAB üretimi bu kontrol listesi tamamlanmadan başlatılmaz.

- [x] `PEDAGOGY_AND_ACCESSIBILITY_GUIDE.md` eklendi: yaş grubu tasarım ilkeleri, sesli erişilebilirlik, kademeli geri bildirim, veri/rapor sınırları ve Android TV odak gereksinimleri kaynaklarıyla belgelendi.
- [x] Konu etkinliği cevap kartlarındaki ayrı ses simgeleri kaldırıldı; tüm seçenekler tek düğmeden sırayla dinlenebilir. Soru kartındaki ikinci tıklama eylemi de kaldırılarak yinelenen odak hedefi önlendi.
- [x] Sayı balonları ve hafıza kartlarına TalkBack içerik açıklamaları eklendi; kapalı hafıza kartı açıklaması resmi açığa çıkarmaz.
- [x] Hayvan besleme oyununda hayvan şeridi için görünür D-pad odağı ve TalkBack adlandırması eklendi; yiyecek seçenekleri tek düğmeden sırayla sesli dinlenebilir.
- [x] Konu etkinliği cevap kartları tek odak hedefi olarak sadeleştirildi; sayı balonları, hafıza kartları ve hayvan seçicisi için TalkBack açıklamaları eklendi. Fiziksel cihaz doğrulaması bekliyor.
- [x] Pedagoji rehberine 2021–2026 araştırma bulguları ve kanıt sınırlılıkları eklendi; sesli anlatımın yetişkinle paylaşımlı okumanın yerine geçmediği açıklandı.

## 1. Kod ve derleme
- [ ] Tüm Kotlin/Compose kaynaklarında statik inceleme
- [ ] Debug derlemesi ve kaynak derleme hatalarının giderilmesi (kullanılmayan Room/KSP bağımlılıkları çıkarıldı; derleme son incelemede doğrulanacak)
- [ ] Birim testleri: öğrenme motoru, müfredat, günlük süre politikası, ebeveyn ayarları kapatılınca süre sınırının yeniden uygulanması ve aynı milisaniyede yinelenen öğrenme kayıtlarının korunması (politika testleri eklendi; henüz çalıştırılmadı)
- [ ] UI/regresyon testleri ve çökme kontrolü
- [ ] Paket adı, sürüm numarası ve uygulama etiketi kontrolü

## 2. Çocuk profilleri ve gizlilik
- [ ] Beş profile kadar oluşturma ve profil değiştirme
- [ ] Her profilde yaş seviyesi, yıldız, puan, beceri geçmişi ve günlük sürenin ayrı tutulması
- [ ] Uygulama yeniden açıldığında doğru profilin yüklenmesi
- [ ] Günlük sürenin ön plan/arka plan ve gece yarısı geçişlerinde doğrulanması; zamanlayıcı artışının ebeveyn limitini aşmaması, son zaman diliminin kalan saniyeye göre kısalması ve uygulama arka plana giderken son kısmi sürenin kaydedilmesi için politika eklendi; test yazıldı (henüz çalıştırılmadı)
- [ ] Ebeveyn doğrulamasından sonra rapor paylaşımının Android paylaşım menüsünde çalışması, önerilen soru hedefinin gösterilmesi, profil adının satır enjeksiyonuna karşı temizlenmesi ve kişisel veri kapsamının kontrolü
- [ ] Ebeveyn paneli açılışındaki iki basamaklı çarpma doğrulamasının TV kumandası ve sayısal dokunmatik klavyede kullanılabilirliğinin kontrolü; cevap alanı sayısal klavye açar ve en fazla üç rakam kabul eder; bu kontrol güçlü hesap kimlik doğrulaması yerine çocuk erişimini zorlaştıran bir uygulama içi kapıdır
- [ ] Çocuk verilerinin cihazda kalması; gereksiz izin/ağ bağımlılığı bulunmaması

## 3. Öğrenme ve ses
- [ ] 25 başlıktaki 300 özgün sorunun yaş uygunluğu ve doğruluğu; her başlıkta dört zorluk bandının her biri için üç soru (müfredat bütünlük testi eklendi, henüz çalıştırılmadı)
- [ ] Beceri analizi konu etkinlikleri, hayvan besleme seçimleri, tamamlanan sayı balonu turları, hafıza kartı eşleştirmeleri, farklı olanı bul, örüntü, şekil/renk eşleştirme, sepetle sayma, harf tanıma, mevsim/giysi seçimi, gölge/şekil tanıma ve dört bilim deneyi sonrası bilgi sorularında doğru/yanlış kaydı üretir; diğer oyunların ölçüm kapsamı genişletilir
- [ ] Veri miktarı göstergesinin istatistiksel güven aralığı olmadığı kullanıcıya açıklanır
- [ ] Her cevap seçeneğinin tek tek ve sırayla sesli okunması (konu ve bilim soruları için mevcut kontrollerin yanında mevsim/giysi, örüntü ve gölge oyunlarına ortak seçenekleri sesli oku düğmesi eklendi; hayvan, harf, şekil ve farklı olanı bul oyunlarında seçenek başına sesli okuma mevcut)
- [ ] Hafıza kartı açıldığında resmin Türkçe adının sesli söylenmesi ve ses kuyruğunun kontrolü
- [ ] Hafıza kartları, sayı balonları, harf, mevsim/giysi, gölge, hayvan besleme, şekil, örüntü, farklı olanı bul ve bilim cevaplarında Android TV D-pad odak sırası, odak görünümü ve OK/Enter testi
- [ ] Türkçe TTS yüklü/yüklü değil durumlarının kontrolü
- [ ] Ses kapatma, konuşma kuyruğu ve ekran değişimlerinde sesin kesilmesi; kayıtlı ses tercihleri TTS başlatılmadan uygulanır; sesli yönerge kapatıldığında aktif konuşma ve bekleyen TTS kuyruğu temizlenir; ses kapatıldığında etkin AudioTrack durdurulur; TTS başlatma geri çağrısının ekran/Activity kapandıktan sonra yeniden ses motoru açmaması; kısa efektlerin eşzamanlı AudioTrack açmadan sıralı çalması ve kesintide kaynakların bırakılması (kaynak kodunda koruma eklendi, cihazda doğrulanmadı)
- [ ] Yaş grubuna göre zorluk seviyelerinin kontrolü; çevrimdışı beceri önerisi konu açılışında yaş düzeyinin en fazla bir alt/üst bandındaki soruları seçer, oturum içinde yanlış cevapta soru değiştirmez (zorluk sınırı ve gerçek soru seçimi için politika testleri eklendi, henüz çalıştırılmadı)

## 4. Telefon, tablet ve Android TV
- [ ] D-pad ile günlük süre uyarısı ve ilerleme sıfırlama onay/vazgeç eylemleri dâhil tüm ana menü, alt gezinme, kart, seçenek ve düğmeler arasında gezinme (ana sayfa kontrolleri, alt gezinme menüsü, müfredat kartları, ortak oyun geri/ses kontrolleri, boyama paleti/sayfa/temizle, ritim çubukları ve sepet nesnelerine görünür odak durumları eklendi; cihazda doğrulanmadı)
- [ ] OK/Enter, Geri ve dokunmatik girişlerin birlikte çalışması
- [ ] Görünür odak halkaları ve erişilebilir içerik açıklamaları (konu etkinliği cevap kartları, hafıza kartları, sayı balonları, harf, mevsim/giysi, gölge, hayvan besleme, şekil eşleştirme, örüntü, farklı olanı bul, bilim, ana sayfa/müfredat, ortak oyun üst çubuğu, boyama bölge seçimi, ritim ve sepet kontrolleri kapsama alındı; tüm ekranlar hâlâ test edilmeli)
- [ ] Küçük ekranlarda kaydırma, metin taşması ve kesilme kontrolü (konu cevap kartları uzun seçenek metinlerinde sabit yükseklik yerine en az yükseklik kullanacak şekilde düzeltildi; cihazda doğrulanmalı)
- [ ] Mi Box ve düşük RAM cihazlarda akıcılık, bellek ve ses performansı

## 5. Telif ve yayın
- [ ] Görsel, font, karakter adı, marka ve hikâye uyarlaması açısından telif/marka denetimi yapılır (eski çizgi roman kahramanı adı özgün genel kahraman adıyla değiştirildi; eski beceri kayıtları yeni konu kimliğine taşınır)
- [ ] Mevcut JPG/PNG ve launcher PNG görsellerinin kaynağı/lisansı doğrulanır; Fredoka/Nunito için SIL OFL 1.1 lisans metinleri repo ve APK raw kaynaklarına eklendi, mevcut TTF ikililerinin upstream sürüm hash'i eşleştirilir
- [ ] Kaynağı doğrulanamayan görseller/fontlar özgün veya sistem varlıklarıyla değiştirilir
- [ ] Harici ses, müzik, video, font veya veri seti lisansları kaydedilir
- [ ] Dokuz dilde tüm ekran, soru, açıklama ve sesli yönergelerin çevirileri tamamlanır (seçenekleri sesli oku ve tüm seçenekleri sırayla dinle düğmelerinin etiketleri dokuz dilde eklendi; uygulamanın geri kalan sabit Türkçe içerikleri henüz tam çevrilmedi)
- [ ] Release imza anahtarı ve Play App Signing kararı doğrulanır
- [ ] Son onaydan sonra debug APK ve gerekli release çıktıları üretilip gerçek cihazda kurulum testi yapılır

## Şu an açık kalan yayın kapıları
- Dokuz dil için oyun/soru içeriklerinin tamamı henüz çevrilmiş değildir.
- Bilim deneyi bilgi soruları şu an Türkçe sabit içeriktir; diğer dillerde yerelleştirilmelidir.
- Depodaki mevcut JPG/PNG ve launcher görsellerinin lisans/kaynakları henüz doğrulanmamıştır. Fredoka/Nunito aileleri için SIL OFL 1.1 metinleri eklendi; mevcut TTF ikililerinin upstream hash/sürüm eşleşmesi ayrıca doğrulanmalıdır.
- Android TV tüm ekranlarında D-pad uçtan uca test edilmemiştir.
- Gerçek cihaz performans ve çökme testleri henüz yapılmamıştır.
- Release imza dosyasının varlığı doğrulanmamıştır.

Bu aşamada CI yalnızca manuel birim test akışı sunar; APK derlemesi otomatik tetiklenmez.


## Sonraki Android TV odak iyileştirmeleri
- [x] Renkli ksilofondaki yedi nota tuşuna görünür odak çerçevesi eklendi.
- [x] Ortak `TactileButton` bileşeninin odak çerçevesi yüksek kontrastlı mor renge ve 5 dp kalınlığa çıkarıldı.
- [ ] Gerçek Android TV / Mi Box kumandasıyla D-pad gezinme, OK/Enter etkinleştirme ve odak sırası cihaz üzerinde doğrulanacak.

- [x] Boyama etkinliğinin renk paletindeki her renk Android TV kumandasıyla odaklanabilir; odaklanan renk daha kalın ve koyu çerçeveyle ayırt edilir.

- [x] Ebeveyn panelinde çocuk profili satırları ve günlük süre seçeneklerine yüksek kontrastlı Android TV D-pad odak çerçeveleri eklendi.
- [x] Ana sayfadaki mini oyun kartlarında yinelenen iç içe odak hedefi kaldırıldı; kartın tıklanabilir alanı tek odak hedefi olarak bırakıldı.
- [x] Ebeveyn doğrulama ekranına Android TV kumandasıyla kullanılabilen sayısal tuş takımı eklendi; dokunmatik klavye girişi de korundu. Gerçek kumanda testi son incelemede yapılacak.
- [x] Ebeveyn doğrulamasındaki sayısal tuşların her biri görünür D-pad odak çerçevesi aldı; ebeveyn panelindeki ses ve TTS anahtarlarının bulunduğu satırlara da odak çerçevesi eklendi.

- [x] Ebeveyn panelindeki profil ekleme, rapor paylaşma, ilerlemeyi sıfırlama ve doğrulama/kapama eylemleri ortak yüksek kontrastlı `TactileButton` odak görünümüne taşındı; gerçek kumanda testi son incelemede yapılacak.

- [x] Ebeveyn panelinde ilerlemeyi silme işlemi doğrudan çalıştırılmıyor; önce seçili çocuğun kayıtlarının silineceği açıklanıyor ve ayrı onay/vazgeç düğmeleri sunuluyor. Kumanda odak testi son incelemede yapılacak.
- [x] Şekil oyunundaki renk/şekil mod seçicilerine görünür D-pad odak çerçevesi eklendi.
- [x] Bilim deneylerinde yanlış cevap sonrası deneyle ilişkili kısa ipucu ekranda gösterilir ve sesli okunur; genel 'tekrar dene' mesajı yerine çocuğa düşünme yönü verir.
- [x] Bilim sorusunda yönergeyi sesli dinleme ve dört cevabın tamamını sırayla dinleme ayrı düğmelerdir; cevap kartlarında iç içe tıklanabilir ses simgeleri kaldırılarak her kart tek D-pad hedefi hâline getirildi.
- [x] Harf, şekil ve farklı olanı bul oyunlarında soru ve seçenekleri sırayla sesli dinleme ayrı düğmelerle sunulur; cevap kartlarından iç içe ses simgeleri kaldırılarak D-pad odak hedefleri sadeleştirildi.
- [x] Harf oyununa Türk alfabesinin 29 harfi eklendi; 3–4, 5–6 ve 7–10 yaş grupları için farklı harf havuzları tanımlandı. Ğ harfi, kelime içinde/sonunda fark ettirilen özel bir soruyla öğretilir.
- [x] Yeni 100 müfredat sorusunun 3–4 yaş bandındaki örnekleri somut kelime ve gözleme dayalı olacak şekilde sadeleştirildi; soru kökleri ve cevap seçenekleri yinelenme açısından statik tarandı.
- [x] Uzay/Bilim ekranında sekmeler, gezegen seçim kartları ve deney kartları için görünür D-pad odak çerçeveleri eklendi; gerçek kumanda ile gezinme/odak geri yükleme son incelemede doğrulanacak.
- [x] Ana sayfa yaş grubu seçicisi, şekil oyun modu seçicisi ve uzay/bilim sekmeleri `focusGroup` ile gruplanarak D-pad odak dolaşımı düzenlendi; cihaz doğrulaması bekliyor.
- [x] Harf oyunundaki büyük hedef kartı Android TV odağı için görünür çerçeve aldı ve TalkBack açıklaması eklendi; OK/dokunma ile yönergeyi dinleme davranışı korunur. Fiziksel cihaz testi son incelemede yapılacak.
- [x] Yaş uygunluğu statik taramasında 3–4 yaşa denk gelen bazı ilk soru örnekleri somutlaştırıldı: temel toplama 2+1'e indirildi; günün bölümü, hikâye dinleme ve temel örüntü soruları sadeleştirildi. Bu içerik düzenlemesi soru sayısını değiştirmez; 300 soru koşulu korunur.
- [x] Harf oyununun büyük hedef kartına görünür D-pad odak çerçevesi ve TalkBack açıklaması eklendi.
