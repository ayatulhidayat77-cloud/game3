package com.example.domain

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.VioletPurple

enum class IslamicTopic(
    val key: String,
    val title: String,
    val shortTitle: String,
    val emoji: String,
    val subtitle: String,
    val accentColor: Color
) {
    NABI_25(
        key = "nabi_25",
        title = "Nama-nama 25 Nabi & Rasul",
        shortTitle = "25 Nabi",
        emoji = "🌙",
        subtitle = "Hafalkan urutan 25 Nabi utusan Allah SWT beserta kisah singkatnya",
        accentColor = EmeraldGreen
    ),
    RUKUN_ISLAM(
        key = "rukun_islam",
        title = "5 Rukun Islam",
        shortTitle = "Rukun Islam",
        emoji = "🕌",
        subtitle = "Lima tiang utama ibadah seorang Muslim",
        accentColor = SkyBlue
    ),
    RUKUN_IMAN(
        key = "rukun_iman",
        title = "6 Rukun Iman",
        shortTitle = "Rukun Iman",
        emoji = "✨",
        subtitle = "Enam keyakinan pokok di dalam hati seorang Mukmin",
        accentColor = VioletPurple
    )
}

data class MemorizationEntry(
    val id: String,
    val orderNumber: Int,
    val title: String,
    val subtitle: String,
    val detail: String,
    val speakText: String,
    val badgeEmoji: String
)

data class IslamicQuizItem(
    val question: String,
    val clue: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val speakText: String
)

object IslamicContentBank {

