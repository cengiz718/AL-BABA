package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblePink
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.ToyOrange
import kotlin.random.Random

data class TopicQuestion(
    val prompt: String,
    val speechPrompt: String,
    val visualEmoji: String,
    val options: List<Pair<String, String>>, // (emoji, label)
    val correctIndex: Int,
    val praiseSpeech: String,
    val minAge: Int = 3,
    val maxAge: Int = 10,
    val difficulty: Int = 1
)

data class CurriculumTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val domain: String,
    val emoji: String,
    val accentColor: Color,
    val questions: List<TopicQuestion>
)

data class DevelopmentDomain(
    val id: String,
    val title: String,
    val summary: String,
    val emoji: String,
    val accentColor: Color,
    val skills: List<String>,
    val linkedTopicId: String? = null
)

val DevelopmentDomains = listOf(
    DevelopmentDomain(
        id = "cognitive",
        title = "Bilişsel Gelişim",
        summary = "Dikkat, neden-sonuç, eşleştirme, gruplama, sıralama ve hafıza",
        emoji = "🧠",
        accentColor = BerryPurple,
        skills = listOf("Dikkat toplama", "Neden-sonuç", "Eşleştirme", "Gruplama", "Sıralama", "Problem çözme", "Hafıza"),
        linkedTopicId = "math_plus"
    ),
    DevelopmentDomain(
        id = "language",
        title = "Dil Gelişimi",
        summary = "Ses farkındalığı, kelime dağarcığı, hikaye tamamlama ve erken okuryazarlık",
        emoji = "💬",
        accentColor = TealSecondary,
        skills = listOf("Ses ayırt etme", "Kelime hazinesi", "Kendini ifade", "Hikaye tamamlama", "Çizgi çalışmaları"),
        linkedTopicId = "kelile_dimme"
    ),
    DevelopmentDomain(
        id = "motor",
        title = "Motor Gelişim",
        summary = "İnce motor (kalem, makas, boncuk, düğme) ve kaba motor (denge, zıplama, ritim)",
        emoji = "🤸",
        accentColor = ToyOrange,
        skills = listOf("Kalem tutma", "Makasla kesme", "Hamur yoğurma", "Boncuk dizme", "Denge & zıplama", "Top yakalama"),
        linkedTopicId = "art_craft"
    ),
    DevelopmentDomain(
        id = "social",
        title = "Sosyal ve Duygusal Gelişim",
        summary = "Duyguları tanıma, empati, paylaşma, sıra bekleme, kurallar ve özgüven",
        emoji = "💛",
        accentColor = SunnyTertiary,
        skills = listOf("Duygu tanıma", "Empati", "Paylaşma", "Sıra bekleme", "Kurallara uyma", "Özgüven"),
        linkedTopicId = "values_education"
    ),
    DevelopmentDomain(
        id = "selfcare",
        title = "Öz Bakım Becerileri",
        summary = "El-yüz yıkama, diş fırçalama, giyinme, toplama ve tehlikelerden korunma",
        emoji = "🪥",
        accentColor = MeadowGreen,
        skills = listOf("El-yüz yıkama", "Diş fırçalama", "Kendi giyinme", "Yemek yeme", "Eşya toplama", "Güvenlik"),
        linkedTopicId = "self_care"
    )
)

private data class QuestionSeed(val prompt:String,val visual:String,val answer:String,val wrong:List<String>,val explain:String)
private fun qs(p:String,v:String,a:String,w1:String,w2:String,e:String)=QuestionSeed(p,v,a,listOf(w1,w2),e)

