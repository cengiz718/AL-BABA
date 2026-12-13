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
    val praiseSpeech: String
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

val MebDevelopmentDomains = listOf(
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

private fun generate100QuestionsForTopic(topicId: String): List<TopicQuestion> {
    val list = mutableListOf<TopicQuestion>()
    val rng = Random(topicId.hashCode().toLong())

    for (i in 1..100) {
        val q = when (topicId) {
            "kelile_dimme" -> {
                TopicQuestion(
                    prompt = "Kelile ve Dimme Hikayesi #$i / 100",
                    speechPrompt = "Kelile ve Dimme masallarından güzel bir ahlak dersi ve hikaye sorusu.",
                    visualEmoji = "🦁🦊",
                    options = listOf("🌟" to "Doğru Ahlak & Dostluk", "🌀" to "Kötülük", "❓" to "Yanlış"),
                    correctIndex = 0,
                    praiseSpeech = "Harika! Kelile ve Dimme masallarını çok iyi öğrendin!"
                )
            }
            "time_country" -> {
                TopicQuestion(
                    prompt = "Zaman, Takvim ve Ülkemiz #$i / 100",
                    speechPrompt = "Takvim, günler, aylar ve başkentimiz Ankara hakkında bilgi sorusu.",
                    visualEmoji = "🇹🇷📅",
                    options = listOf("🌟" to "Doğru Bilgi", "🌀" to "Yanlış", "❓" to "Bilinmiyor"),
                    correctIndex = 0,
                    praiseSpeech = "Mükemmel! Vatanımızı ve takvimi çok iyi biliyorsun!"
                )
            }
            "values_education" -> {
                TopicQuestion(
                    prompt = "Değerler Eğitimi ve Ahlak #$i / 100",
                    speechPrompt = "Güzel ahlak, yardımlaşma ve dürüstlük üzerine bir değer sorusu.",
                    visualEmoji = "❤️🤝",
                    options = listOf("🌟" to "Sevgi & Saygı", "🌀" to "Kötü Davranış", "❓" to "Umursamamak"),
                    correctIndex = 0,
                    praiseSpeech = "Aferin! Değerlerimizi çok güzel benimsedin!"
                )
            }
            "math_plus" -> {
                val a = rng.nextInt(1, 12)
                val b = rng.nextInt(1, 10)
                val sum = a + b
                val wrong1 = (sum + 1).coerceIn(2, 25)
                val wrong2 = (sum - 1).coerceIn(1, 24)
                TopicQuestion(
                    prompt = "$a + $b kaç eder? (#$i/100)",
                    speechPrompt = "$a ile $b sayısını toplarsak kaç eder?",
                    visualEmoji = "➕",
                    options = listOf("🔢" to "$sum", "🔢" to "$wrong1", "🔢" to "$wrong2").shuffled(rng),
                    correctIndex = 0,
                    praiseSpeech = "Harika! Doğru sonuç $sum!"
                )
            }
            "seasons_weather" -> {
                TopicQuestion(
                    prompt = "Mevsimler ve Hava Olayları #$i / 100",
                    speechPrompt = "Mevsimler, hava durumu ve doğa olayları sorusu.",
                    visualEmoji = "☀️❄️",
                    options = listOf("🌟" to "Doğru Mevsim", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Harika! Mevsimleri çok iyi biliyorsun!"
                )
            }
            "space_astronomy" -> {
                TopicQuestion(
                    prompt = "Uzay ve Astronomi #$i / 100",
                    speechPrompt = "Gezegenler, yıldızlar, ay ve güneş hakkında uzay sorusu.",
                    visualEmoji = "🚀🌕",
                    options = listOf("🌟" to "Doğru Bilgi", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Müthiş astronot! Uzayı çok iyi keşfediyorsun!"
                )
            }
            "science_experiments" -> {
                TopicQuestion(
                    prompt = "Eğlenceli Fen Deneyleri #$i / 100",
                    speechPrompt = "Basit fizik ve fen deneyi sorusu.",
                    visualEmoji = "🧪🔬",
                    options = listOf("🌟" to "Doğru Sonuç", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Tebrikler küçük bilim insanı!"
                )
            }
            "islamic_values" -> {
                TopicQuestion(
                    prompt = "İslami Bilgiler ve Değerler #$i / 100",
                    speechPrompt = "Besmele, şükür ve dini bilgiler sorusu.",
                    visualEmoji = "🌙🤲",
                    options = listOf("🌟" to "Doğru Bilgi", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Maşallah! Güzel bilgileri çok güzel öğrendin!"
                )
            }
            "opposites" -> {
                TopicQuestion(
                    prompt = "Renkler ve Zıt Kavramlar #$i / 100",
                    speechPrompt = "Zıt anlamlı kavramlar ve renk karışımları sorusu.",
                    visualEmoji = "🌓",
                    options = listOf("🌟" to "Doğru Kavram", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Harika! Zıt kavramları çok iyi kavradın!"
                )
            }
            "language_story" -> {
                TopicQuestion(
                    prompt = "Dil Gelişimi ve Hikaye #$i / 100",
                    speechPrompt = "Kelime hazinesi ve hikaye tamamlama sorusu.",
                    visualEmoji = "📖",
                    options = listOf("🌟" to "Doğru Kelime", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Harika kelime dağarcığı!"
                )
            }
            "nature" -> {
                TopicQuestion(
                    prompt = "Doğa, Fen ve Canlılar #$i / 100",
                    speechPrompt = "Canlılar, bitkiler ve çevre koruma sorusu.",
                    visualEmoji = "🌱",
                    options = listOf("🌟" to "Doğru Bilgi", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Doğru! Doğa dostu kâşif!"
                )
            }
            "emotions" -> {
                TopicQuestion(
                    prompt = "Sosyal ve Duygusal Gelişim #$i / 100",
                    speechPrompt = "Duygular, empati ve paylaşma sorusu.",
                    visualEmoji = "😊",
                    options = listOf("🌟" to "Doğru Duygu", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Aferin! Paylaşmak çok güzeldir!"
                )
            }
            "self_care" -> {
                TopicQuestion(
                    prompt = "Öz Bakım Becerileri #$i / 100",
                    speechPrompt = "Temizlik, hijyen ve kişisel güvenlik sorusu.",
                    visualEmoji = "🪥",
                    options = listOf("🌟" to "Doğru Alışkanlık", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Harika! Temizlik sağlık demektir!"
                )
            }
            "values" -> {
                TopicQuestion(
                    prompt = "Değerler ve Trafik Kuralları #$i / 100",
                    speechPrompt = "Trafik kuralları ve toplumsal yaşam sorusu.",
                    visualEmoji = "🚦",
                    options = listOf("🌟" to "Doğru Kural", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Doğru! Kurallara uymak çok önemlidir!"
                )
            }
            "art_craft" -> {
                TopicQuestion(
                    prompt = "Sanat, Motor ve Drama #$i / 100",
                    speechPrompt = "Sanat, el becerisi ve drama sorusu.",
                    visualEmoji = "🎭",
                    options = listOf("🌟" to "Doğru Sanat", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Harika el becerisi ve sanat!"
                )
            }
            "english" -> {
                TopicQuestion(
                    prompt = "English Vocabulary #$i / 100",
                    speechPrompt = "English word and greeting practice.",
                    visualEmoji = "🇬🇧",
                    options = listOf("🌟" to "Correct English", "🌀" to "Wrong", "❓" to "Unknown"),
                    correctIndex = 0,
                    praiseSpeech = "Great job! English master!"
                )
            }
            "shapes_3d" -> {
                TopicQuestion(
                    prompt = "3D Şekil ve Renk Eşleştirme #$i / 100",
                    speechPrompt = "Geometrik şekiller ve 3D bloklar sorusu.",
                    visualEmoji = "🟦",
                    options = listOf("🌟" to "Doğru Şekil", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Mükemmel eşleştirme!"
                )
            }
            "animals_feed" -> {
                TopicQuestion(
                    prompt = "Hayvanlar Alemi ve Besleme #$i / 100",
                    speechPrompt = "Sevimli hayvanları tanıma ve besleme sorusu.",
                    visualEmoji = "🐾",
                    options = listOf("🌟" to "Doğru Eşleşme", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Harika hayvan dostu!"
                )
            }
            "number_balloons" -> {
                TopicQuestion(
                    prompt = "Sayı Balonları ve Sayma #$i / 100",
                    speechPrompt = "Balon patlatma ve miktar eşleştirme sorusu.",
                    visualEmoji = "🎈",
                    options = listOf("🌟" to "Doğru Sayı", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Süper sayma becerisi!"
                )
            }
            "shadow_game" -> {
                TopicQuestion(
                    prompt = "Gölge Eşleştirme ve Dikkat #$i / 100",
                    speechPrompt = "Gölgeyi nesneyle eşleştirme ve dikkat sorusu.",
                    visualEmoji = "🌒",
                    options = listOf("🌟" to "Doğru Gölge", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Harika dikkat!"
                )
            }
            "odd_one" -> {
                TopicQuestion(
                    prompt = "Farklı Olanı Bul ve Dikkat #$i / 100",
                    speechPrompt = "Görsel zekâ ve farklı olanı bulma sorusu.",
                    visualEmoji = "🔍",
                    options = listOf("🌟" to "Farklı Nesne", "🌀" to "Aynı", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Keskin gözlü kâşif!"
                )
            }
            "letters_abc" -> {
                TopicQuestion(
                    prompt = "Harf Bilgisi ve Sesler #$i / 100",
                    speechPrompt = "Harfler, ses farkındalığı ve okuryazarlık sorusu.",
                    visualEmoji = "🔤",
                    options = listOf("🌟" to "Doğru Harf", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Tebrikler, harika okuma temeli!"
                )
            }
            "memory_cards" -> {
                TopicQuestion(
                    prompt = "Hafıza ve Zeka Oyunları #$i / 100",
                    speechPrompt = "Hafıza kartı eşleştirme ve akıl yürütme sorusu.",
                    visualEmoji = "🧠",
                    options = listOf("🌟" to "Doğru Eşleşme", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Süper hafıza!"
                )
            }
            "pattern_logic" -> {
                TopicQuestion(
                    prompt = "Örüntü Kurma ve Mantık #$i / 100",
                    speechPrompt = "Sıralı örüntü ve mantık tamamlama sorusu.",
                    visualEmoji = "🧩",
                    options = listOf("🌟" to "Doğru Öğe", "🌀" to "Yanlış", "❓" to "Bilmiyorum"),
                    correctIndex = 0,
                    praiseSpeech = "Mantık kahramanı!"
                )
            }
            "superman_wolf" -> {
                TopicQuestion(
                    prompt = "Süpermen & Kurt Macerası #$i / 100",
                    speechPrompt = "Süpermen ve Bilge Kurt ile cesaret ve dostluk sorusu.",
                    visualEmoji = "🦸‍♂️🐺",
                    options = listOf("🌟" to "Cesaret ve İyilik", "🌀" to "Kötülük", "❓" to "Kaçış"),
                    correctIndex = 0,
                    praiseSpeech = "Yaşasın! Süper kahraman ve kurt dostumuzla başardın!"
                )
            }
            else -> {
                TopicQuestion(
                    prompt = "Eğitici Soru $i / 100",
                    speechPrompt = "Doğru seçeneğe dokun ve yıldız kazan!",
                    visualEmoji = "⭐",
                    options = listOf("🌟" to "Doğru", "❌" to "Yanlış"),
                    correctIndex = 0,
                    praiseSpeech = "Harika bildin!"
                )
            }
        }

        val correctedOptions = q.options.toMutableList()
        val correctOpt = correctedOptions[0]
        correctedOptions.shuffle(Random(topicId.hashCode() + i))
        val newCorrectIdx = correctedOptions.indexOf(correctOpt)

        list.add(
            q.copy(
                options = correctedOptions,
                correctIndex = newCorrectIdx
            )
        )
    }
    return list
}

val CurriculumTopics = listOf(
    CurriculumTopic("kelile_dimme", "Kelile ve Dimme Hikayeleri", "100 Çevrimdışı Masal", "Masallar ve Ahlak", "🦁", BerryPurple, generate100QuestionsForTopic("kelile_dimme")),
    CurriculumTopic("time_country", "Zaman, Takvim & Ülkemiz", "100 Çevrimdışı Soru", "Hayat Bilgisi", "🇹🇷", CoralPrimary, generate100QuestionsForTopic("time_country")),
    CurriculumTopic("values_education", "Değerler Eğitimi", "100 Çevrimdışı Soru", "Değerler ve Ahlak", "❤️", SunnyTertiary, generate100QuestionsForTopic("values_education")),
    CurriculumTopic("math_plus", "Matematik & 1-20", "100 Çevrimdışı Soru", "Matematik ve Sayılar", "➕", SkyBlue, generate100QuestionsForTopic("math_plus")),
    CurriculumTopic("seasons_weather", "Mevsimler & Hava", "100 Çevrimdışı Soru", "Doğa ve Mevsimler", "☀️", SunnyTertiary, generate100QuestionsForTopic("seasons_weather")),
    CurriculumTopic("space_astronomy", "Uzay & Astronomi", "100 Çevrimdışı Soru", "Uzay ve Keşif", "🚀", BerryPurple, generate100QuestionsForTopic("space_astronomy")),
    CurriculumTopic("science_experiments", "Eğlenceli Deneyler", "100 Çevrimdışı Soru", "Bilim ve Deney", "🧪", MeadowGreen, generate100QuestionsForTopic("science_experiments")),
    CurriculumTopic("islamic_values", "İslami Bilgiler & Değerler", "100 Çevrimdışı Soru", "Değerler Eğitimi", "🌙", TealSecondary, generate100QuestionsForTopic("islamic_values")),
    CurriculumTopic("opposites", "Renkler & Zıtlar", "100 Çevrimdışı Soru", "Renkler ve Zıt Kavramlar", "🌓", BerryPurple, generate100QuestionsForTopic("opposites")),
    CurriculumTopic("language_story", "Dil & Hikaye", "100 Çevrimdışı Soru", "Dil Gelişimi", "📖", TealSecondary, generate100QuestionsForTopic("language_story")),
    CurriculumTopic("nature", "Doğa & Fen", "100 Çevrimdışı Soru", "Doğa, Fen ve Canlılar", "🌱", MeadowGreen, generate100QuestionsForTopic("nature")),
    CurriculumTopic("emotions", "Duygular & Empati", "100 Çevrimdışı Soru", "Sosyal ve Duygusal Gelişim", "😊", SunnyTertiary, generate100QuestionsForTopic("emotions")),
    CurriculumTopic("self_care", "Öz Bakım & Güvenlik", "100 Çevrimdışı Soru", "Öz Bakım Becerileri", "🪥", TealSecondary, generate100QuestionsForTopic("self_care")),
    CurriculumTopic("values", "Değerler & Trafik", "100 Çevrimdışı Soru", "Değerler ve Toplumsal Yaşam", "🚦", CoralPrimary, generate100QuestionsForTopic("values")),
    CurriculumTopic("art_craft", "Sanat, Motor & Drama", "100 Çevrimdışı Soru", "Sanat, Motor ve Drama", "🎭", BubblePink, generate100QuestionsForTopic("art_craft")),
    CurriculumTopic("english", "Temel İngilizce", "100 Çevrimdışı Soru", "İngilizce / Yabancı Dil", "🇬🇧", ToyOrange, generate100QuestionsForTopic("english")),
    CurriculumTopic("shapes_3d", "3D Şekil Avı", "100 Çevrimdışı Soru", "Bilişsel Gelişim", "🟦", SkyBlue, generate100QuestionsForTopic("shapes_3d")),
    CurriculumTopic("animals_feed", "Hayvanlar Alemi", "100 Çevrimdışı Soru", "Doğa ve Canlılar", "🐾", MeadowGreen, generate100QuestionsForTopic("animals_feed")),
    CurriculumTopic("number_balloons", "Sayı Balonları", "100 Çevrimdışı Soru", "Matematik", "🎈", SkyBlue, generate100QuestionsForTopic("number_balloons")),
    CurriculumTopic("shadow_game", "Gölge Eşleştirme", "100 Çevrimdışı Soru", "Bilişsel Gelişim", "🌒", BerryPurple, generate100QuestionsForTopic("shadow_game")),
    CurriculumTopic("odd_one", "Farklı Olanı Bul", "100 Çevrimdışı Soru", "Dikkat Eğitimi", "🔍", ToyOrange, generate100QuestionsForTopic("odd_one")),
    CurriculumTopic("letters_abc", "Harf Bilgisi", "100 Çevrimdışı Soru", "Erken Okuryazarlık", "🔤", TealSecondary, generate100QuestionsForTopic("letters_abc")),
    CurriculumTopic("memory_cards", "Hafıza Eğitimi", "100 Çevrimdışı Soru", "Zeka Oyunları", "🧠", BerryPurple, generate100QuestionsForTopic("memory_cards")),
    CurriculumTopic("pattern_logic", "Örüntü Kurma", "100 Çevrimdışı Soru", "Mantık ve Sıralama", "🧩", CoralPrimary, generate100QuestionsForTopic("pattern_logic")),
    CurriculumTopic("superman_wolf", "Süpermen & Kurt", "100 Çevrimdışı Soru", "Kahraman Macerası", "🦸‍♂️", SkyBlue, generate100QuestionsForTopic("superman_wolf"))
)