    val nabi25List: List<MemorizationEntry> = listOf(
        MemorizationEntry(
            id = "nabi_1",
            orderNumber = 1,
            title = "Nabi Adam AS",
            subtitle = "Manusia & Nabi Pertama",
            detail = "Manusia pertama yang diciptakan Allah SWT dan diajarkan nama-nama benda.",
            speakText = "Nomor 1, Nabi Adam Alaihissalam. Manusia dan nabi pertama yang diciptakan Allah.",
            badgeEmoji = "🌿"
        ),
        MemorizationEntry(
            id = "nabi_2",
            orderNumber = 2,
            title = "Nabi Idris AS",
            subtitle = "Cerdas, Rajin Membaca & Menjahit",
            detail = "Nabi yang sangat pandai menulis, membaca, dan ahli menjahit pakaian.",
            speakText = "Nomor 2, Nabi Idris Alaihissalam. Nabi yang pandai menulis, membaca, dan menjahit.",
            badgeEmoji = "📜"
        ),
        MemorizationEntry(
            id = "nabi_3",
            orderNumber = 3,
            title = "Nabi Nuh AS",
            subtitle = "Pembuat Bahtera Besar (Ulul Azmi)",
            detail = "Berdakwah penuh kesabaran dan membuat kapal besar saat banjir bandang.",
            speakText = "Nomor 3, Nabi Nuh Alaihissalam. Nabi yang membuat bahtera besar saat banjir bandang.",
            badgeEmoji = "⛵"
        ),
        MemorizationEntry(
            id = "nabi_4",
            orderNumber = 4,
            title = "Nabi Hud AS",
            subtitle = "Utusan bagi Kaum 'Ad",
            detail = "Mengajak kaum 'Ad agar selalu bersyukur dan hanya menyembah Allah SWT.",
            speakText = "Nomor 4, Nabi Hud Alaihissalam. Utusan Allah kepada kaum Ad.",
            badgeEmoji = "🌬️"
        ),
        MemorizationEntry(
            id = "nabi_5",
            orderNumber = 5,
            title = "Nabi Saleh AS",
            subtitle = "Mukjizat Unta Betina dari Batu",
            detail = "Diutus kepada kaum Tsamud dengan mukjizat unta betina yang keluar dari batu.",
            speakText = "Nomor 5, Nabi Saleh Alaihissalam. Nabi dengan mukjizat unta betina yang keluar dari batu.",
            badgeEmoji = "🐪"
        ),
        MemorizationEntry(
            id = "nabi_6",
            orderNumber = 6,
            title = "Nabi Ibrahim AS",
            subtitle = "Khalilullah & Membangun Ka'bah (Ulul Azmi)",
            detail = "Selamat dari api yang dingin atas izin Allah dan membangun Ka'bah bersama Nabi Ismail.",
            speakText = "Nomor 6, Nabi Ibrahim Alaihissalam. Membangun Ka'bah dan selamat dari api atas izin Allah.",
            badgeEmoji = "🕋"
        ),
        MemorizationEntry(
            id = "nabi_7",
            orderNumber = 7,
            title = "Nabi Luth AS",
            subtitle = "Penegak Kebaikan di Negeri Sodom",
            detail = "Keponakan Nabi Ibrahim AS yang gigih menyerukan akhlak mulia.",
            speakText = "Nomor 7, Nabi Luth Alaihissalam. Keponakan Nabi Ibrahim yang menyerukan kebaikan.",
            badgeEmoji = "🌟"
        ),
        MemorizationEntry(
            id = "nabi_8",
            orderNumber = 8,
            title = "Nabi Ismail AS",
            subtitle = "Anak Saleh & Sumber Air Zamzam",
            detail = "Putra Nabi Ibrahim AS yang sangat taat kepada Allah dan berbakti kepada orang tua.",
            speakText = "Nomor 8, Nabi Ismail Alaihissalam. Putra Nabi Ibrahim yang sangat sabar dan saleh.",
            badgeEmoji = "💧"
        ),
        MemorizationEntry(
            id = "nabi_9",
            orderNumber = 9,
            title = "Nabi Ishaq AS",
            subtitle = "Putra Nabi Ibrahim & Siti Sarah",
            detail = "Nabi yang lemah lembut dan meneruskan dakwah tauhid di negeri Syam.",
            speakText = "Nomor 9, Nabi Ishaq Alaihissalam. Putra Nabi Ibrahim yang lemah lembut.",
            badgeEmoji = "🕊️"
        ),
        MemorizationEntry(
            id = "nabi_10",
            orderNumber = 10,
            title = "Nabi Ya'qub AS",
            subtitle = "Ayah Nabi Yusuf AS yang Penyayang",
            detail = "Sangat sabar dalam berdoa dan selalu menasihati anak-anaknya untuk bertakwa.",
            speakText = "Nomor 10, Nabi Ya'qub Alaihissalam. Ayah Nabi Yusuf yang sangat penyayang dan sabar.",
            badgeEmoji = "🤲"
        ),
        MemorizationEntry(
            id = "nabi_11",
            orderNumber = 11,
            title = "Nabi Yusuf AS",
            subtitle = "Pemaaf & Ahli Menafsirkan Mimpi",
            detail = "Diberi ketampanan, kecerdasan menafsirkan mimpi, dan hati yang sangat pemaaf.",
            speakText = "Nomor 11, Nabi Yusuf Alaihissalam. Nabi yang pandai menafsirkan mimpi dan sangat pemaaf.",
            badgeEmoji = "🌾"
        ),
        MemorizationEntry(
            id = "nabi_12",
            orderNumber = 12,
            title = "Nabi Ayyub AS",
            subtitle = "Teladan Kesabaran Luar Biasa",
            detail = "Tetap bersyukur dan berzikir kepada Allah SWT meski diuji sakit bertahun-tahun.",
            speakText = "Nomor 12, Nabi Ayyub Alaihissalam. Teladan kesabaran yang luar biasa.",
            badgeEmoji = "💚"
        ),
        MemorizationEntry(
            id = "nabi_13",
            orderNumber = 13,
            title = "Nabi Syu'aib AS",
            subtitle = "Menyerukan Kejujuran Timbangan",
            detail = "Mengajak kaum Madyan agar jujur dalam berdagang dan tidak mengurangi timbangan.",
            speakText = "Nomor 13, Nabi Syu'aib Alaihissalam. Mengajak kejujuran dalam berdagang.",
            badgeEmoji = "⚖️"
        ),
        MemorizationEntry(
            id = "nabi_14",
            orderNumber = 14,
            title = "Nabi Musa AS",
            subtitle = "Penerima Kitab Taurat (Ulul Azmi)",
            detail = "Diberi mukjizat tongkat yang dapat membelah Laut Merah atas izin Allah SWT.",
            speakText = "Nomor 14, Nabi Musa Alaihissalam. Penerima kitab Taurat dengan mukjizat membelah Laut Merah.",
            badgeEmoji = "🌊"
        ),
        MemorizationEntry(
            id = "nabi_15",
            orderNumber = 15,
            title = "Nabi Harun AS",
            subtitle = "Kakak Nabi Musa yang Fasih Bicara",
            detail = "Mendampingi Nabi Musa AS berdakwah dengan tutur kata yang lembut dan jelas.",
            speakText = "Nomor 15, Nabi Harun Alaihissalam. Kakak Nabi Musa yang fasih berbicara.",
            badgeEmoji = "🗣️"
        ),
        MemorizationEntry(
            id = "nabi_16",
            orderNumber = 16,
            title = "Nabi Zulkifli AS",
            subtitle = "Pemimpin Adil & Menepati Janji",
            detail = "Pemimpin bijaksana yang sabar, rajin berpuasa di siang hari, dan tidak mudah marah.",
            speakText = "Nomor 16, Nabi Zulkifli Alaihissalam. Pemimpin adil yang selalu menepati janji.",
            badgeEmoji = "👑"
        ),
        MemorizationEntry(
            id = "nabi_17",
            orderNumber = 17,
            title = "Nabi Daud AS",
            subtitle = "Penerima Kitab Zabur & Suara Merdu",
            detail = "Raja yang adil, bersuara sangat merdu saat bertasbih, dan dapat melunakkan besi.",
            speakText = "Nomor 17, Nabi Daud Alaihissalam. Penerima kitab Zabur yang bersuara merdu.",
            badgeEmoji = "🛡️"
        ),
        MemorizationEntry(
            id = "nabi_18",
            orderNumber = 18,
            title = "Nabi Sulaiman AS",
            subtitle = "Memahami Bahasa Hewan & Angin",
            detail = "Putra Nabi Daud AS yang bijaksana dan diberi mukjizat mengerti bahasa semut dan burung.",
            speakText = "Nomor 18, Nabi Sulaiman Alaihissalam. Nabi yang bijaksana dan memahami bahasa hewan.",
            badgeEmoji = "🐦"
        ),
        MemorizationEntry(
            id = "nabi_19",
            orderNumber = 19,
            title = "Nabi Ilyas AS",
            subtitle = "Teguh Mengajak Menyembah Allah",
            detail = "Berdakwah penuh keteguhan agar kaumnya meninggalkan berhala.",
            speakText = "Nomor 19, Nabi Ilyas Alaihissalam. Teguh mengajak kaumnya hanya menyembah Allah.",
            badgeEmoji = "⛰️"
        ),
        MemorizationEntry(
            id = "nabi_20",
            orderNumber = 20,
            title = "Nabi Ilyasa AS",
            subtitle = "Penerus Dakwah Nabi Ilyas AS",
            detail = "Murid setia Nabi Ilyas AS yang membawa kedamaian bagi kaumnya.",
            speakText = "Nomor 20, Nabi Ilyasa Alaihissalam. Penerus dakwah Nabi Ilyas yang membawa kedamaian.",
            badgeEmoji = "🌤️"
        ),
        MemorizationEntry(
            id = "nabi_21",
            orderNumber = 21,
            title = "Nabi Yunus AS",
            subtitle = "Berdoa di Dalam Perut Ikan Paus",
            detail = "Memperbanyak zikir dan doa di dalam perut ikan besar hingga Allah menyelamatkannya.",
            speakText = "Nomor 21, Nabi Yunus Alaihissalam. Nabi yang berdoa di dalam perut ikan paus.",
            badgeEmoji = "🐋"
        ),
        MemorizationEntry(
            id = "nabi_22",
            orderNumber = 22,
            title = "Nabi Zakaria AS",
            subtitle = "Pengasuh Maryam & Tekun Berdoa",
            detail = "Tidak pernah putus asa berdoa kepada Allah hingga dikaruniai putra saleh bernama Yahya.",
            speakText = "Nomor 22, Nabi Zakaria Alaihissalam. Nabi yang tekun berdoa dan mengasuh Maryam.",
            badgeEmoji = "🕯️"
        ),
        MemorizationEntry(
            id = "nabi_23",
            orderNumber = 23,
            title = "Nabi Yahya AS",
            subtitle = "Berilmu Sejak Kecil & Berbakti",
            detail = "Putra Nabi Zakaria AS yang penyayang, lemah lembut, dan menjaga kehormatan ilmu.",
            speakText = "Nomor 23, Nabi Yahya Alaihissalam. Putra Nabi Zakaria yang berilmu sejak kecil.",
            badgeEmoji = "📖"
        ),
        MemorizationEntry(
            id = "nabi_24",
            orderNumber = 24,
            title = "Nabi Isa AS",
            subtitle = "Penerima Kitab Injil (Ulul Azmi)",
            detail = "Putra Maryam yang dapat berbicara saat bayi dan menyembuhkan orang sakit atas izin Allah.",
            speakText = "Nomor 24, Nabi Isa Alaihissalam. Penerima kitab Injil, putra Siti Maryam.",
            badgeEmoji = "✨"
        ),
        MemorizationEntry(
            id = "nabi_25",
            orderNumber = 25,
            title = "Nabi Muhammad SAW",
            subtitle = "Nabi Terakhir & Penerima Al-Qur'an (Ulul Azmi)",
            detail = "Penutup para nabi, rahmat bagi seluruh alam, teladan akhlak mulia, dan penerima Al-Qur'an.",
            speakText = "Nomor 25, Nabi Muhammad Shallallahu Alaihi Wasallam. Nabi terakhir dan penerima kitab suci Al-Qur'an.",
            badgeEmoji = "🕌"
        )
    )