/** Curated offline questions: meaningful prompts, plausible distractors and explanations. */
private val questionBank:Map<String,List<QuestionSeed>> = mapOf(
"kelile_dimme" to listOf(
qs("Arkadaşın sırrını paylaştı. Ne yapmalısın?","🤫","Sırrını korumalıyım","Herkese anlatmalıyım","Onunla alay etmeliyim","Güven arkadaşlığın temelidir."),
qs("İki arkadaş anlaşmazlık yaşarsa ne yapmalı?","🤝","Birbirini dinlemeli","Bağırmalı","Oyunu bozmalı","Dinlemek anlaşmayı kolaylaştırır."),
qs("Bir hata yaptığında ne yapmalısın?","💛","Özür dileyip düzeltmeliyim","Başkalarını suçlamalıyım","Saklamalıyım","Hataları kabul etmek öğrenmenin parçasıdır."),
qs("Bir söz vermeden önce ne düşünmeliyiz?","💬","Yapıp yapamayacağımızı","Sadece ödülü","Başkalarının eşyasını","Verdiğimiz sözü tutmak önemlidir.")),
"time_country" to listOf(
qs("Bir haftada kaç gün vardır?","📅","7","5","10","Bir hafta yedi günden oluşur."),
qs("Türkiye'nin başkenti hangisidir?","🇹🇷","Ankara","İstanbul","İzmir","Türkiye'nin başkenti Ankara'dır."),
qs("Saatin kısa akrebi neyi gösterir?","🕒","Saati","Saniyeyi","Hava durumunu","Kısa kol saatleri gösterir."),
qs("Dünden sonra hangi gün gelir?","🌅","Bugün","Geçen hafta","Yarın","Dün, bugün ve yarın zaman sırasını anlatır.")),
"values_education" to listOf(
qs("Yerde bulduğun kalemi ne yaparsın?","✏️","Sahibine veririm","Saklarım","Kırarım","Dürüstlük başkasının eşyasını iade etmektir."),
qs("Oyuna katılmak isteyen arkadaşına ne dersin?","🧒","Birlikte oynayalım","Seni istemiyoruz","Oyuncağı saklarım","Paylaşmak arkadaşlığı güçlendirir."),
qs("Yaşlı biri yardım isterse ne yaparsın?","🧓","Güvenli biçimde yardım çağırırım","Görmezden gelirim","Uzaklaşırım","Yardım ederken güvenli davranırız."),
qs("Arkadaşın başarılı olduğunda ne yaparsın?","🎉","Onu tebrik ederim","Alay ederim","Başarısını küçümserim","Başkalarının sevincini paylaşırız.")),
"math_plus" to listOf(
qs("8 + 5 işleminin sonucu kaçtır?","➕","13","12","14","Sekiz ile beşin toplamı on üçtür."),
qs("17 sayısından 9 çıkarırsak kaç kalır?","➖","8","7","9","On yediden dokuz çıkarınca sekiz kalır."),
qs("3, 6, 9, __ örüntüsünde sıradaki sayı nedir?","🔢","12","10","11","Her adımda üç ekleniyor."),
qs("Sepette 4 elma, diğerinde 6 elma var. Toplam kaç elma?","🍎","10","9","11","Dört ile altının toplamı ondur.")),
"seasons_weather" to listOf(
qs("Kar en çok hangi mevsimde yağar?","❄️","Kış","Yaz","İlkbahar","Kar çoğunlukla soğuk kış günlerinde yağar."),
qs("Bitkilerin büyümesi için hangisi gereklidir?","🌱","Su ve ışık","Plastik ve taş","Duman","Bitkiler suya ve ışığa ihtiyaç duyar."),
qs("Yazın güneşten korunmak için ne kullanırız?","🧢","Şapka","Atkı","Kalın eldiven","Şapka güneşten korunmaya yardımcı olur."),
qs("Gök gürültüsü hangi hava olayıyla duyulur?","⛈️","Fırtınalı yağmur","Sis","Açık hava","Gök gürültüsü fırtınalı bulutlarda oluşur.")),
"space_astronomy" to listOf(
qs("Dünya'nın ısı ve ışık kaynağı nedir?","☀️","Güneş","Ay","Mars","Güneş Dünya'ya ışık ve ısı verir."),
qs("Dünya'nın doğal uydusu hangisidir?","🌙","Ay","Venüs","Jüpiter","Ay, Dünya'nın doğal uydusudur."),
qs("Astronotlar uzayda ne giyer?","👨‍🚀","Uzay giysisi","Yağmurluk","Pijama","Uzay giysisi astronotu korur."),
qs("Güneş'e en yakın gezegen hangisidir?","🪐","Merkür","Dünya","Neptün","Merkür Güneş'e en yakın gezegendir.")),
"science_experiments" to listOf(
qs("Buz ısınınca neye dönüşür?","🧊","Suya","Kuma","Taşa","Buz eriyerek sıvı su olur."),
qs("Mıknatıs hangisini çekebilir?","🧲","Demir ataşı","Tahta kaşık","Kâğıt","Mıknatıs demir gibi bazı metalleri çeker."),
qs("Bitkinin kökleri ne işe yarar?","🌿","Su almak ve tutunmak","Uçmak","Işık üretmek","Kökler bitkiyi toprağa bağlar ve su alır."),
qs("Gölge oluşması için ne gerekir?","🔦","Işık ve ışığı kesen cisim","Sadece ses","Sadece su","Cisim ışığı engellediğinde gölge oluşur.")),
"islamic_values" to listOf(
qs("Yemeğe başlamadan önce hangi alışkanlık yapılır?","🍽️","Besmele çekmek","Yemeği israf etmek","Başkalarını itmek","Besmele güzel bir başlangıçtır."),
qs("Bir nimete sahip olduğumuzda ne yaparız?","🤲","Şükrederiz","İsraf ederiz","Kibirleniriz","Şükür nimetlerin kıymetini bilmektir."),
qs("Doğru sözlü olmak hangi değerdir?","💚","Dürüstlük","Kıskançlık","Savurganlık","Dürüstlük güven oluşturur."),
qs("İhtiyacı olan biriyle ne yapabiliriz?","🤝","İmkânımız ölçüsünde paylaşırız","Alay ederiz","Zarar veririz","Yardımlaşma ve merhamet önemlidir.")),
"opposites" to listOf(
qs("Sıcak kelimesinin zıttı hangisidir?","🌡️","Soğuk","Ilık","Islak","Sıcak ve soğuk zıt anlamlıdır."),
qs("Ağır olmayan nesne nasıldır?","🪶","Hafif","Derin","Geniş","Ağırın zıttı hafiftir."),
qs("Gece kelimesinin karşıtı nedir?","🌞","Gündüz","Akşam","Sabah","Gece ve gündüz günün farklı zamanlarıdır."),
qs("Mavi ile sarı boya karışınca hangi renk olur?","🎨","Yeşil","Mor","Turuncu","Mavi ve sarı karışınca yeşil oluşur.")),
"language_story" to listOf(
qs("Kedi yumuşak minderine uzandı ve ___. Cümleyi tamamla.","🐈","Dinlendi","Uçtu","Yüzdü","Cümlede anlam bütünlüğü aranır."),
qs("'Kitap' kelimesi hangi sesle başlar?","📚","K","M","S","Kitap kelimesinin ilk sesi K'dir."),
qs("Hikâyede olayların yaşandığı yere ne denir?","🏡","Mekân","Başlık","Nokta","Mekân olayların geçtiği yerdir."),
qs("Hangisi nezaket sözüdür?","💬","Lütfen","Çekil","Sus","Lütfen ve teşekkür ederim nazik ifadelerdir.")),
"nature" to listOf(
qs("Arılar çiçeklerden ne toplar?","🐝","Nektar","Kum","Kar","Arılar çiçeklerden nektar toplar."),
qs("Ağaçları korumak için ne yapmalıyız?","🌳","Gereksiz yere kesmemeliyiz","Dallarını kırmalıyız","Çöpleri dibine atmalıyız","Ağaçlar canlılar ve çevre için önemlidir."),
qs("Balıklar nerede yaşar?","🐟","Suda","Ağaçta","Toprağın üstünde","Balıklar suda yaşayan canlılardır."),
qs("Kâğıt atık nereye atılmalıdır?","♻️","Kâğıt geri dönüşüm kutusuna","Yere","Suya","Atıkları ayırmak kaynakları korur.")),
"emotions" to listOf(
qs("Arkadaşın oyuncağını kaybettiğinde ne hissedebilir?","😢","Üzüntü","Sevinç","Öfke","Başkalarının duygularını anlamaya çalışırız."),
qs("Korktuğunda ne yapabilirsin?","🫶","Güvendiğim yetişkine anlatırım","Tek başıma saklanırım","Kimseye söylemem","Duyguları paylaşmak destek almaya yardım eder."),
qs("Arkadaşın başarılı olduğunda ne yaparsın?","🎉","Onu tebrik ederim","Kıskanıp kırarım","Başarısını küçümserim","Empati başkasının sevincini paylaşmaktır."),
qs("Sinirlendiğinde sakinleşmek için ne deneyebilirsin?","🌬️","Yavaşça nefes almak","Eşya fırlatmak","Bağırmak","Yavaş nefes sakinleşmeye yardımcı olabilir.")),
"self_care" to listOf(
qs("Dişlerimizi ne zaman fırçalamalıyız?","🪥","Sabah ve akşam","Yılda bir","Sadece ağrıyınca","Düzenli diş fırçalamak ağız sağlığını korur."),
qs("Ellerimizi ne zaman yıkamalıyız?","🧼","Tuvaletten sonra ve yemekten önce","Sadece uyurken","Hiçbir zaman","El yıkamak mikropların yayılmasını azaltır."),
qs("Karşıdan karşıya nereden geçmeliyiz?","🚸","Yaya geçidinden ve yetişkinle","Araçların arasından","Koşarak her yerden","Trafikte güvenli geçiş noktalarını kullanırız."),
qs("Tanımadığın biri seni çağırırsa ne yapmalısın?","🛡️","Hayır deyip güvendiğim yetişkine giderim","Onunla giderim","Adresimi veririm","Tanımadığımız kişilerle güvenli sınırları koruruz.")),
"values" to listOf(
qs("Trafik ışığında kırmızı yanınca ne yapılır?","🚦","Durulur","Hızlanılır","Yola çıkılır","Kırmızı ışık dur anlamına gelir."),
qs("Kütüphanede nasıl davranmalıyız?","📖","Sessiz ve özenli","Bağırarak","Kitapları yırtarak","Ortak alanlarda saygılı davranırız."),
qs("Çöpleri nereye atmalıyız?","🗑️","Çöp kutusuna","Sokağa","Dere yatağına","Çevre temizliği ortak sorumluluğumuzdur."),
qs("Sırada beklerken ne yapmalıyız?","🧍","Sıramızı korumalıyız","Öne geçmeliyiz","Başkalarını itmeliyiz","Sıra beklemek adil davranıştır.")),
"art_craft" to listOf(
qs("Makas kullanırken nasıl davranmalıyız?","✂️","Ucu kendimizden uzağa tutmalıyız","Koşarken sallamalıyız","Arkadaşımıza çevirmeliyiz","Kesici araçları dikkatli ve yetişkin gözetiminde kullanırız."),
qs("Ritmi sürdürmek için ne yaparız?","🥁","Düzenli tekrar ederiz","Rastgele dururuz","Koşarız","Ritim belirli aralıklarla tekrar eder."),
qs("Hamura şekil verirken hangi beceri gelişir?","👐","İnce motor becerisi","Uyku","İşitme","Yoğurma el kaslarını çalıştırır."),
qs("Kırmızı ve beyaz karışınca hangi renk oluşur?","🖌️","Pembe","Yeşil","Mavi","Kırmızı ile beyaz pembe tonları oluşturur.")),
"english" to listOf(
qs("'Apple' kelimesinin Türkçesi nedir?","🍎","Elma","Armut","Muz","Apple, elma demektir."),
qs("'Good morning' ne zaman söylenir?","🌅","Sabah","Gece","Veda ederken","Good morning günaydın demektir."),
qs("'Blue' hangi renktir?","🔵","Mavi","Kırmızı","Sarı","Blue, mavi demektir."),
qs("'Cat' hangi hayvandır?","🐱","Kedi","Köpek","Kuş","Cat, kedi demektir.")),
"shapes_3d" to listOf(
qs("Top hangi üç boyutlu şekle benzer?","⚽","Küre","Küp","Silindir","Top bir küreye benzer."),
qs("Zar hangi geometrik cisme benzer?","🎲","Küp","Koni","Küre","Zarın altı kare yüzü vardır."),
qs("Konserve kutusu hangi cisme benzer?","🥫","Silindir","Küre","Piramit","Silindirin iki dairesel tabanı bulunur."),
qs("Üç kenarı olan düz şekil hangisidir?","🔺","Üçgen","Kare","Daire","Üçgenin üç kenarı vardır.")),
"animals_feed" to listOf(
qs("İnek yavrusuna ne denir?","🐄","Buzağı","Kuzu","Tay","İneğin yavrusu buzağıdır."),
qs("Hangisi yumurtlayarak çoğalır?","🐔","Tavuk","Kedi","Koyun","Tavuk yumurtlayarak çoğalır."),
qs("Deve hangi ortama uyumludur?","🐪","Çöl","Buzul","Derin deniz","Develer kurak ortama uyum sağlar."),
qs("Arıların doğaya katkısı nedir?","🌼","Tozlaşmaya yardım etmek","Ağaçları kesmek","Suyu kirletmek","Arılar bitkilerin tozlaşmasına katkıda bulunur.")),
"number_balloons" to listOf(
qs("🎈🎈🎈🎈 kaç balon var?","🎈","4","3","5","Balonları tek tek say: dört."),
qs("12 sayısından sonra hangisi gelir?","🔢","13","11","15","On ikiden sonra on üç gelir."),
qs("5 çift ayakkabı kaç tek ayakkabı eder?","👟","10","5","15","Beş çift on ayakkabıdır."),
qs("20 sayısının bir eksiği kaçtır?","🔟","19","18","21","Yirmiden bir çıkarınca on dokuz kalır.")),
"shadow_game" to listOf(
qs("Gölge hangi yönde oluşur?","🌤️","Işığın geldiği yönün tersinde","Işığın içinde","Her zaman yukarıda","Gölge ışığın engellendiği tarafta oluşur."),
qs("Işık kaynağına yaklaşan cismin gölgesi genellikle nasıl değişir?","🔦","Büyür","Yok olur","Mavi olur","Işık kaynağına yaklaşınca gölge büyüyebilir."),
qs("Hangisi belirgin gölge oluşturur?","📦","Karton kutu","Temiz cam","Şeffaf su","Opak cisimler ışığı engeller."),
qs("Gölge oyunu için hangi ışık kaynağı kullanılabilir?","💡","El feneri","Yastık","Kaşık","El feneri ışık kaynağıdır.")),
"odd_one" to listOf(
qs("Elma, armut, muz, havuç: farklı olan hangisi?","🥕","Havuç","Elma","Armut","Havuç sebzedir; diğerleri meyvedir."),
qs("Kedi, köpek, kuş, masa: canlı olmayan hangisi?","🪑","Masa","Kedi","Kuş","Masa canlı değildir."),
qs("Kare, üçgen, daire, salı: şekil olmayan hangisi?","📅","Salı","Kare","Daire","Salı haftanın bir günüdür."),
qs("Otobüs, bisiklet, tren, çilek: taşıt olmayan hangisi?","🍓","Çilek","Tren","Bisiklet","Çilek bir meyvedir.")),
"letters_abc" to listOf(
qs("'Arı' kelimesi hangi harfle başlar?","🐝","A","E","O","Arı kelimesinin ilk harfi A'dır."),
qs("'Masa' kelimesi kaç hecedir?","🪑","2","1","3","Ma-sa iki hecedir."),
qs("Hangisi sesli harftir?","🔤","E","K","T","E bir sesli harftir."),
qs("'Balık' kelimesinin son harfi hangisidir?","🐟","K","B","A","Balık kelimesi K harfiyle biter.")),
"memory_cards" to listOf(
qs("Aynı resmi bul: 🍎","🧠","🍎","🚗","🐟","Görseli hatırlayıp eşleştir."),
qs("Önce kedi, sonra köpek vardı. İlk hangisiydi?","🐾","Kedi","Köpek","Kuş","Sıralamayı aklında tut."),
qs("3, 1, 4 sayılarında ortadaki sayı hangisi?","🔢","1","3","4","Dizinin ortasındaki sayı birdir."),
qs("İçmek için hangi nesne kullanılır?","🥛","Bardak","Kaşık","Tabak","Nesnelerin işlevlerini hatırla.")),
"pattern_logic" to listOf(
qs("🔴 🔵 🔴 🔵 __ sırada ne gelir?","🧩","🔴","🟢","🟡","Kırmızı ve mavi sırayla tekrar ediyor."),
qs("2, 4, 6, 8, __ dizisini tamamla.","🔢","10","9","12","Her adımda iki ekleniyor."),
qs("⭐ ⭐ 🌙 ⭐ ⭐ 🌙 __ sıradaki şekil?","🌟","⭐","🌙","☀️","İki yıldızdan sonra ay geliyor."),
qs("Pazartesi, Salı, Çarşamba, __ hangi gün gelir?","📆","Perşembe","Pazar","Cuma","Haftanın günleri sırayla ilerler.")),
"hero_wolf" to listOf(
qs("Kahraman, arkadaşı zorlanınca ne yapar?","🦸","Yardım eder","Küçümser","Uzaklaşır","Gerçek cesaret iyilikle birlikte olur."),
qs("Bilge kurt tehlike görünce ne yapmalı?","🐺","Güvenli yere geçip yetişkine haber vermeli","Tek başına yaklaşmalı","Saklamalı","Güvenlik için yardım istemek önemlidir."),
qs("Takım bir görevi nasıl başarır?","🤜🤛","İş birliği yaparak","Birbirini dinlemeyerek","Kuralları bozarak","İş birliği ortak başarı sağlar."),
qs("Bir kahramanın önemli gücü hangisidir?","❤️","Cesaret ve merhamet","Başkalarını korkutmak","Kuralları çiğnemek","Güç başkalarına zarar vermek için kullanılmaz."))
)
 
