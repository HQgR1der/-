package com.example.data.repository

import com.example.data.source.BuddhismCatalogDataSource
import com.example.data.source.YogaCatalogDataSource
import com.example.domain.model.ChakraInfo
import com.example.domain.model.DailyQuote
import com.example.domain.model.EducationalArticle
import com.example.domain.model.MantraInfo
import com.example.domain.model.MeditationPractice
import com.example.domain.model.Tradition

interface SanctuaryRepository {
    fun getDailyQuotes(): List<DailyQuote>
    fun getBuddhismArticles(): List<EducationalArticle>
    fun getYogaArticles(): List<EducationalArticle>
    fun getAllEducationalArticles(): List<EducationalArticle>
    fun getArticleById(id: String): EducationalArticle?
    fun getRecommendedArticles(): List<EducationalArticle>
    fun getMeditationPractices(): List<MeditationPractice>
    fun getChakras(): List<ChakraInfo>
    fun getMantras(): List<MantraInfo>
}

class CuratedSanctuaryRepository : SanctuaryRepository {

    override fun getDailyQuotes(): List<DailyQuote> = listOf(
        DailyQuote(
            id = "dhammapada_183",
            text = "Не совершать никакого зла, приумножать добро, очищать свой ум — таково учение Будд.",
            sourceTitle = "Дхаммапада",
            citation = "Глава XIV, стих 183 (Палийский канон)",
            tradition = Tradition.BUDDHISM,
        ),
        DailyQuote(
            id = "gita_2_48",
            text = "Пребывая в равновесии, совершай дела, оставив привязанность, одинаковый к успеху и неудаче; равновесие ума именуется йогой.",
            sourceTitle = "Бхагавад-гита",
            citation = "Глава II, стих 48",
            tradition = Tradition.YOGA,
        ),
        DailyQuote(
            id = "yoga_sutras_1_2",
            text = "Йога есть прекращение колебаний ума.",
            sourceTitle = "Йога-сутры Патанджали",
            citation = "Самадхи-пада, сутра I.2",
            tradition = Tradition.YOGA,
        ),
        DailyQuote(
            id = "dhammapada_5",
            text = "Ибо никогда в этом мире ненависть не прекращается ненавистью, но отсутствием ненависти прекращается она. Вот извечная Дхамма.",
            sourceTitle = "Дхаммапада",
            citation = "Глава I, стих 5",
            tradition = Tradition.BUDDHISM,
        ),
        DailyQuote(
            id = "gita_2_50",
            text = "Тот, чей разум уравновешен, освобождается и от добрых, и от злых деяний уже в этой жизни. Поэтому предайся йоге; йога — это искусность в действии.",
            sourceTitle = "Бхагавад-гита",
            citation = "Глава II, стих 50",
            tradition = Tradition.YOGA,
        ),
    )

    override fun getBuddhismArticles(): List<EducationalArticle> =
        BuddhismCatalogDataSource.articles

    override fun getYogaArticles(): List<EducationalArticle> =
        YogaCatalogDataSource.articles

    override fun getAllEducationalArticles(): List<EducationalArticle> =
        BuddhismCatalogDataSource.articles + YogaCatalogDataSource.articles

    override fun getArticleById(id: String): EducationalArticle? =
        BuddhismCatalogDataSource.findById(id) ?: YogaCatalogDataSource.findById(id)

    override fun getRecommendedArticles(): List<EducationalArticle> = listOf(
        BuddhismCatalogDataSource.findById("four_noble_truths")!!,
        YogaCatalogDataSource.findById("yoga_definition")!!,
        BuddhismCatalogDataSource.findById("mindfulness_sati")!!,
        YogaCatalogDataSource.findById("ashtanga_yoga")!!,
        YogaCatalogDataSource.findById("chakras_energy")!!,
        BuddhismCatalogDataSource.findById("noble_eightfold_path")!!,
    )

    override fun getMeditationPractices(): List<MeditationPractice> = listOf(
        MeditationPractice(
            id = "anapanasati",
            title = "Анапанасати",
            sanskritOrPaliName = "Ānāpānasati · пали",
            tradition = Tradition.BUDDHISM,
            description = "Мягкое наблюдение за естественным вдохом и выдохом без стремления управлять дыханием. Основа спокойствия (шаматхи) и прозрения (випассаны).",
            recommendedMinutes = 10,
            inhaleSeconds = 4,
            exhaleSeconds = 5,
        ),
        MeditationPractice(
            id = "metta",
            title = "Метта-бхавана",
            sanskritOrPaliName = "Mettā-bhāvanā · пали",
            tradition = Tradition.BUDDHISM,
            description = "Культивирование тихой доброжелательности и сострадания: от пожелания мира себе к пожеланию покоя всем живым существам.",
            recommendedMinutes = 10,
            inhaleSeconds = 4,
            exhaleSeconds = 4,
        ),
        MeditationPractice(
            id = "nadi_shodhana",
            title = "Нади Шодхана",
            sanskritOrPaliName = "नाडी शोधन · санскрит",
            tradition = Tradition.YOGA,
            description = "Уравновешивающая пранаяма хатха-йоги с мягким ритмичным дыханием для успокоения нервной системы перед дхьяной.",
            recommendedMinutes = 5,
            inhaleSeconds = 4,
            exhaleSeconds = 6,
        ),
        MeditationPractice(
            id = "dhyana",
            title = "Дхьяна в тишине",
            sanskritOrPaliName = "ध्यान · санскрит",
            tradition = Tradition.YOGA,
            description = "Устойчивое безоценочное сосредоточение и тихое пребывание в присутствии согласно традиции классической йоги Патанджали.",
            recommendedMinutes = 15,
            inhaleSeconds = 5,
            exhaleSeconds = 5,
        ),
    )