    val rukunIslamList: List<MemorizationEntry> = listOf(
        MemorizationEntry(
            id = "islam_1",
            orderNumber = 1,
            title = "Mengucapkan Dua Kalimat Syahadat",
            subtitle = "Rukun Islam ke-1",
            detail = "Bersaksi bahwa tiada Tuhan selain Allah dan Nabi Muhammad SAW adalah utusan Allah.",
            speakText = "Rukun Islam ke-1: Mengucapkan dua kalimat syahadat.",
            badgeEmoji = "☝️"
        ),
        MemorizationEntry(
            id = "islam_2",
            orderNumber = 2,
            title = "Mendirikan Shalat Lima Waktu",
            subtitle = "Rukun Islam ke-2",
            detail = "Menjalankan shalat Subuh, Zuhur, Asar, Magrib, dan Isya dengan khusyuk setiap hari.",
            speakText = "Rukun Islam ke-2: Mendirikan shalat lima waktu setiap hari.",
            badgeEmoji = "🕌"
        ),
        MemorizationEntry(
            id = "islam_3",
            orderNumber = 3,
            title = "Menunaikan Zakat",
            subtitle = "Rukun Islam ke-3",
            detail = "Berbagi sebagian harta kepada orang yang membutuhkan untuk membersihkan hati dan harta.",
            speakText = "Rukun Islam ke-3: Menunaikan zakat untuk membantu sesama.",
            badgeEmoji = "🤝"
        ),
        MemorizationEntry(
            id = "islam_4",
            orderNumber = 4,
            title = "Berpuasa di Bulan Ramadhan",
            subtitle = "Rukun Islam ke-4",
            detail = "Menahan lapar, haus, dan perbuatan buruk dari terbit fajar sampai terbenam matahari.",
            speakText = "Rukun Islam ke-4: Berpuasa di bulan suci Ramadhan.",
            badgeEmoji = "🌙"
        ),
        MemorizationEntry(
            id = "islam_5",
            orderNumber = 5,
            title = "Menunaikan Ibadah Haji bagi yang Mampu",
            subtitle = "Rukun Islam ke-5",
            detail = "Mengunjungi Baitullah (Ka'bah) di Mekkah bagi umat Islam yang mampu secara fisik dan biaya.",
            speakText = "Rukun Islam ke-5: Menunaikan ibadah haji ke Baitullah bagi yang mampu.",
            badgeEmoji = "🕋"
        )
    )