private val additionalQuestionBank: Map<String, List<QuestionSeed>> = mapOf(
    "kelile_dimme" to listOf(
        qs("Arkadaşın hata yaptığında nasıl davranırsın?","🤝","Nazikçe yardım ederim","Alay ederim","Onu iterim","İyilik ve anlayış arkadaşlığı güçlendirir."),
        qs("Bir söz verdiğinde ne yapmalısın?","🤞","Sözünü tutmaya çalışmalısın","Hemen unutmalısın","Başkalarını suçlamalısın","Güvenilir olmak verdiğimiz sözlere dikkat etmektir."),
        qs("Zor bir işe başlamadan önce ne yapmak yararlıdır?","🧠","Düşünüp plan yapmak","Rastgele davranmak","Vazgeçmek","Plan yapmak işi daha kolay tamamlamaya yardım eder."),
        qs("İki arkadaş anlaşamazsa önce ne yapmalıdır?","💬","Sakin konuşup birbirini dinlemeli","Bağırmalı","Birbirini suçlamalı","Dinlemek anlaşmayı kolaylaştırır.")
    ),
    "time_country" to listOf(
        qs("Bir yılın ilk ayı hangisidir?","🗓️","Ocak","Aralık","Haziran","Takvimde yıl Ocak ayıyla başlar."),
        qs("Bir yılda kaç ay bulunur?","🗓️","12","10","7","Bir yıl on iki aydan oluşur."),
        qs("Türkiye'nin başkenti hangi şehirdir?","🇹🇷","Ankara","İstanbul","İzmir","Türkiye'nin başkenti Ankara'dır."),
        qs("Bir gün kaç saattir?","🕒","24","12","60","Bir gün yirmi dört saattir.")
    ),
    "values_education" to listOf(
        qs("Birisi sana yardım ettiğinde ne söyleyebilirsin?","😊","Teşekkür ederim","Sus","Git","Teşekkür etmek nezaket gösterir."),
        qs("Yanlışlıkla arkadaşına çarptığında ne yaparsın?","💛","Özür dilerim","Gülerim","Suçlarım","Özür dilemek sorumluluk almaktır."),
        qs("Oyuncağını paylaşmak hangi davranıştır?","🧸","Paylaşma","İsraf","Kabalık","Paylaşmak birlikte oynamayı kolaylaştırır."),
        qs("Birisi konuşurken nasıl davranmalıyız?","👂","Sözünü kesmeden dinlemeliyiz","Bağırmalıyız","Uzaklaşmalıyız","Saygılı dinlemek iletişimi güçlendirir.")
    ),
    "math_plus" to listOf(
        qs("3 + 2 kaç eder?","➕","5","4","6","Üçün üzerine iki ekleyince beş olur."),
        qs("10 - 3 kaç eder?","➖","7","6","8","Ondan üç çıkarınca yedi kalır."),
        qs("6 + 4 işleminin sonucu nedir?","🔟","10","9","11","Altı ile dördün toplamı ondur."),
        qs("15 - 5 işleminin sonucu nedir?","🧮","10","9","12","On beşten beş çıkarınca on kalır.")
    ),
    "seasons_weather" to listOf(
        qs("Kış mevsiminde hava genellikle nasıldır?","❄️","Soğuk","Çok sıcak","Her zaman kuru","Kış mevsiminde hava çoğu yerde soğur."),
        qs("İlkbaharda doğada neler görülür?","🌷","Çiçekler açar","Yapraklar hep dökülür","Kar her yerde erimez","İlkbaharda birçok bitki yeniden büyür."),
        qs("Yağmur yağarken dışarıda ne kullanabiliriz?","☔","Şemsiye","Güneş gözlüğü","Yelpaze","Şemsiye yağmurdan korunmaya yardım eder."),
        qs("Hava sıcaklığını hangi araç ölçer?","🌡️","Termometre","Cetvel","Tartı","Termometre sıcaklığı ölçer.")
    ),
    "space_astronomy" to listOf(
        qs("Güneş nedir?","☀️","Bir yıldız","Bir gezegen","Bir uydu","Güneş kendi ışığını üreten bir yıldızdır."),
        qs("Dünya hangi gök cismi türüdür?","🌍","Gezegen","Yıldız","Kuyruklu yıldız","Dünya Güneş'in çevresinde dolanan bir gezegendir."),
        qs("Ay'ın ışığı nereden gelir?","🌙","Güneş ışığını yansıtır","Kendi lambası vardır","Ateşten oluşur","Ay, Güneş'ten gelen ışığı yansıtır."),
        qs("Gece ve gündüzün oluşmasının temel nedeni nedir?","🌎","Dünya'nın kendi çevresinde dönmesi","Ay'ın renk değiştirmesi","Bulutların hareketi","Dünya döndükçe farklı bölgeleri Güneş'e yönelir.")
    ),
    "science_experiments" to listOf(
        qs("Su çok soğuyup donunca neye dönüşür?","🧊","Buz","Buhar","Kum","Su donduğunda buz olur."),
        qs("Su ısıtıldığında bir kısmı neye dönüşebilir?","♨️","Su buharına","Taşa","Toprağa","Isınan su buharlaşabilir."),
        qs("Bir bitkinin büyümesine hangisi yardım eder?","🌱","Su ve ışık","Plastik","Kuru taş","Bitkiler büyümek için suya ve ışığa ihtiyaç duyar."),
        qs("Opak bir cisim ışığın önüne konursa ne oluşabilir?","🔦","Gölge","Gökkuşağı","Kar","Işığı engelleyen cisim gölge oluşturabilir.")
    ),
    "islamic_values" to listOf(
        qs("Bir eve girerken hangi güzel davranış yapılır?","🚪","Selam vermek","Bağırmak","Eşyaları dağıtmak","Selamlaşmak güzel bir nezaket davranışıdır."),
        qs("İhtiyaç sahibine yardım etmek hangi değerdir?","🤲","Yardımlaşma","Kibir","İsraf","Yardımlaşma ve merhamet önemlidir."),
        qs("Temiz olmak neden önemlidir?","🧼","Sağlığımızı korumaya yardım eder","Eşyaları kirletir","Zamanı durdurur","Temizlik sağlığımız için önemlidir."),
        qs("Güzel bir davranış gördüğümüzde ne yapabiliriz?","🌟","Takdir edip örnek alabiliriz","Alay edebiliriz","Kızabiliriz","İyi davranışları fark etmek onları çoğaltır.")
    ),
    "opposites" to listOf(
        qs("Büyük kelimesinin zıttı hangisidir?","🐘","Küçük","Uzun","Geniş","Büyük ve küçük zıt anlamlıdır."),
        qs("Hızlı kelimesinin zıttı nedir?","🐢","Yavaş","Çabuk","Erken","Hızlı ve yavaş zıt anlamlıdır."),
        qs("Boş olmayan kap nasıldır?","🥛","Dolu","Kırık","Hafif","Boşun zıttı doludur."),
        qs("Kapalı kapının karşıtı nedir?","🚪","Açık","Uzun","Dar","Kapalı ve açık zıt anlamlıdır.")
    ),
    "language_story" to listOf(
        qs("Cümleye başlarken ilk harf genellikle nasıl yazılır?","✍️","Büyük harfle","Sayıyla","Noktayla","Cümle büyük harfle başlar."),
        qs("Düz bir cümlenin sonuna hangi işaret konur?","📝","Nokta","Virgül yerine hiçbir işaret","Soru işareti her zaman","Düz cümlenin sonuna nokta konur."),
        qs("'Ka-lem' kelimesi kaç hecedir?","✏️","2","1","3","Kalem iki heceden oluşur."),
        qs("'Kelebek' kelimesi kaç hecedir?","🦋","3","2","4","Ke-le-bek üç hecedir.")
    ),
    "nature" to listOf(
        qs("Bitkinin kökleri onu nereye bağlar?","🌳","Toprağa","Gökyüzüne","Buluta","Kökler bitkiyi toprağa bağlar."),
        qs("Yağmur suyu doğada en çok neye yardım eder?","🌧️","Bitkilerin büyümesine","Taşların uçmasına","Güneşin sönmesine","Yağmur bitkilere su sağlar."),
        qs("Kuşlar yavruları için genellikle ne yapar?","🐦","Yuva hazırlar","Denizde yaşar","Ağaçları boyar","Birçok kuş yavruları için yuva yapar."),
        qs("Ormanlar hangi canlılara yaşam alanı sağlar?","🌲","Birçok hayvana","Sadece oyuncaklara","Yalnızca araçlara","Ormanlar pek çok canlıya ev olur.")
    ),
    "emotions" to listOf(
        qs("Arkadaşın üzgünse ona nasıl destek olabilirsin?","🫂","Yanında olup dinleyebilirsin","Onunla alay edebilirsin","Onu itebilirsin","Dinlemek ve destek olmak iyi hissettirebilir."),
        qs("Sevindiğinde duygunu nasıl paylaşabilirsin?","😄","Güzel sözlerle anlatabilirsin","Eşyaları kırabilirsin","Başkalarını korkutabilirsin","Duyguları sözlerle paylaşabiliriz."),
        qs("Öfkelendiğinde sakinleşmek için ne yapabilirsin?","🌬️","Yavaşça nefes alabilirsin","Eşya fırlatabilirsin","Birini itebilirsin","Yavaş nefes almak sakinleşmeye yardım eder."),
        qs("Bir konuda yardıma ihtiyacın varsa ne yapmalısın?","🙋","Güvendiğin bir yetişkine söylemelisin","Saklamalısın","Tehlikeli bir şey denemelisin","Yardım istemek güvenli bir davranıştır.")
    ),
    "self_care" to listOf(
        qs("Arabada yolculuk ederken ne takmalıyız?","🚗","Emniyet kemeri","Atkı","Şapka","Emniyet kemeri yolculuk güvenliğini artırır."),
        qs("Ellerimizi yıkarken ne kullanmak yararlıdır?","🧼","Sabun ve su","Kum","Boya","Sabun ve su temizlik sağlar."),
        qs("Dişlerimizi düzenli fırçalamak neye yardım eder?","🪥","Ağız sağlığına","Ayakkabı temizliğine","Saç uzamasına","Diş fırçalamak ağız sağlığını korumaya yardım eder."),
        qs("Türkiye'de acil yardım için hangi numara aranır?","📞","112","1555","9999","Türkiye'de acil çağrı numarası 112'dir.")
    ),
    "values" to listOf(
        qs("Yaya geçidinde karşıya geçmeden önce ne yapmalıyız?","🚸","Trafiği kontrol etmeliyiz","Gözümüzü kapatmalıyız","Koşarak çıkmalıyız","Karşıya geçerken güvenliği kontrol etmek gerekir."),
        qs("Diş fırçalarken musluğu nasıl kullanmalıyız?","🚰","Gereksiz yere açık bırakmamalıyız","Sonuna kadar açık tutmalıyız","Suyu yere akıtmalıyız","Suyu dikkatli kullanmak tasarruf sağlar."),
        qs("Kütüphaneden aldığımız kitabı bitirince ne yaparız?","📚","Zamanında geri veririz","Yırtarız","Saklarız","Ödünç alınan eşyaları geri vermek sorumluluktur."),
        qs("Parkta oynadıktan sonra çöplerimizi ne yaparız?","🗑️","Çöp kutusuna atarız","Yere bırakırız","Ağaca asarız","Ortak alanları temiz tutmalıyız.")
    ),
    "art_craft" to listOf(
        qs("Resimde kırmızı, sarı ve mavi hangi renklerdir?","🎨","Ana renkler","Sadece soğuk renkler","Saydam renkler","Kırmızı, sarı ve mavi geleneksel ana renklerdir."),
        qs("Kil veya oyun hamuruna şekil vermek hangi beceriyi çalıştırır?","👐","El ve parmak kaslarını","Sadece görmeyi","İşitmeyi","Hamur çalışmaları ince motor becerilerini destekler."),
        qs("Makasla çalışırken kimden yardım istemeliyiz?","✂️","Gerektiğinde bir yetişkinden","Tanımadığımız kişiden","Kimseye söylememeliyiz","Kesici araçları dikkatli ve güvenli kullanmalıyız."),
        qs("Düzenli aralıklarla tekrarlanan seslere ne denir?","🥁","Ritim","Gölge","Koku","Ritim seslerin düzenli tekrarını içerir.")
    ),
    "english" to listOf(
        qs("'Hello' kelimesi Türkçede ne demektir?","👋","Merhaba","Hoşça kal","Lütfen","Hello, merhaba demektir."),
        qs("'Thank you' ne anlama gelir?","🙏","Teşekkür ederim","Günaydın","İyi geceler","Thank you, teşekkür ederim demektir."),
        qs("'Dog' hangi hayvandır?","🐶","Köpek","Kedi","Kuş","Dog, köpek demektir."),
        qs("'Green' hangi renktir?","🟢","Yeşil","Mavi","Sarı","Green, yeşil demektir.")
    ),
    "shapes_3d" to listOf(
        qs("Bir küpün kaç kare yüzü vardır?","🎲","6","4","8","Küpün altı kare yüzü vardır."),
        qs("Silindirin kaç dairesel tabanı bulunur?","🥫","2","1","3","Silindirin iki dairesel tabanı vardır."),
        qs("Koni hangi özelliğe sahiptir?","🍦","Bir dairesel taban ve bir tepe noktası","Altı kare yüz","Hiç köşesi olmayan yuvarlak yüzey","Koninin bir dairesel tabanı ve bir tepe noktası vardır."),
        qs("Kürenin köşesi var mıdır?","⚽","Hayır, köşesi yoktur","Üç köşesi vardır","Altı köşesi vardır","Kürenin düz köşeleri bulunmaz.")
    ),
    "animals_feed" to listOf(
        qs("Atın yavrusuna ne denir?","🐴","Tay","Buzağı","Kuzu","Atın yavrusu taydır."),
        qs("Koyunun yavrusuna ne denir?","🐑","Kuzu","Tay","Yavru kedi","Koyunun yavrusu kuzudur."),
        qs("Balıklar sudaki oksijeni çoğunlukla hangi organıyla alır?","🐟","Solungaçlarıyla","Kanatlarıyla","Kulaklarıyla","Balıklar solungaçlarıyla sudaki oksijeni alır."),
        qs("Kuşların vücudunu çoğunlukla ne kaplar?","🪶","Tüyler","Pullar","Yün","Kuşların vücudunu tüyler kaplar.")
    ),
    "number_balloons" to listOf(
        qs("6 + 3 kaç eder?","🎈","9","8","10","Altı ile üçün toplamı dokuzdur."),
        qs("14 - 4 kaç eder?","🔢","10","9","11","On dört eksi dört on eder."),
        qs("Üç grupta ikişer balon varsa toplam kaç balon vardır?","🎈","6","5","8","Üç kere iki altı eder."),
        qs("18 sayısına 2 eklersek kaç olur?","🔟","20","19","21","On sekiz artı iki yirmidir.")
    ),
    "shadow_game" to listOf(
        qs("Saydam cam genellikle nasıl bir gölge oluşturur?","🪟","Belirsiz veya çok hafif","Çok koyu","Her zaman renkli","Saydam cisimler ışığın çoğunu geçirir."),
        qs("Bir cisim ışık kaynağına yaklaştırılırsa gölgesi genellikle ne olur?","🔦","Büyüyebilir","Her zaman küçülür","Rengi değişir","Işık kaynağına yaklaşan cismin gölgesi büyüyebilir."),
        qs("Işık çoğunlukla nasıl yayılır?","💡","Doğrusal olarak","Sadece daire çizerek","Sadece aşağıya","Işık saydam ortamda doğrusal yayılır."),
        qs("Işığı geçirmeyen cisme ne denir?","📦","Opak","Saydam","Parlak","Opak cisimler ışığı geçirmez.")
    ),
    "odd_one" to listOf(
        qs("Elma, armut, şeftali, sandalye: farklı olan hangisi?","🪑","Sandalye","Elma","Şeftali","Sandalye eşya, diğerleri meyvedir."),
        qs("İlkbahar, yaz, sonbahar, pazartesi: farklı olan hangisi?","📅","Pazartesi","Yaz","Sonbahar","Pazartesi haftanın günüdür, diğerleri mevsimdir."),
        qs("Araba, tren, uçak, portakal: farklı olan hangisi?","🍊","Portakal","Araba","Tren","Portakal meyvedir, diğerleri taşıttır."),
        qs("Kedi, tavşan, köpek, masa: farklı olan hangisi?","🪑","Masa","Kedi","Tavşan","Masa canlı değildir.")
    ),
    "letters_abc" to listOf(
        qs("'Balon' kelimesi hangi harfle başlar?","🎈","B","D","M","Balon B harfiyle başlar."),
        qs("'Elma' kelimesi kaç hecedir?","🍎","2","1","3","El-ma iki hecedir."),
        qs("Türkçede hangisi sesli harftir?","🔤","Ö","R","S","Ö Türkçedeki sesli harflerden biridir."),
        qs("'Kelebek' kelimesi kaç hecedir?","🦋","3","2","4","Ke-le-bek üç hecedir.")
    ),
    "memory_cards" to listOf(
        qs("Kırmızı, mavi, sarı sıralamasında ilk renk hangisidir?","🧠","Kırmızı","Mavi","Sarı","Sıralamanın ilk öğesi kırmızıdır."),
        qs("5, 2, 8 sıralamasında ikinci sayı hangisidir?","🔢","2","5","8","Sıralamada ikinci sayı ikidir."),
        qs("Kaşık, çatal, kaşık dizisinde hangi nesne tekrar eder?","🥄","Kaşık","Çatal","Tabak","Kaşık iki kez görülür."),
        qs("Kedi, top, ağaç sıralamasında sonuncu hangisidir?","🌳","Ağaç","Kedi","Top","Dizinin son öğesi ağaçtır.")
    ),
    "pattern_logic" to listOf(
        qs("1, 3, 5, 7, __ dizisini tamamla.","🔢","9","8","10","Sayılar ikişer artıyor."),
        qs("Kırmızı, mavi, kırmızı, mavi, __ sırada ne gelir?","🔴","Kırmızı","Sarı","Yeşil","Renkler sırayla tekrar ediyor."),
        qs("Pazartesi, Çarşamba, Cuma, __ dizisinde sonra hangi gün gelir?","📆","Pazar","Cumartesi","Salı","Dizide günler ikişer gün ilerliyor."),
        qs("2, 4, 8, 16, __ dizisini tamamla.","🧩","32","24","18","Her sayı bir öncekinin iki katıdır.")
    ),
    "hero_wolf" to listOf(
        qs("Tehlikeli bir durum gördüğünde ne yapmalısın?","🛡️","Uzaklaşıp güvendiğin yetişkine haber vermelisin","Tek başına yaklaşmalısın","Saklamalısın","Güvenlik için yetişkinden yardım istemek önemlidir."),
        qs("Takım arkadaşın düştüğünde nasıl davranırsın?","🤝","Yardım eder ve gerekirse yetişkine seslenirim","Gülerim","Onu yalnız bırakırım","Dayanışma arkadaşlarımızı desteklemektir."),
        qs("Gerçek güç nasıl kullanılmalıdır?","❤️","Başkalarını korumak ve iyilik yapmak için","Başkalarını korkutmak için","Kuralları bozmak için","Güç sorumlulukla ve iyilik için kullanılmalıdır."),
        qs("Bir sır seni korkutuyor veya güvensiz hissettiriyorsa ne yapmalısın?","🗣️","Güvendiğin bir yetişkine anlatmalısın","Kimseye söylememelisin","Tek başına çözmelisin","Güvenli olmayan durumları yetişkinle paylaşmak gerekir.")
    )
)