    override fun getChakras(): List<ChakraInfo> = listOf(
        ChakraInfo(
            id = "muladhara",
            order = 1,
            nameRu = "Муладхара",
            sanskritName = "मूलाधार · Mūlādhāra",
            bijaMantra = "ЛАМ (लं)",
            sanskritGlyph = "लं",
            element = "Притхиви (Земля)",
            location = "Основание позвоночника",
            contemplativeFocus = "Устойчивость, опора, телесное присутствие и внутренний покой.",
            colorHex = 0xFF7A4B3AL,
        ),
        ChakraInfo(
            id = "svadhishthana",
            order = 2,
            nameRu = "Свадхистхана",
            sanskritName = "स्वाधिष्ठान · Svādhiṣṭhāna",
            bijaMantra = "ВАМ (वं)",
            sanskritGlyph = "वं",
            element = "Апас (Вода)",
            location = "Область таза",
            contemplativeFocus = "Текучесть, принятие перемен и мягкость эмоционального отклика.",
            colorHex = 0xFF8B6A42L,
        ),
        ChakraInfo(
            id = "manipura",
            order = 3,
            nameRu = "Манипура",
            sanskritName = "मणिपूर · Maṇipūra",
            bijaMantra = "РАМ (रं)",
            sanskritGlyph = "रं",
            element = "Теджас (Огонь)",
            location = "Область солнечного сплетения",
            contemplativeFocus = "Ясное намерение, внутренняя собранность и самодисциплина (тапас).",
            colorHex = 0xFFB38B45L,
        ),
        ChakraInfo(
            id = "anahata",
            order = 4,
            nameRu = "Анахата",
            sanskritName = "अनाहत · Anāhata",
            bijaMantra = "ЯМ (यं)",
            sanskritGlyph = "यं",
            element = "Ваю (Воздух)",
            location = "Сердечный центр",
            contemplativeFocus = "Неслышимый внутренний звук, открытость, сострадание и равновесие.",
            colorHex = 0xFF3A6A56L,
        ),
        ChakraInfo(
            id = "vishuddha",
            order = 5,
            nameRu = "Вишуддха",
            sanskritName = "विशुद्ध · Viśuddha",
            bijaMantra = "ХАМ (हं)",
            sanskritGlyph = "हं",
            element = "Акаша (Эфир / Пространство)",
            location = "Область горла",
            contemplativeFocus = "Чистота речи, слушание тишины и ясность выражения истины.",
            colorHex = 0xFF3B5F6BL,
        ),
        ChakraInfo(
            id = "ajna",
            order = 6,
            nameRu = "Аджна",
            sanskritName = "आज्ञा · Ājñā",
            bijaMantra = "ОМ (ॐ)",
            sanskritGlyph = "ॐ",
            element = "Манас (Тонкий ум)",
            location = "Межбровье",
            contemplativeFocus = "Различающая мудрость (вивека), созерцательная ясность и целостность.",
            colorHex = 0xFF4A4E73L,
        ),
        ChakraInfo(
            id = "sahasrara",
            order = 7,
            nameRu = "Сахасрара",
            sanskritName = "सहस्रार · Sahasrāra",
            bijaMantra = "Тишина · Висарга",
            sanskritGlyph = "ॐ",
            element = "За пределами стихий",
            location = "Область макушки",
            contemplativeFocus = "Тысячелепестковый лотос чистого сознания, растворение двойственности и безмолвие.",
            colorHex = 0xFF7D6E83L,
        ),
    )

    override fun getMantras(): List<MantraInfo> = listOf(
        MantraInfo(
            id = "om_pranava",
            title = "Ом (Пранава)",
            originalScript = "ॐ",
            transliteration = "Oṃ",
            tradition = Tradition.YOGA,
            lineageNote = "Веды и Упанишады (Мандукья-упанишада)",
            meaning = "Первородный священный слог традиции йоги, символизирующий целостность проявленного мира и чистое сознание (Ишвару).",
        ),
        MantraInfo(
            id = "om_mani_padme_hum",
            title = "Ом Мани Падме Хум",
            originalScript = "ॐ मणि पद्मे हूँ",
            transliteration = "Oṃ Maṇi Padme Hūṃ",
            tradition = Tradition.BUDDHISM,
            lineageNote = "Махаяна и Ваджраяна · Мантра Авалокитешвары",
            meaning = "Шестислоговая мантра сострадания. Традиционно толкуется как союз метода и мудрости — «драгоценность в цветке лотоса».",
        ),
        MantraInfo(
            id = "gayatri",
            title = "Гаятри-мантра",
            originalScript = "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यं...",
            transliteration = "Oṃ Bhūr Bhuvaḥ Svaḥ · Tat Savitur Vareṇyaṃ...",
            tradition = Tradition.YOGA,
            lineageNote = "Ригведа III.62.10 · Ведическая традиция йоги",
            meaning = "Обращение к свету духовного прозрения (Савитар) с молитвой об озарении разума (дхи) и ясности понимания.",
        ),
        MantraInfo(
            id = "ti_sarana",
            title = "Прибежище (Тисарана)",
            originalScript = "Buddhaṃ saraṇaṃ gacchāmi",
            transliteration = "Буддхам саранам гаччхами · Дхаммам саранам гаччхами · Сангхам саранам гаччхами",
            tradition = Tradition.BUDDHISM,
            lineageNote = "Палийский канон · Три Драгоценности",
            meaning = "Древнее палийское обращение к Трём Драгоценностям: Пробуждению (Будда), Учению (Дхамма) и Общине практикующих (Сангха).",
        ),
    )
}