    val rukunImanList: List<MemorizationEntry> = listOf(
        MemorizationEntry(
            id = "iman_1",
            orderNumber = 1,
            title = "Iman kepada Allah SWT",
            subtitle = "Rukun Iman ke-1",
            detail = "Meyakini bahwa Allah SWT Maha Esa, Pencipta alam semesta, dan hanya kepada-Nya kita beribadah.",
            speakText = "Rukun Iman ke-1: Iman kepada Allah Subhanahu Wa Ta'ala.",
            badgeEmoji = "☀️"
        ),
        MemorizationEntry(
            id = "iman_2",
            orderNumber = 2,
            title = "Iman kepada Malaikat-Malaikat Allah",
            subtitle = "Rukun Iman ke-2",
            detail = "Meyakini keberadaan malaikat yang diciptakan dari cahaya dan selalu taat menjalankan perintah Allah.",
            speakText = "Rukun Iman ke-2: Iman kepada malaikat-malaikat Allah.",
            badgeEmoji = "🌟"
        ),
        MemorizationEntry(
            id = "iman_3",
            orderNumber = 3,
            title = "Iman kepada Kitab-Kitab Allah",
            subtitle = "Rukun Iman ke-3",
            detail = "Meyakini kitab-kitab suci yang diturunkan Allah: Taurat, Zabur, Injil, dan Al-Qur'an sebagai penyempurna.",
            speakText = "Rukun Iman ke-3: Iman kepada kitab-kitab Allah, yaitu Taurat, Zabur, Injil, dan Al-Qur'an.",
            badgeEmoji = "📖"
        ),
        MemorizationEntry(
            id = "iman_4",
            orderNumber = 4,
            title = "Iman kepada Nabi dan Rasul Allah",
            subtitle = "Rukun Iman ke-4",
            detail = "Meyakini para Nabi dan Rasul utusan Allah yang menyampaikan petunjuk kebaikan kepada manusia.",
            speakText = "Rukun Iman ke-4: Iman kepada Nabi dan Rasul Allah.",
            badgeEmoji = "🌙"
        ),
        MemorizationEntry(
            id = "iman_5",
            orderNumber = 5,
            title = "Iman kepada Hari Akhir (Hari Kiamat)",
            subtitle = "Rukun Iman ke-5",
            detail = "Meyakini akan datangnya hari akhir di mana setiap amal kebaikan kita akan dibalas oleh Allah.",
            speakText = "Rukun Iman ke-5: Iman kepada Hari Akhir atau Hari Kiamat.",
            badgeEmoji = "⚖️"
        ),
        MemorizationEntry(
            id = "iman_6",
            orderNumber = 6,
            title = "Iman kepada Qada dan Qadar",
            subtitle = "Rukun Iman ke-6",
            detail = "Meyakini ketetapan dan takdir Allah SWT sambil tetap berusaha dengan baik dan berdoa.",
            speakText = "Rukun Iman ke-6: Iman kepada Qada dan Qadar, yaitu ketetapan Allah.",
            badgeEmoji = "🤲"
        )
    )