private val extendedQuestionBank: Map<String, List<QuestionSeed>> = mapOf(
    "kelile_dimme" to listOf(
        qs("Arkadaşın oyuna katılamadığında ne yapabilirsin?","🤝","Ona uygun bir rol önerebilirim","Onu küçümserim","Oyunu bozmasını isterim","Herkesin katılabileceği bir yol aramak arkadaşlığı güçlendirir."),
        qs("Bir işi başaramadığında en iyi sonraki adım nedir?","🧩","Yeniden deneyip yardım istemek","Her şeyi bırakmak","Başkalarını suçlamak","Denemek ve gerektiğinde yardım istemek öğrenmeyi destekler."),
        qs("Bir arkadaşının fikri senden farklıysa ne yapmalısın?","💬","Neden böyle düşündüğünü dinlemeliyim","Sözünü kesmeliyim","Onunla alay etmeliyim","Farklı fikirleri dinlemek birlikte düşünmeyi sağlar."),
        qs("Bir grup karar verirken nasıl davranmak gerekir?","👥","Herkesin fikrine sırayla kulak vermek","Sadece en yüksek sesle konuşanı seçmek","Kimseyi dinlememek","Sırayla konuşmak adil karar vermeye yardım eder.")
    ),
    "time_country" to listOf(
        qs("Dört mevsimden sonra yıl içinde hangi döngü yeniden başlar?","🌍","Mevsimler yeniden başlar","Hafta biter ve kaybolur","Saat durur","Mevsimler yıl boyunca sırayla tekrar eder."),
        qs("Saat 3'ten bir saat sonra saat kaç olur?","🕒","4","2","5","Üçe bir saat ekleyince dört olur."),
        qs("Bir ayın gün sayısını öğrenmek için neye bakabiliriz?","📅","Takvime","Termometreye","Cetvele","Takvim ayların günlerini gösterir."),
        qs("Türkiye hangi kıtalar arasında yer alır?","🌉","Asya ve Avrupa","Afrika ve Amerika","Avustralya ve Antarktika","Türkiye topraklarının bir bölümü Asya'da, bir bölümü Avrupa'dadır.")
    ),
    "values_education" to listOf(
        qs("Sıranı beklemek hangi davranışı gösterir?","⏳","Sabır ve saygı","Kızgınlık","İsraf","Sıraya uymak başkalarının hakkına saygı göstermektir."),
        qs("Ortak kullanılan oyuncağı bitirince ne yapmalısın?","🧸","Yerine bırakmalıyım","Saklamalıyım","Kırmalıyım","Ortak eşyaları düzenli bırakmak sorumluluktur."),
        qs("Bir arkadaşın konuşurken hangi davranış uygundur?","👂","Onu dikkatle dinlemek","Başka yere bağırmak","Sözünü sürekli kesmek","Dikkatle dinlemek saygı gösterir."),
        qs("Bir grup çalışmasında görevini tamamlayınca ne yapmalısın?","✅","Grubun ihtiyacını sorup destek olmalıyım","Herkesi bırakıp gitmeliyim","Başkalarının işini bozmalıyım","İş birliği ortak hedefe ulaşmayı kolaylaştırır.")
    ),
    "math_plus" to listOf(
        qs("1 + 2 kaç eder?","➕","3","2","4","Bir ile iki toplam üç eder."),
        qs("9 - 4 kaç eder?","➖","5","4","6","Dokuzdan dört çıkarınca beş kalır."),
        qs("12 + 15 kaç eder?","🧮","27","26","28","On iki ile on beşin toplamı yirmi yedidir."),
        qs("6 × 4 işleminin sonucu kaçtır?","✖️","24","20","18","Altı kere dört yirmi dört eder.")
    ),
    "seasons_weather" to listOf(
        qs("Güneşli havada gözlerimizi parlak ışıktan korumak için ne kullanabiliriz?","🕶️","Güneş gözlüğü","Kalın eldiven","Atkı","Güneş gözlüğü parlak ışığı azaltmaya yardımcı olur."),
        qs("Rüzgârlı havada uçurtma uçururken neye dikkat etmeliyiz?","🪁","Güvenli ve açık bir alan seçmeliyiz","Elektrik tellerine yaklaşmalıyız","Yola çıkmalıyız","Uçurtma elektrik tellerinden ve trafikten uzakta uçurulmalıdır."),
        qs("Yağmurdan sonra gökyüzünde bazen ne görülebilir?","🌈","Gökkuşağı","Kutup ışığı her zaman","Kar tanesi","Güneş ışığı su damlalarında kırılıp gökkuşağı oluşturabilir."),
        qs("Hava tahminini öğrenmek için hangi kaynağa bakabiliriz?","🌦️","Güvenilir hava durumu raporuna","Yemek tarifine","Müzik listesine","Hava durumu raporları beklenen koşulları bildirir.")
    ),
    "space_astronomy" to listOf(
        qs("Dünya'ya en yakın yıldız hangisidir?","☀️","Güneş","Kutup Yıldızı","Sirius","Güneş Dünya'ya en yakın yıldızdır."),
        qs("Astronotlar uzayda hangi aracı kullanabilir?","🚀","Uzay aracı","Denizaltı","Tren","Uzay araçları astronotları uzaya taşır."),
        qs("Ay, Dünya'nın çevresinde ne yapar?","🌙","Dolanır","Kendi ışığını üretir","Bir yıldız olur","Ay, Dünya'nın çevresinde dolanır."),
        qs("Gezegenler hangi gök cisminin çevresinde dolanır?","☀️","Bir yıldızın","Bir dağın","Bir bulutun","Güneş Sistemi'ndeki gezegenler Güneş'in çevresinde dolanır.")
    ),
    "science_experiments" to listOf(
        qs("Buz ısındığında önce ne olur?","🧊","Erimeye başlar","Taşa dönüşür","Metal olur","Buz ısı aldığında erir."),
        qs("Mıknatıs hangi nesneyi çekebilir?","🧲","Demir ataç","Tahta blok","Plastik bardak","Mıknatıs demir gibi bazı metalleri çeker."),
        qs("Bir bitkinin yaprakları çoğunlukla hangi işi yapar?","🍃","Işıkla besin üretmeye yardım eder","Toprağı kazar","Suyu taş gibi dondurur","Yapraklar fotosentezde görev alır."),
        qs("Bir cismin suda yüzmesini etkileyen önemli özellik hangisidir?","⛵","Yoğunluğu","Rengi","Kokusu","Yüzme ve batma cismin yoğunluğu ve şekli gibi özelliklerle ilişkilidir.")
    ),
    "islamic_values" to listOf(
        qs("Bir iyilik yaptığında nasıl davranmak güzeldir?","🤲","Karşılık beklemeden yardım etmek","Övünmek için anlatmak","Başkalarını küçümsemek","İyilik ve samimiyet güzel davranışlardır."),
        qs("Yemekten önce ve sonra hangi alışkanlık önemlidir?","🧼","Ellerini temizlemek","Ellerini boyamak","Yiyecekleri yere atmak","Temizlik sağlığımızı korumaya yardımcı olur."),
        qs("Bir canlıya zarar vermeden davranmak hangi değeri gösterir?","🐦","Merhamet","Kibir","İsraf","Canlılara şefkatle yaklaşmak merhametli davranıştır."),
        qs("Bir hata yaptığında doğru davranış hangisidir?","💛","Hatasını kabul edip telafi etmek","Hatasını başkasına yüklemek","Gerçeği saklamak","Sorumluluk almak ve telafi etmek güveni güçlendirir.")
    ),
    "opposites" to listOf(
        qs("Islak kelimesinin zıttı hangisidir?","💧","Kuru","Nemli","Serin","Islak ve kuru zıt anlamlıdır."),
        qs("Erken kelimesinin zıttı nedir?","⏰","Geç","Önce","Çabuk","Erken ve geç zıt anlamlıdır."),
        qs("Ağır bir çantanın karşıtı nasıl bir çantadır?","🎒","Hafif","Büyük","Uzun","Ağır ve hafif zıt anlamlıdır."),
        qs("Cömert kelimesinin zıttı hangisidir?","🎁","Cimri","Yardımsever","Paylaşımcı","Cömert ve cimri zıt anlamlıdır.")
    ),
    "language_story" to listOf(
        qs("'Arı' kelimesi kaç hecedir?","🐝","2","1","3","A-rı iki hecedir."),
        qs("Bir sorunun sonuna hangi noktalama işareti konur?","❓","Soru işareti","Nokta","Virgül","Soru cümlelerinin sonuna soru işareti konur."),
        qs("'Kitaplık' kelimesi hangi sesle başlar?","📚","K sesiyle","M sesiyle","S sesiyle","Kitaplık kelimesinin ilk harfi K'dir."),
        qs("Bir hikâyede olayların geçtiği yere ne denir?","🏡","Mekân","Başlık","Nokta","Hikâyenin geçtiği yer mekândır.")
    ),
    "nature" to listOf(
        qs("Arılar birçok bitkinin çoğalmasına hangi yolla yardım eder?","🌼","Tozlaşma","Gölgeleme","Toprağı dondurma","Arılar çiçekler arasında polen taşıyarak tozlaşmaya yardım eder."),
        qs("Bir ağacın gövdesi neye yardım eder?","🌳","Dallarını ve yapraklarını taşımaya","Bulutları hareket ettirmeye","Denizi ısıtmaya","Gövde ağacın dallarını taşır ve destek sağlar."),
        qs("Geri dönüşüm için kâğıt nereye atılmalıdır?","♻️","Kâğıt geri dönüşüm kutusuna","Yere","Suya","Kâğıt uygun geri dönüşüm kutusunda toplanmalıdır."),
        qs("Bir yaşam alanındaki canlı ve cansız çevre birlikte neyi oluşturur?","🌿","Ekosistemi","Takvimi","Müzik notasını","Canlılar ve çevreleri birlikte ekosistemi oluşturur.")
    ),
    "emotions" to listOf(
        qs("Yeni bir şey denemeden önce heyecan hissetmek normal midir?","🌟","Evet, farklı duygular yaşayabiliriz","Hayır, hiç duygu olmamalı","Sadece kızmalıyız","Yeni durumlarda heyecan veya kaygı hissetmek doğaldır."),
        qs("Arkadaşın seninle oyuncağını paylaşmadığında ne yapabilirsin?","🗣️","Duygumu sakin sözlerle anlatabilirim","Oyuncağını zorla alırım","Ona bağırırım","Duyguları sakin biçimde ifade etmek iletişimi güçlendirir."),
        qs("Çok öfkelendiğinde güvenli bir sakinleşme yolu hangisidir?","🌬️","Biraz durup yavaş nefes almak","Eşya fırlatmak","Birini itmek","Durmak ve nefes almak sakinleşmeye yardım edebilir."),
        qs("Bir arkadaşının başarısını görünce ne hissedip ne yapabilirsin?","🎉","Sevinip onu tebrik edebilirim","Başarısını küçümserim","Oyunu bozarım","Başkalarının sevincini paylaşmak empatiyi destekler.")
    ),
    "self_care" to listOf(
        qs("Dişlerini fırçalarken hangi araç kullanılır?","🪥","Diş fırçası","Saç tarağı","Ayakkabı fırçası","Diş fırçası ağız bakımında kullanılır."),
        qs("Yabancı biri seni bir yere çağırırsa ne yapmalısın?","🛡️","Gitmeden önce güvendiğim yetişkine haber vermeliyim","Tek başıma gitmeliyim","Kimseye söylememeliyim","Çocuklar tanımadıkları kişilerle bir yere gitmemeli ve güvendikleri yetişkine haber vermelidir."),
        qs("Öksürürken ağzımızı nasıl kapatmalıyız?","🤧","Dirseğimizin iç kısmıyla","Elimizi başkasına uzatarak","Hiç kapatmadan","Dirseğin iç kısmı damlacıkların yayılmasını azaltmaya yardımcı olur."),
        qs("Yeterince uyumak hangi konuda yardımcı olur?","😴","Dinlenme ve öğrenmeye","Ayakkabı büyümesine","Havanın değişmesine","Uyku bedenin dinlenmesine ve öğrenmenin desteklenmesine yardım eder.")
    ),
    "values" to listOf(
        qs("Yaya ışığı kırmızıysa ne yapmalıyız?","🚦","Durup yeşil ışığı beklemeliyiz","Hemen koşmalıyız","Gözümüzü kapatmalıyız","Yaya ışığında kırmızı durmayı belirtir."),
        qs("Doğada gördüğümüz çöpleri ne yapmalıyız?","🌳","Uygun çöp kutusuna atmalıyız","Dere yatağına bırakmalıyız","Bitkilerin arasına saklamalıyız","Çevreyi temiz tutmak ortak sorumluluğumuzdur."),
        qs("Bir kitabı ödünç aldığında nasıl korursun?","📖","Temiz tutup zamanında geri veririm","Sayfalarını koparırım","Üzerine su dökerim","Ödünç eşyaları özenli kullanıp geri vermeliyiz."),
        qs("Elektrik kullanmadığımız odadan çıkarken ne yapabiliriz?","💡","Işığı kapatabiliriz","Bütün ışıkları açabiliriz","Pencereyi kapatmalıyız","Gereksiz ışıkları kapatmak enerji tasarrufu sağlar.")
    ),
    "art_craft" to listOf(
        qs("Bir resimde açık mavi elde etmek için hangi rengi beyazla karıştırabiliriz?","🎨","Mavi","Kırmızı","Siyah","Maviye beyaz eklemek daha açık bir mavi tonu oluşturur."),
        qs("Kilden küçük parçaları birleştirmek hangi hareketi çalıştırır?","👐","Parmaklarla şekillendirmeyi","Sadece koşmayı","Sadece dinlemeyi","Küçük parçaları birleştirmek el ve parmak kontrolünü çalıştırır."),
        qs("Bir ritimde sesler düzenli aralıklarla tekrarlanıyorsa buna ne denir?","🥁","Ritim","Gölge","Koku","Ritim seslerin düzenli tekrarına dayanır."),
        qs("Bir hikâyeyi beden hareketleriyle canlandırmak hangi etkinliktir?","🎭","Drama","Uyku","Ölçme","Drama bir olayı veya karakteri canlandırarak anlatmayı içerir.")
    ),
    "english" to listOf(
        qs("'One' sayısı Türkçede kaçtır?","1️⃣","Bir","İki","Üç","One, bir demektir."),
        qs("'Red' hangi renktir?","🔴","Kırmızı","Mavi","Yeşil","Red, kırmızı demektir."),
        qs("'Bird' kelimesi hangi hayvandır?","🐦","Kuş","Balık","Kedi","Bird, kuş demektir."),
        qs("'Please' kelimesi hangi nazik ifadeyi anlatır?","🙏","Lütfen","Hoşça kal","Günaydın","Please, lütfen demektir.")
    ),
    "shapes_3d" to listOf(
        qs("Dört eşit kenarı olan düz şekil hangisidir?","🟦","Kare","Üçgen","Daire","Karenin dört eşit kenarı vardır."),
        qs("Bir dikdörtgenin kaç köşesi vardır?","▭","4","3","5","Dikdörtgenin dört köşesi vardır."),
        qs("Bir küpün ayrıtları hangi şekildedir?","🎲","Doğru parçaları","Daireler","Eğri çizgiler","Küpün ayrıtları doğru parçalarıdır."),
        qs("Bir piramidin yüzleri hangi şekillerden oluşabilir?","🔺","Üçgen ve taban çokgeni","Sadece daire","Sadece küre","Piramidin üçgen yan yüzleri ve çokgen tabanı vardır.")
    ),
    "animals_feed" to listOf(
        qs("Kelebekler hangi canlı grubundadır?","🦋","Böcekler","Balıklar","Memeliler","Kelebekler böcekler grubundadır."),
        qs("Tavşanlar hangi besini sever?","🥕","Havuç ve çeşitli bitkiler","Taş","Plastik","Tavşanlar otçul beslenir; sebze ve ot yerler."),
        qs("Yarasalar hangi özelliğiyle bilinir?","🦇","Uçabilen memelilerdir","Balıktırlar","Bitkidirler","Yarasalar uçabilen memelilerdir."),
        qs("Bir hayvana yaklaşmadan önce ne yapmak güvenlidir?","🐾","Sahibinden izin alıp sakin yaklaşmak","Aniden bağırmak","Kuyruğunu çekmek","Hayvanlara sakin ve saygılı yaklaşmak güvenlidir.")
    ),
    "number_balloons" to listOf(
        qs("2 + 2 kaç eder?","🎈","4","3","5","İki ile ikinin toplamı dörttür."),
        qs("10 sayısından hemen önce hangi sayı gelir?","🔢","9","8","11","Ondan önce dokuz gelir."),
        qs("25 sayısında kaç onluk vardır?","🔟","2","5","25","Yirmi beş sayısında iki onluk ve beş birlik vardır."),
        qs("7 × 3 işlemi kaç eder?","✖️","21","18","24","Yedi kere üç yirmi bir eder.")
    ),
    "shadow_game" to listOf(
        qs("Gölgenin oluşması için hangileri gerekir?","🔦","Işık ve ışığı engelleyen cisim","Sadece ses","Sadece rüzgâr","Gölge ışık bir cisim tarafından engellendiğinde oluşur."),
        qs("Güneş gölgesi gün içinde neden yer değiştirir?","☀️","Dünya'nın dönmesi nedeniyle Güneş'in gökyüzündeki görünür konumu değişir","Ağaçların yürümesi nedeniyle","Bulutların rengi nedeniyle","Dünya'nın dönüşü Güneş'in görünür konumunu değiştirir."),
        qs("Saydam bir nesne ışığın çoğunu nasıl geçirir?","🪟","İçinden geçirir","Tamamen durdurur","Sese dönüştürür","Saydam nesneler ışığın çoğunu geçirir."),
        qs("Bir cismin gölgesi hangi durumda daha keskin olabilir?","🔦","Işık kaynağı küçük ve belirgin olduğunda","Ortam tamamen karanlıkken","Işık her yönden dağınık geldiğinde","Küçük ve belirgin ışık kaynakları daha keskin gölge oluşturabilir.")
    ),
    "odd_one" to listOf(
        qs("Kare, dikdörtgen, üçgen, elma: farklı olan hangisi?","🍎","Elma","Kare","Üçgen","Elma bir meyvedir; diğerleri geometrik şekildir."),
        qs("Mart, Nisan, Mayıs, cuma: farklı olan hangisi?","📅","Cuma","Mart","Mayıs","Cuma haftanın günüdür; diğerleri aylardır."),
        qs("Kaşık, tabak, bardak, bisiklet: farklı olan hangisi?","🚲","Bisiklet","Kaşık","Bardak","Bisiklet taşıttır; diğerleri sofra eşyasıdır."),
        qs("Balina, yunus, köpek, fok: farklı olan hangisi?","🐶","Köpek","Balina","Yunus","Köpek karada yaşayan bir memelidir; diğerleri suyla ilişkilidir.")
    ),
    "letters_abc" to listOf(
        qs("'Civciv' kelimesi hangi harfle başlar?","🐥","C","Ç","S","Civciv kelimesinin ilk harfi C'dir."),
        qs("'Üzüm' kelimesi hangi harfle başlar?","🍇","Ü","U","Ö","Üzüm kelimesinin ilk harfi Ü'dür."),
        qs("'Dağ' kelimesinin sonunda hangi harf vardır?","⛰️","Ğ","G","D","Dağ kelimesi ğ harfiyle biter."),
        qs("'Muz' kelimesi kaç hecedir?","🍌","1","2","3","Muz tek hecelidir.")
    ),
    "memory_cards" to listOf(
        qs("Bir resmi kısa süre gördükten sonra hatırlamaya ne denir?","🧠","Hafıza","Gölge","Ritim","Hafıza gördüklerimizi ve öğrendiklerimizi hatırlamamıza yardım eder."),
        qs("Bir dizide ilk ve son öğeyi hatırlamak hangi beceriyi çalıştırır?","🔢","Sıralı hatırlama","Boyama","Denge","Sıralı hatırlama bilgileri düzen içinde tutmayı gerektirir."),
        qs("Aynı iki resmi bulduğunda hangi işlem yapılır?","🃏","Eşleştirme","Çıkarma","Ölçme","Aynı resimleri bulmak eşleştirme becerisidir."),
        qs("Bir kartı çevirmeden önce nerede olduğunu aklında tutmak neye örnektir?","🧠","Görsel hafıza","Tat alma","Koku alma","Görsel hafıza gördüğümüz konumları hatırlamaya yardım eder.")
    ),
    "pattern_logic" to listOf(
        qs("2, 4, 6, 8, __ dizisinde sıradaki sayı nedir?","🔢","10","9","12","Sayılar ikişer artar."),
        qs("▲ ● ▲ ● __ örüntüsünde sırada ne gelir?","🔺","Üçgen","Daire","Kare","Üçgen ve daire sırayla tekrar eder."),
        qs("1, 2, 4, 7, __ dizisinde artışlar 1, 2, 3 şeklindedir. Sıradaki sayı nedir?","🧩","11","10","12","Sıradaki adımda dört eklenir ve on bir olur."),
        qs("3, 6, 12, 24, __ örüntüsünü tamamla.","🔢","48","36","30","Her sayı bir öncekinin iki katıdır.")
    ),
    "hero_wolf" to listOf(
        qs("Bir arkadaşın kaybolduğunu söylerse ne yapmalısın?","🧭","Güvenli bir yetişkinden yardım istemeliyim","Onu tek başına göndermeliyim","Saklanmalıyım","Kaybolma durumunda güvenilir yetişkinden yardım istemek önemlidir."),
        qs("Bir ekipte herkesin fikri neden dinlenmelidir?","👥","Daha iyi çözümler bulmak için","Kimse konuşmasın diye","Sadece yarışmak için","Farklı fikirler çözüm bulmaya yardımcı olabilir."),
        qs("Cesaret, tehlikeli bir şeyi denemek midir?","🛡️","Hayır, güvenli ve doğru olanı yapmaktır","Evet, her riski almak demektir","Kuralları unutmak demektir","Cesaret güvenli ve sorumlu davranmayı da içerir."),
        qs("Bir arkadaşın hata yaptığında kahramanca davranış hangisidir?","❤️","Onu incitmeden doğruyu bulmasına yardım etmek","Onunla alay etmek","Hatasını herkese duyurmak","Nazik destek arkadaşlığın parçasıdır.")
    )
)