    fun entriesFor(topic: IslamicTopic): List<MemorizationEntry> = when (topic) {
        IslamicTopic.NABI_25 -> nabi25List
        IslamicTopic.RUKUN_ISLAM -> rukunIslamList
        IslamicTopic.RUKUN_IMAN -> rukunImanList
    }

    fun generateQuiz(topic: IslamicTopic, count: Int = 5): List<IslamicQuizItem> {
        return when (topic) {
            IslamicTopic.NABI_25 -> generateNabiQuiz(count)
            IslamicTopic.RUKUN_ISLAM -> generateRukunQuiz(
                entries = rukunIslamList,
                topicLabel = "Rukun Islam",
                count = count
            )
            IslamicTopic.RUKUN_IMAN -> generateRukunQuiz(
                entries = rukunImanList,
                topicLabel = "Rukun Iman",
                count = count
            )
        }
    }

    private fun generateNabiQuiz(count: Int): List<IslamicQuizItem> {
        val pool = mutableListOf<IslamicQuizItem>()

        // Fact-based questions
        val curatedFactQuestions = listOf(
            IslamicQuizItem(
                question = "Siapakah Nabi pertama yang diciptakan Allah SWT?",
                clue = "Beliau adalah manusia pertama di bumi 🌿",
                options = listOf("Nabi Adam AS", "Nabi Nuh AS", "Nabi Idris AS", "Nabi Musa AS").shuffled(),
                correctAnswer = "Nabi Adam AS",
                explanation = "Nabi Adam AS adalah manusia dan nabi pertama (urutan ke-1 dari 25 Nabi).",
                speakText = "Siapakah Nabi pertama yang diciptakan Allah?"
            ),
            IslamicQuizItem(
                question = "Siapakah Nabi terakhir dan penerima kitab suci Al-Qur'an?",
                clue = "Nabi ke-25, penutup para nabi 🕌",
                options = listOf("Nabi Muhammad SAW", "Nabi Isa AS", "Nabi Ibrahim AS", "Nabi Daud AS").shuffled(),
                correctAnswer = "Nabi Muhammad SAW",
                explanation = "Nabi Muhammad SAW adalah nabi ke-25, nabi terakhir sekaligus penerima Al-Qur'an.",
                speakText = "Siapakah Nabi terakhir dan penerima kitab suci Al-Qur'an?"
            ),
            IslamicQuizItem(
                question = "Nabi siapakah yang membuat bahtera besar saat banjir bandang?",
                clue = "Nabi ke-3 yang sangat sabar ⛵",
                options = listOf("Nabi Nuh AS", "Nabi Yunus AS", "Nabi Hud AS", "Nabi Saleh AS").shuffled(),
                correctAnswer = "Nabi Nuh AS",
                explanation = "Nabi Nuh AS (urutan ke-3) membuat bahtera besar atas perintah Allah SWT.",
                speakText = "Nabi siapakah yang membuat bahtera besar saat banjir bandang?"
            ),
            IslamicQuizItem(
                question = "Nabi siapakah yang menerima Kitab Taurat dan membelah Laut Merah?",
                clue = "Kakaknya bernama Nabi Harun AS 🌊",
                options = listOf("Nabi Musa AS", "Nabi Sulaiman AS", "Nabi Ibrahim AS", "Nabi Yusuf AS").shuffled(),
                correctAnswer = "Nabi Musa AS",
                explanation = "Nabi Musa AS (urutan ke-14) menerima Kitab Taurat dan mukjizat membelah Laut Merah.",
                speakText = "Nabi siapakah yang menerima Kitab Taurat dan membelah Laut Merah?"
            ),
            IslamicQuizItem(
                question = "Nabi siapakah yang diberi mukjizat memahami bahasa hewan?",
                clue = "Putra Nabi Daud AS 🐦",
                options = listOf("Nabi Sulaiman AS", "Nabi Ismail AS", "Nabi Idris AS", "Nabi Zakaria AS").shuffled(),
                correctAnswer = "Nabi Sulaiman AS",
                explanation = "Nabi Sulaiman AS (urutan ke-18) dapat berbicara dan memahami bahasa semut serta burung.",
                speakText = "Nabi siapakah yang diberi mukjizat memahami bahasa hewan?"
            ),
            IslamicQuizItem(
                question = "Nabi siapakah yang berdoa di dalam perut ikan paus?",
                clue = "Nabi ke-21 yang rajin berzikir 🐋",
                options = listOf("Nabi Yunus AS", "Nabi Ayyub AS", "Nabi Luth AS", "Nabi Ilyas AS").shuffled(),
                correctAnswer = "Nabi Yunus AS",
                explanation = "Nabi Yunus AS (urutan ke-21) diselamatkan Allah dari perut ikan paus karena doanya.",
                speakText = "Nabi siapakah yang berdoa di dalam perut ikan paus?"
            ),
            IslamicQuizItem(
                question = "Nabi siapakah yang membangun Ka'bah bersama Nabi Ismail AS?",
                clue = "Beliau dijuluki Khalilullah 🕋",
                options = listOf("Nabi Ibrahim AS", "Nabi Ya'qub AS", "Nabi Syu'aib AS", "Nabi Harun AS").shuffled(),
                correctAnswer = "Nabi Ibrahim AS",
                explanation = "Nabi Ibrahim AS (urutan ke-6) membangun Ka'bah di Mekkah bersama putranya, Nabi Ismail AS.",
                speakText = "Nabi siapakah yang membangun Ka'bah bersama Nabi Ismail?"
            ),
            IslamicQuizItem(
                question = "Nabi siapakah yang terkenal sebagai teladan kesabaran saat diuji sakit?",
                clue = "Nabi ke-12 yang selalu bersyukur 💚",
                options = listOf("Nabi Ayyub AS", "Nabi Zulkifli AS", "Nabi Yahya AS", "Nabi Ishaq AS").shuffled(),
                correctAnswer = "Nabi Ayyub AS",
                explanation = "Nabi Ayyub AS (urutan ke-12) sangat sabar menghadapi ujian sakit dan selalu berzikir.",
                speakText = "Nabi siapakah yang terkenal sebagai teladan kesabaran saat diuji sakit?"
            )
        )
        pool.addAll(curatedFactQuestions)

        // Add sequence order questions dynamically
        val sampleOrderIndices = listOf(1, 2, 5, 7, 10, 16, 23).shuffled().take(3)
        for (idx in sampleOrderIndices) {
            val prev = nabi25List[idx - 1]
            val target = nabi25List[idx]
            val distractors = nabi25List
                .filter { it.id != target.id && it.id != prev.id }
                .shuffled()
                .take(3)
                .map { it.title }
            pool.add(
                IslamicQuizItem(
                    question = "Setelah ${prev.title} (ke-${prev.orderNumber}), siapakah Nabi urutan ke-${target.orderNumber}?",
                    clue = "Petunjuk: ${target.subtitle} ${target.badgeEmoji}",
                    options = (distractors + target.title).shuffled(),
                    correctAnswer = target.title,
                    explanation = "Urutan ke-${target.orderNumber} adalah ${target.title} (${target.subtitle}).",
                    speakText = "Setelah ${prev.title}, siapakah Nabi urutan ke-${target.orderNumber}?"
                )
            )
        }

        return pool.shuffled().take(count)
    }