internal fun adaptiveDifficultyLevels(ageLevel: AgeLevel, recommendedDifficulty: Int?): Set<Int> {
    val ageDifficulty = when (ageLevel) {
        AgeLevel.AGE_3_4 -> 1
        AgeLevel.AGE_5_6 -> 2
        AgeLevel.AGE_7_8 -> 3
        AgeLevel.AGE_9_10 -> 4
    }
    val targetDifficulty = (recommendedDifficulty ?: ageDifficulty).coerceIn(
        (ageDifficulty - 1).coerceAtLeast(1),
        (ageDifficulty + 1).coerceAtMost(4)
    )
    return setOf(ageDifficulty, targetDifficulty)
}

internal fun selectAdaptiveQuestions(
    topic: CurriculumTopic,
    ageLevel: AgeLevel,
    recommendedDifficulty: Int?
): List<TopicQuestion> {
    val allowedDifficulties = adaptiveDifficultyLevels(ageLevel, recommendedDifficulty)
    return topic.questions.filter { it.difficulty in allowedDifficulties }.ifEmpty { topic.questions }
}

private fun generateQuestionsForTopic(topicId:String):List<TopicQuestion> {
    val seeds=questionBank[topicId].orEmpty() + additionalQuestionBank[topicId].orEmpty() + extendedQuestionBank[topicId].orEmpty()
    return seeds.mapIndexed { index,item ->
        val options=(listOf(item.answer)+item.wrong).map { label -> (if(label==item.answer) "⭐" else "🔎") to label }
            .shuffled(Random(topicId.hashCode().toLong()+index))
        TopicQuestion(
            prompt=item.prompt,
            speechPrompt=item.prompt,
            visualEmoji=item.visual,
            options=options,
            correctIndex=options.indexOfFirst { it.second==item.answer },
            praiseSpeech="Aferin! " + item.explain,
            minAge = 3 + ((index % 4) * 2),
            maxAge = 4 + ((index % 4) * 2),
            difficulty = (index % 4) + 1
        )
    }
}