    private fun generateRukunQuiz(
        entries: List<MemorizationEntry>,
        topicLabel: String,
        count: Int
    ): List<IslamicQuizItem> {
        val shuffled = entries.shuffled().take(count)
        return shuffled.mapIndexed { idx, entry ->
            val distractors = entries
                .filter { it.id != entry.id }
                .shuffled()
                .take(3)
                .map { it.title }
            val askByMeaning = idx % 2 == 1
            if (askByMeaning) {
                IslamicQuizItem(
                    question = "Manakah $topicLabel yang sesuai dengan penjelasan ini?\n\"${entry.detail}\"",
                    clue = "${entry.badgeEmoji} ${entry.subtitle}",
                    options = (distractors + entry.title).shuffled(),
                    correctAnswer = entry.title,
                    explanation = "${entry.subtitle} adalah ${entry.title}.",
                    speakText = "Manakah $topicLabel yang sesuai? ${entry.detail}"
                )
            } else {
                IslamicQuizItem(
                    question = "Apakah bunyi $topicLabel yang ke-${entry.orderNumber}?",
                    clue = "Ingat urutan $topicLabel ya! ${entry.badgeEmoji}",
                    options = (distractors + entry.title).shuffled(),
                    correctAnswer = entry.title,
                    explanation = "$topicLabel ke-${entry.orderNumber} adalah ${entry.title}. ${entry.detail}",
                    speakText = "Apakah bunyi $topicLabel yang ke-${entry.orderNumber}?"
                )
            }
        }
    }
}