val CurriculumTopics = listOf(
    CurriculumTopic("kelile_dimme", "Kelile ve Dimme Hikayeleri", "Masal ve Etkinlikler", "Masallar ve Ahlak", "🦁", BerryPurple, generateQuestionsForTopic("kelile_dimme")),
    CurriculumTopic("time_country", "Zaman, Takvim & Ülkemiz", "Alıştırmalar ve Etkinlikler", "Hayat Bilgisi", "🇹🇷", CoralPrimary, generateQuestionsForTopic("time_country")),
    CurriculumTopic("values_education", "Değerler Eğitimi", "Alıştırmalar ve Etkinlikler", "Değerler ve Ahlak", "❤️", SunnyTertiary, generateQuestionsForTopic("values_education")),
    CurriculumTopic("math_plus", "Matematik & 1-20", "Çevrimdışı öğrenme etkinlikleri", "Matematik ve Sayılar", "➕", SkyBlue, generateQuestionsForTopic("math_plus")),
    CurriculumTopic("seasons_weather", "Mevsimler & Hava", "Çevrimdışı öğrenme etkinlikleri", "Doğa ve Mevsimler", "☀️", SunnyTertiary, generateQuestionsForTopic("seasons_weather")),
    CurriculumTopic("space_astronomy", "Uzay & Astronomi", "Çevrimdışı öğrenme etkinlikleri", "Uzay ve Keşif", "🚀", BerryPurple, generateQuestionsForTopic("space_astronomy")),
    CurriculumTopic("science_experiments", "Eğlenceli Deneyler", "Çevrimdışı öğrenme etkinlikleri", "Bilim ve Deney", "🧪", MeadowGreen, generateQuestionsForTopic("science_experiments")),
    CurriculumTopic("islamic_values", "İslami Bilgiler & Değerler", "Çevrimdışı öğrenme etkinlikleri", "Değerler Eğitimi", "🌙", TealSecondary, generateQuestionsForTopic("islamic_values")),
    CurriculumTopic("opposites", "Renkler & Zıtlar", "Çevrimdışı öğrenme etkinlikleri", "Renkler ve Zıt Kavramlar", "🌓", BerryPurple, generateQuestionsForTopic("opposites")),
    CurriculumTopic("language_story", "Dil & Hikaye", "Çevrimdışı öğrenme etkinlikleri", "Dil Gelişimi", "📖", TealSecondary, generateQuestionsForTopic("language_story")),
    CurriculumTopic("nature", "Doğa & Fen", "Çevrimdışı öğrenme etkinlikleri", "Doğa, Fen ve Canlılar", "🌱", MeadowGreen, generateQuestionsForTopic("nature")),
    CurriculumTopic("emotions", "Duygular & Empati", "Çevrimdışı öğrenme etkinlikleri", "Sosyal ve Duygusal Gelişim", "😊", SunnyTertiary, generateQuestionsForTopic("emotions")),
    CurriculumTopic("self_care", "Öz Bakım & Güvenlik", "Çevrimdışı öğrenme etkinlikleri", "Öz Bakım Becerileri", "🪥", TealSecondary, generateQuestionsForTopic("self_care")),
    CurriculumTopic("values", "Değerler & Trafik", "Çevrimdışı öğrenme etkinlikleri", "Değerler ve Toplumsal Yaşam", "🚦", CoralPrimary, generateQuestionsForTopic("values")),
    CurriculumTopic("art_craft", "Sanat, Motor & Drama", "Çevrimdışı öğrenme etkinlikleri", "Sanat, Motor ve Drama", "🎭", BubblePink, generateQuestionsForTopic("art_craft")),
    CurriculumTopic("english", "Temel İngilizce", "Çevrimdışı öğrenme etkinlikleri", "İngilizce / Yabancı Dil", "🇬🇧", ToyOrange, generateQuestionsForTopic("english")),
    CurriculumTopic("shapes_3d", "3D Şekil Avı", "Çevrimdışı öğrenme etkinlikleri", "Bilişsel Gelişim", "🟦", SkyBlue, generateQuestionsForTopic("shapes_3d")),
    CurriculumTopic("animals_feed", "Hayvanlar Alemi", "Çevrimdışı öğrenme etkinlikleri", "Doğa ve Canlılar", "🐾", MeadowGreen, generateQuestionsForTopic("animals_feed")),
    CurriculumTopic("number_balloons", "Sayı Balonları", "Çevrimdışı öğrenme etkinlikleri", "Matematik", "🎈", SkyBlue, generateQuestionsForTopic("number_balloons")),
    CurriculumTopic("shadow_game", "Gölge Eşleştirme", "Çevrimdışı öğrenme etkinlikleri", "Bilişsel Gelişim", "🌒", BerryPurple, generateQuestionsForTopic("shadow_game")),
    CurriculumTopic("odd_one", "Farklı Olanı Bul", "Çevrimdışı öğrenme etkinlikleri", "Dikkat Eğitimi", "🔍", ToyOrange, generateQuestionsForTopic("odd_one")),
    CurriculumTopic("letters_abc", "Harf Bilgisi", "Çevrimdışı öğrenme etkinlikleri", "Erken Okuryazarlık", "🔤", TealSecondary, generateQuestionsForTopic("letters_abc")),
    CurriculumTopic("memory_cards", "Hafıza Eğitimi", "Çevrimdışı öğrenme etkinlikleri", "Zeka Oyunları", "🧠", BerryPurple, generateQuestionsForTopic("memory_cards")),
    CurriculumTopic("pattern_logic", "Örüntü Kurma", "Çevrimdışı öğrenme etkinlikleri", "Mantık ve Sıralama", "🧩", CoralPrimary, generateQuestionsForTopic("pattern_logic")),
    CurriculumTopic("hero_wolf", "Yıldız Kahraman & Bilge Kurt", "Çevrimdışı öğrenme etkinlikleri", "Kahraman Macerası", "🦸‍♂️", SkyBlue, generateQuestionsForTopic("hero_wolf"))
)
