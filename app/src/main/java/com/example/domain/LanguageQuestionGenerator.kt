package com.example.domain

import com.example.model.AgeTier
import com.example.model.ArcadePrompt
import com.example.model.LanguageChoice
import com.example.model.LearningWorld
import com.example.model.QuizQuestion
import com.example.model.VisualAid

private data class MultiLangWord(
    val emoji: String,
    val meaningIndo: String,
    val sunda: String,
    val indonesiaClue: String,
    val arabScript: String,
    val arabLatin: String,
    val inggris: String
)

private data class LanguageReasoningItem(
    val language: LanguageChoice,
    val emoji: String,
    val nativeExpression: String,
    val readingGuide: String?,
    val speakPhrase: String,
    val story: String,
    val question: String,
    val answer: String,
    val distractors: List<String>,
    val clueTip: String,
    val explanation: String
)

object LanguageQuestionGenerator {

    private val vocabBank = listOf(
        MultiLangWord("🍎", "Apel", "Apel", "Buah merah yang manis dan renyah", "تُفَّاحٌ", "Tuffāḥun", "Apple"),
        MultiLangWord("🐱", "Kucing", "Ucing", "Hewan berbulu lembut yang mengeong", "قِطٌّ", "Qiṭṭun", "Cat"),
        MultiLangWord("📖", "Buku", "Buku", "Benda berisi halaman untuk dibaca", "كِتَابٌ", "Kitābun", "Book"),
        MultiLangWord("☀️", "Matahari", "Panonpoé", "Bintang terang yang menyinari bumi di siang hari", "شَمْسٌ", "Syamsun", "Sun"),
        MultiLangWord("💧", "Air", "Cai", "Cairan bening untuk minum dan menyiram tanaman", "مَاءٌ", "Mā'un", "Water"),
        MultiLangWord("🏠", "Rumah", "Imah", "Tempat tinggal keluarga yang nyaman", "بَيْتٌ", "Baytun", "House"),
        MultiLangWord("🌸", "Bunga", "Kembang", "Bagian tanaman yang harum dan berwarna indah", "زَهْرَةٌ", "Zahratun", "Flower"),
        MultiLangWord("🐟", "Ikan", "Lauk", "Hewan bersirip yang hidup di air", "سَمَكٌ", "Samakun", "Fish"),
        MultiLangWord("🐦", "Burung", "Manuk", "Hewan bersayap yang bisa terbang di langit", "طَائِرٌ", "Ṭā'irun", "Bird"),
        MultiLangWord("🌳", "Pohon", "Tangkal", "Tumbuhan tinggi berbatang kayu dan berdaun rindang", "شَجَرَةٌ", "Syajaratun", "Tree"),
        MultiLangWord("⭐", "Bintang", "Béntang", "Cahaya kecil yang berkelip di langit malam", "نَجْمٌ", "Najmun", "Star"),
        MultiLangWord("🍞", "Roti", "Roti", "Makanan empuk dari tepung untuk sarapan", "خُبْزٌ", "Khubzun", "Bread")
    )

    private val cerdasBank = listOf(
        // Sunda
        LanguageReasoningItem(
            language = LanguageChoice.SUNDA,
            emoji = "🙏",
            nativeExpression = "Hatur nuhun",
            readingGuide = "Bahasa Sunda Sopan",
            speakPhrase = "Hatur nuhun",
            story = "Ali diberi kue yang enak oleh neneknya di Bandung. Ali ingin mengucapkan terima kasih dalam Bahasa Sunda yang sopan.",
            question = "Apa arti ungkapan Bahasa Sunda \"Hatur nuhun\"?",
            answer = "Terima kasih",
            distractors = listOf("Selamat tidur", "Sampai jumpa", "Permisi lewat"),
            clueTip = "Diucapkan saat kita menerima kebaikan atau hadiah dari orang lain.",
            explanation = "\"Hatur nuhun\" adalah ungkapan sopan dalam Bahasa Sunda yang berarti terima kasih."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.SUNDA,
            emoji = "🌅",
            nativeExpression = "Wilujeng énjing",
            readingGuide = "wi-lu-jeng en-jing",
            speakPhrase = "Wilujeng enjing",
            story = "Matahari baru saja terbit. Dila bertemu Ibu Guru di gerbang sekolah dan menyapa dalam Bahasa Sunda.",
            question = "Kapan waktu yang tepat mengucapkan \"Wilujeng énjing\"?",
            answer = "Di pagi hari (Selamat pagi)",
            distractors = listOf("Saat malam sebelum tidur", "Saat hujan turun deras", "Saat selesai makan malam"),
            clueTip = "Kata \"énjing\" dalam Bahasa Sunda artinya pagi.",
            explanation = "\"Wilujeng énjing\" berarti selamat pagi dalam Bahasa Sunda."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.SUNDA,
            emoji = "🚶",
            nativeExpression = "Punten",
            readingGuide = "Ungkapan Santun Sunda",
            speakPhrase = "Punten",
            story = "Syifa ingin melewati depan orang tua yang sedang duduk di teras rumah. Ia membungkuk sopan sambil berkata \"Punten\".",
            question = "Apa maksud kata \"Punten\" dalam situasi tersebut?",
            answer = "Permisi atau maaf",
            distractors = listOf("Ayo lari cepat", "Saya sudah kenyang", "Ini buku baru"),
            clueTip = "Menunjukkan tata krama sopan saat lewat atau meminta izin.",
            explanation = "\"Punten\" artinya permisi/maaf, dan biasanya dijawab dengan \"Mangga\" (silakan)."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.SUNDA,
            emoji = "😊",
            nativeExpression = "Kumaha damang?",
            readingGuide = "Sapaan Ramah Sunda",
            speakPhrase = "Kumaha damang?",
            story = "Saat berkunjung ke rumah paman di Garut, Ali menanyakan kabar paman dengan bahasa Sunda: \"Kumaha damang?\"",
            question = "Apa arti kalimat \"Kumaha damang?\"?",
            answer = "Bagaimana kabarnya / sehat?",
            distractors = listOf("Di mana sekolahmu?", "Berapa harga buku ini?", "Mau makan apa?"),
            clueTip = "\"Damang\" berarti sehat atau baik-baik saja.",
            explanation = "\"Kumaha damang?\" berarti menanyakan kabar kesehatan dalam Bahasa Sunda."
        ),
        // Indonesia
        LanguageReasoningItem(
            language = LanguageChoice.INDONESIA,
            emoji = "🤝",
            nativeExpression = "Tolong & Terima kasih",
            readingGuide = "Kata Ajaib Santun",
            speakPhrase = "Tolong ambilkan pensil, terima kasih",
            story = "Ali tidak bisa menjangkau buku di rak atas. Ia ingin meminta bantuan kakaknya dengan kalimat Bahasa Indonesia yang santun.",
            question = "Kata apa yang paling tepat diucapkan Ali sebelum meminta bantuan?",
            answer = "Tolong",
            distractors = listOf("Cepat!", "Bukan urusanku", "Jangan mau"),
            clueTip = "Gunakan kata santun saat meminta bantuan orang lain.",
            explanation = "Mengawali permintaan dengan kata \"Tolong\" menunjukkan sikap sopan dan menghargai orang lain."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.INDONESIA,
            emoji = "🔁",
            nativeExpression = "Lawan Kata (Antonim)",
            readingGuide = "Panas ↔ Dingin",
            speakPhrase = "Apa lawan kata dari rajin?",
            story = "Dila selalu membereskan mainan dan belajar setiap sore karena ia anak yang rajin.",
            question = "Apa lawan kata (antonim) dari kata \"rajin\"?",
            answer = "Malas",
            distractors = listOf("Pintar", "Cepat", "Bersih"),
            clueTip = "Antonim adalah kata yang maknanya berkebalikan.",
            explanation = "Lawan kata dari \"rajin\" (giat berusaha) adalah \"malas\"."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.INDONESIA,
            emoji = "✨",
            nativeExpression = "Persamaan Kata (Sinonim)",
            readingGuide = "Gembira = Senang",
            speakPhrase = "Apa persamaan kata dari pintar?",
            story = "Syifa selalu rajin membaca buku sehingga ia menjadi anak yang pintar di kelasnya.",
            question = "Apa persamaan kata (sinonim) dari \"pintar\"?",
            answer = "Cerdas",
            distractors = listOf("Lambat", "Sedih", "Kecil"),
            clueTip = "Sinonim adalah kata berbeda yang memiliki arti hampir sama.",
            explanation = "Sinonim kata \"pintar\" adalah \"cerdas\" atau \"pandai\"."
        ),
        // Arab
        LanguageReasoningItem(
            language = LanguageChoice.ARAB,
            emoji = "🕌",
            nativeExpression = "صَبَاحُ الْخَيْرِ",
            readingGuide = "Ṣabāḥul khair",
            speakPhrase = "صباح الخير",
            story = "Di kelas Bahasa Arab pagi hari, Ustaz menyapa Ali dan teman-temannya dengan kalimat \"Ṣabāḥul khair\".",
            question = "Apa arti sapaan Bahasa Arab \"Ṣabāḥul khair\"?",
            answer = "Selamat pagi",
            distractors = listOf("Selamat malam", "Terima kasih banyak", "Sampai besok"),
            clueTip = "\"Ṣabāḥ\" berarti pagi, dan \"khair\" berarti kebaikan.",
            explanation = "\"Ṣabāḥul khair\" berarti selamat pagi, dan dijawab dengan \"Ṣabāḥun nūr\"."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.ARAB,
            emoji = "🌟",
            nativeExpression = "شُكْرًا",
            readingGuide = "Syukran",
            speakPhrase = "شكرا",
            story = "Teman Syifa meminjamkan penghapus saat pelajaran menulis. Syifa tersenyum dan mengucapkan \"Syukran\".",
            question = "Apa arti kata Bahasa Arab \"Syukran\"?",
            answer = "Terima kasih",
            distractors = listOf("Apa kabar", "Saya lapar", "Silakan duduk"),
            clueTip = "Mirip dengan kata \"syukur\" dalam Bahasa Indonesia!",
            explanation = "\"Syukran\" berarti terima kasih dalam Bahasa Arab, dan dijawab \"Afwan\" (sama-sama)."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.ARAB,
            emoji = "🎒",
            nativeExpression = "مَدْرَسَةٌ",
            readingGuide = "Madrasatun",
            speakPhrase = "مدرسة",
            story = "Setiap pagi Ali memakai seragam, membawa tas berisi buku, lalu berangkat menuju \"Madrasatun\".",
            question = "Tempat apakah \"Madrasatun\" dalam Bahasa Arab?",
            answer = "Sekolah",
            distractors = listOf("Dapur", "Kebun binatang", "Pasar ikan"),
            clueTip = "Di Indonesia juga ada kata \"Madrasah\" yang diserap dari Bahasa Arab!",
            explanation = "\"Madrasatun\" berarti sekolah, tempat anak-anak belajar bersama guru."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.ARAB,
            emoji = "✏️",
            nativeExpression = "قَلَمٌ",
            readingGuide = "Qalamun",
            speakPhrase = "قلم",
            story = "Dila ingin menulis namanya di buku tulis menggunakan \"Qalamun\".",
            question = "Alat apakah \"Qalamun\" (قَلَمٌ) dalam Bahasa Arab?",
            answer = "Pena / alat tulis",
            distractors = listOf("Sepatu sekolah", "Meja makan", "Pintu kelas"),
            clueTip = "Ingat Surah Al-Qalam yang berarti pena!",
            explanation = "\"Qalamun\" berarti pena atau alat untuk menulis."
        ),
        // Inggris
        LanguageReasoningItem(
            language = LanguageChoice.INGGRIS,
            emoji = "🇬🇧",
            nativeExpression = "Good morning!",
            readingGuide = "gud mor-ning",
            speakPhrase = "Good morning!",
            story = "Matahari pagi bersinar cerah. Dila menyapa gurunya dalam Bahasa Inggris: \"Good morning, Teacher!\"",
            question = "Apa arti sapaan \"Good morning\" dalam Bahasa Indonesia?",
            answer = "Selamat pagi",
            distractors = listOf("Selamat malam", "Selamat ulang tahun", "Sampai jumpa"),
            clueTip = "\"Morning\" berarti waktu pagi hari.",
            explanation = "\"Good morning\" digunakan untuk menyapa di pagi hari."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.INGGRIS,
            emoji = "🍎",
            nativeExpression = "I like red apples",
            readingGuide = "ai laik red e-pels",
            speakPhrase = "I like red apples",
            story = "Syifa menunjuk buah apel merah di meja makan lalu berkata: \"I like red apples.\"",
            question = "Apa arti kalimat \"I like red apples\"?",
            answer = "Saya suka apel merah",
            distractors = listOf("Saya punya sepeda biru", "Apel ini sangat pahit", "Saya sedang tidur"),
            clueTip = "I = saya, like = suka, red = merah, apples = apel.",
            explanation = "\"I like red apples\" berarti \"Saya suka apel merah\"."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.INGGRIS,
            emoji = "🙏",
            nativeExpression = "Thank you very much",
            readingGuide = "thengk yu ve-ri mac",
            speakPhrase = "Thank you very much",
            story = "Ali dibantu temannya merapikan buku yang jatuh. Ia mengucapkan \"Thank you very much!\".",
            question = "Apa jawaban sopan yang cocok untuk membalas \"Thank you\"?",
            answer = "You're welcome (Sama-sama)",
            distractors = listOf("Good night (Selamat malam)", "I am hungry (Saya lapar)", "Open the door (Buka pintu)"),
            clueTip = "Balasan untuk ucapan terima kasih adalah sama-sama.",
            explanation = "\"You're welcome\" adalah balasan sopan untuk \"Thank you\" yang berarti sama-sama."
        )
    )

    private val juaraBank = listOf(
        // Sunda
        LanguageReasoningItem(
            language = LanguageChoice.SUNDA,
            emoji = "🌿",
            nativeExpression = "Dahar → Tuang",
            readingGuide = "Undak-Usuk Basa Sunda",
            speakPhrase = "Bapa nuju tuang",
            story = "Dalam Bahasa Sunda ada tingkatan sopan santun (undak-usuk basa). Untuk teman sebaya kita memakai \"dahar\" (makan), tetapi untuk orang tua kita memakai kata lemes.",
            question = "Manakah kalimat Bahasa Sunda yang paling sopan untuk mengatakan \"Ayah sedang makan\"?",
            answer = "Bapa nuju tuang",
            distractors = listOf("Bapa keur nyatu", "Bapa nuju sare", "Bapa keur ulin"),
            clueTip = "\"Nuju\" = sedang (lemes), \"tuang\" = makan untuk orang yang dihormati.",
            explanation = "Dalam tata krama Bahasa Sunda, \"tuang\" digunakan untuk menghormati orang tua, sedangkan \"neda\" untuk diri sendiri."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.SUNDA,
            emoji = "🏡",
            nativeExpression = "Bumi vs Imah",
            readingGuide = "Analogi Basa Lemes",
            speakPhrase = "Imah jadi bumi, panon jadi soca",
            story = "Nalar pola Bahasa Sunda halus (Basa Lemes): \"Imah\" (rumah) menjadi \"Bumi\".",
            question = "Jika \"saré\" (tidur) diubah menjadi Bahasa Sunda halus (lemes) untuk orang tua, kata yang tepat adalah...",
            answer = "Kulem",
            distractors = listOf("Lumpat", "Maca", "Nginum"),
            clueTip = "Ingat kosakata halus Sunda untuk beristirahat di malam hari.",
            explanation = "Basa lemes untuk \"saré\" (tidur) dalam Bahasa Sunda adalah \"kulem\"."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.SUNDA,
            emoji = "🚶",
            nativeExpression = "Indit → Angkat",
            readingGuide = "Basa Lemes Sunda",
            speakPhrase = "Ibu nuju angkat ka pasar",
            story = "Dalam Bahasa Sunda, kata \"indit\" (pergi) memiliki bentuk halus (lemes) untuk orang tua.",
            question = "Manakah kata halus untuk \"pergi\" saat membicarakan Ibu atau Ayah?",
            answer = "Angkat",
            distractors = listOf("Ulin", "Lumpat", "Cicing"),
            clueTip = "\"Ibu nuju ___ ka kantor.\"",
            explanation = "\"Angkat\" adalah bentuk halus (lemes) untuk pergi/berangkat bagi orang yang dihormati."
        ),
        // Indonesia
        LanguageReasoningItem(
            language = LanguageChoice.INDONESIA,
            emoji = "🇮🇩",
            nativeExpression = "Besar pasak daripada tiang",
            readingGuide = "Penalaran Peribahasa",
            speakPhrase = "Besar pasak daripada tiang",
            story = "Ali belajar mengelola uang saku. Ayah menasihatinya agar tidak seperti peribahasa \"Besar pasak daripada tiang\".",
            question = "Apa makna peribahasa \"Besar pasak daripada tiang\"?",
            answer = "Pengeluaran lebih besar daripada pendapatan",
            distractors = listOf("Rumah kayu lebih kuat dari batu", "Tiang bendera harus sangat tinggi", "Menabung membuat uang berkurang"),
            clueTip = "Pasak (pengunci/pengeluaran) melebihi tiang (penopang/pemasukan).",
            explanation = "Peribahasa ini mengingatkan agar kita hidup hemat dan tidak belanja melebihi uang yang dimiliki."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.INDONESIA,
            emoji = "✍️",
            nativeExpression = "Kata Baku Bahasa Indonesia",
            readingGuide = "Ejaan Resmi KBBI",
            speakPhrase = "Manakah penulisan kata baku yang benar?",
            story = "Syifa sedang menulis karangan lomba literasi sekolah. Ia harus memilih kata baku sesuai KBBI.",
            question = "Manakah pasangan kata baku Bahasa Indonesia yang benar?",
            answer = "Apotek dan praktik",
            distractors = listOf("Apotik dan praktek", "Nafas dan aktifitas", "Ijasah dan kwalitas"),
            clueTip = "Perhatikan ejaan baku: apotek (bukan apotik), praktik (bukan praktek).",
            explanation = "Menurut KBBI, bentuk baku yang benar adalah \"apotek\" dan \"praktik\"."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.INDONESIA,
            emoji = "💡",
            nativeExpression = "Ringan tangan",
            readingGuide = "Ungkapan / Idiom",
            speakPhrase = "Dila dikenal sebagai anak yang ringan tangan",
            story = "Di sekolah, Dila dikenal sebagai anak yang ringan tangan saat teman-temannya membutuhkan bantuan merapikan kelas.",
            question = "Apa arti ungkapan \"ringan tangan\" dalam kalimat tersebut?",
            answer = "Suka menolong dengan cepat",
            distractors = listOf("Tangannya tidak pernah kotor", "Suka mengangkat benda ringan saja", "Suka mengambil barang orang lain"),
            clueTip = "Perhatikan konteksnya: membantu teman-teman merapikan kelas.",
            explanation = "Dalam konteks kebaikan, \"ringan tangan\" berarti rajin dan suka menolong."
        ),
        // Arab
        LanguageReasoningItem(
            language = LanguageChoice.ARAB,
            emoji = "🕌",
            nativeExpression = "طَالِبٌ  ↔  طَالِبَةٌ",
            readingGuide = "Ṭālibun (L) ↔ Ṭālibatun (P)",
            speakPhrase = "طالب و طالبة",
            story = "Nalar pola Bahasa Arab: Akhiran tā' marbūṭah (ـة / -atun) menandakan bentuk perempuan (mu'annats). Contoh: \"Ṭālibun\" (siswa laki-laki) → \"Ṭālibatun\" (siswi perempuan).",
            question = "Jika \"Mudarrisun\" (مُدَرِّسٌ) artinya guru laki-laki, maka guru perempuan adalah...",
            answer = "مُدَرِّسَةٌ (Mudarrisatun)",
            distractors = listOf("كِتَابٌ (Kitābun)", "قَلَمٌ (Qalamun)", "بَيْتٌ (Baytun)"),
            clueTip = "Tambahkan akhiran tā' marbūṭah (ـة / -atun) pada kata dasarnya!",
            explanation = "Dengan menambahkan akhiran \"-atun\" (ـة), \"Mudarrisun\" menjadi \"Mudarrisatun\" (guru perempuan)."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.ARAB,
            emoji = "📚",
            nativeExpression = "كَتَبَ → مَكْتَبَةٌ",
            readingGuide = "Kataba (menulis) → Maktabatun",
            speakPhrase = "مكتبة",
            story = "Nalar akar kata Bahasa Arab: Akar kata K-T-B berhubungan dengan tulis-menulis dan buku (Kitāb = buku, Maktab = meja tulis).",
            question = "Berdasarkan pola tersebut, tempat apakah \"Maktabatun\" (مَكْتَبَةٌ)?",
            answer = "Perpustakaan atau toko buku",
            distractors = listOf("Lapangan sepak bola", "Kolam renang", "Stasiun kereta"),
            clueTip = "Awalan \"Ma-\" pada akar kata buku (K-T-B) sering menunjukkan nama tempat.",
            explanation = "Karena berakar dari K-T-B (buku/menulis), \"Maktabatun\" berarti perpustakaan atau tempat buku."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.ARAB,
            emoji = "🧭",
            nativeExpression = "هٰذَا  ↔  هٰذِهِ",
            readingGuide = "Hādzā (L) ↔ Hādzihi (P)",
            speakPhrase = "هذا كتاب وهذه مدرسة",
            story = "Nalar kata tunjuk Bahasa Arab: \"Hādzā\" dipakai untuk kata benda laki-laki (tanpa ة), sedangkan \"Hādzihi\" untuk kata benda berakhiran ة (perempuan).",
            question = "Kata tunjuk yang tepat untuk \"___ سَبُّورَةٌ\" (Sabburatun = papan tulis) adalah...",
            answer = "هٰذِهِ (Hādzihi)",
            distractors = listOf("هٰذَا (Hādzā)", "أَنَا (Anā)", "نَحْنُ (Naḥnu)"),
            clueTip = "Lihat huruf terakhir kata \"سَبُّورَةٌ\" — ada tā' marbūṭah (ة)!",
            explanation = "Karena \"Sabburatun\" diakhiri huruf ة (mu'annats), kata tunjuk yang tepat adalah \"Hādzihi\"."
        ),
        // Inggris
        LanguageReasoningItem(
            language = LanguageChoice.INGGRIS,
            emoji = "⏰",
            nativeExpression = "Yesterday = Waktu Lampau",
            readingGuide = "Simple Past Tense",
            speakPhrase = "Yesterday Ali went to the library",
            story = "Perhatikan keterangan waktu \"Yesterday\" (kemarin). Dalam Bahasa Inggris, kejadian yang sudah lewat menggunakan kata kerja bentuk kedua (Past Tense).",
            question = "Lengkapi kalimat: \"Yesterday, Ali ___ to the library with Dila.\"",
            answer = "went",
            distractors = listOf("go", "going", "will go"),
            clueTip = "\"Go\" (sekarang) berubah menjadi \"went\" untuk waktu kemarin (yesterday).",
            explanation = "Karena ada kata \"Yesterday\" (kemarin), kata kerja \"go\" berubah menjadi bentuk lampau \"went\"."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.INGGRIS,
            emoji = "🧩",
            nativeExpression = "Book : Read = Pencil : ?",
            readingGuide = "Analogi Bahasa Inggris",
            speakPhrase = "Book is to read as pencil is to write",
            story = "Pecahkan analogi Bahasa Inggris ini: Kita menggunakan \"Book\" (buku) untuk \"Read\" (membaca).",
            question = "Pasangan kata yang tepat untuk \"Pencil : ___\" adalah...",
            answer = "Write (menulis)",
            distractors = listOf("Swim (berenang)", "Sleep (tidur)", "Eat (makan)"),
            clueTip = "Apa kegunaan utama sebuah pensil (pencil)?",
            explanation = "Buku dipakai untuk membaca (read), sedangkan pensil dipakai untuk menulis (write)."
        ),
        LanguageReasoningItem(
            language = LanguageChoice.INGGRIS,
            emoji = "🔢",
            nativeExpression = "One cat → Three cats",
            readingGuide = "Singular & Plural",
            speakPhrase = "Syifa has three cute cats",
            story = "Dalam Bahasa Inggris, benda berjumlah lebih dari satu biasanya ditambah akhiran \"-s\".",
            question = "Manakah kalimat Bahasa Inggris yang tepat untuk \"Syifa punya 3 buku\"?",
            answer = "Syifa has three books",
            distractors = listOf("Syifa have three book", "Syifa is three book", "Syifa has one books"),
            clueTip = "Untuk 1 orang (Syifa) gunakan \"has\", dan untuk 3 buku gunakan \"books\"!",
            explanation = "\"Syifa has three books\" benar karena subjek tunggal memakai \"has\" dan benda jamak memakai \"-s\"."
        )
    )

    fun generateRound(
        language: LanguageChoice,
        ageTier: AgeTier,
        count: Int = 5
    ): List<QuizQuestion> {
        return when (ageTier) {
            AgeTier.TUNAS -> generateTunasRound(language, count)
            AgeTier.CERDAS -> generateFromReasoningBank(cerdasBank, language, count, "Konteks & Sapaan")
            AgeTier.JUARA -> generateFromReasoningBank(juaraBank, language, count, "Logika & Pola Bahasa")
        }
    }

    private fun generateTunasRound(language: LanguageChoice, count: Int): List<QuizQuestion> {
        val selectedLanguages = if (language == LanguageChoice.ALL) {
            LanguageChoice.concreteLanguages.shuffled()
        } else {
            List(count) { language }
        }
        val words = vocabBank.shuffled().take(count)

        return words.mapIndexed { idx, word ->
            val lang = selectedLanguages[idx % selectedLanguages.size]
            val distractors = vocabBank.filter { it.meaningIndo != word.meaningIndo }.shuffled().take(3)
            val (nativeText, readingGuide, speakPhrase) = extractWordForLanguage(word, lang)

            val options = (listOf("${word.emoji} ${word.meaningIndo}") +
                distractors.map { "${it.emoji} ${it.meaningIndo}" }).shuffled()

            val promptQuestion = if (lang == LanguageChoice.INDONESIA) {
                "Benda apakah ini?"
            } else {
                "Apa arti \"$nativeText\"?"
            }

            val storyText = if (lang == LanguageChoice.INDONESIA) {
                "Petunjuk Bahasa Indonesia: ${word.indonesiaClue}."
            } else {
                "Dalam ${lang.displayName}, kata ini dibaca \"${readingGuide ?: nativeText}\". Ketuk tombol suara lalu pilih gambar yang cocok!"
            }

            QuizQuestion(
                world = LearningWorld.BAHASA,
                tag = "${lang.flagEmoji} ${lang.shortName} • Kosakata",
                question = promptQuestion,
                story = storyText,
                speakText = if (lang == LanguageChoice.INDONESIA) {
                    "${word.indonesiaClue}. Benda apakah ini?"
                } else {
                    "Dalam ${lang.displayName}, apa arti ${readingGuide ?: nativeText}?"
                },
                options = options,
                correctAnswer = "${word.emoji} ${word.meaningIndo}",
                visualAid = VisualAid.LanguageCard(
                    language = lang,
                    emoji = if (lang == LanguageChoice.INDONESIA) "❓" else "🗣️",
                    nativeExpression = if (lang == LanguageChoice.INDONESIA) word.indonesiaClue else nativeText,
                    readingGuide = if (lang == LanguageChoice.INDONESIA) "Tebak benda dari ciri-cirinya!" else readingGuide,
                    speakPhrase = speakPhrase,
                    clueTip = "Ketuk kartu untuk mendengar pengucapan ${lang.displayName}!"
                ),
                explanation = if (lang == LanguageChoice.INDONESIA) {
                    "${word.emoji} ${word.meaningIndo}: ${word.indonesiaClue}."
                } else {
                    "Dalam ${lang.displayName}, \"$nativeText\"${readingGuide?.let { " ($it)" }.orEmpty()} artinya ${word.meaningIndo} (${word.emoji})."
                }
            )
        }
    }

    private fun generateFromReasoningBank(
        bank: List<LanguageReasoningItem>,
        language: LanguageChoice,
        count: Int,
        tagSuffix: String
    ): List<QuizQuestion> {
        val filtered = if (language == LanguageChoice.ALL) {
            bank.shuffled()
        } else {
            val primary = bank.filter { it.language == language }.shuffled()
            if (primary.size >= count) {
                primary
            } else {
                primary + buildExtraVocabChallenges(language, count - primary.size)
            }
        }

        return filtered.take(count).map { item ->
            QuizQuestion(
                world = LearningWorld.BAHASA,
                tag = "${item.language.flagEmoji} ${item.language.shortName} • $tagSuffix",
                question = item.question,
                story = item.story,
                speakText = "${item.story} ${item.question}",
                options = (listOf(item.answer) + item.distractors).shuffled(),
                correctAnswer = item.answer,
                visualAid = VisualAid.LanguageCard(
                    language = item.language,
                    emoji = item.emoji,
                    nativeExpression = item.nativeExpression,
                    readingGuide = item.readingGuide,
                    speakPhrase = item.speakPhrase,
                    clueTip = item.clueTip
                ),
                explanation = item.explanation
            )
        }
    }

    private fun buildExtraVocabChallenges(language: LanguageChoice, needed: Int): List<LanguageReasoningItem> {
        return vocabBank.shuffled().take(needed).map { word ->
            val (nativeText, readingGuide, speakPhrase) = extractWordForLanguage(word, language)
            val distractors = vocabBank.filter { it.meaningIndo != word.meaningIndo }.shuffled().take(3)
            val labelWithGuide = if (readingGuide != null) "$nativeText ($readingGuide)" else nativeText
            val distractorLabels = distractors.map { d ->
                val (dn, dg, _) = extractWordForLanguage(d, language)
                if (dg != null) "$dn ($dg)" else dn
            }
            LanguageReasoningItem(
                language = language,
                emoji = word.emoji,
                nativeExpression = "${word.emoji} ${word.meaningIndo}",
                readingGuide = "Terjemahkan ke ${language.displayName}",
                speakPhrase = speakPhrase,
                story = "Ayo hubungkan kosakata Bahasa Indonesia \"${word.meaningIndo}\" (${word.indonesiaClue.lowercase()}) ke dalam ${language.displayName}!",
                question = "Apa bahasa ${language.shortName} dari \"${word.meaningIndo}\"?",
                answer = labelWithGuide,
                distractors = distractorLabels,
                clueTip = "Ketuk kartu untuk mendengar cara mengucapkannya dalam ${language.displayName}!",
                explanation = "\"${word.meaningIndo}\" dalam ${language.displayName} adalah $labelWithGuide."
            )
        }
    }

    fun generateArcadePrompt(ageTier: AgeTier): ArcadePrompt {
        val lang = LanguageChoice.concreteLanguages.filter { it != LanguageChoice.INDONESIA }.random()
        val target = vocabBank.random()
        val distractors = vocabBank.filter { it.meaningIndo != target.meaningIndo }.shuffled().take(3)
        val (nativeText, readingGuide, _) = extractWordForLanguage(target, lang)

        return if (ageTier == AgeTier.TUNAS) {
            val shown = readingGuide ?: nativeText
            ArcadePrompt(
                promptText = "${lang.flagEmoji} ${lang.shortName}: $shown",
                speakText = "Dalam ${lang.displayName}, apa arti $shown?",
                correctLabel = "${target.emoji} ${target.meaningIndo}",
                distractors = distractors.map { "${it.emoji} ${it.meaningIndo}" },
                world = LearningWorld.BAHASA
            )
        } else {
            val targetShort = readingGuide ?: nativeText
            ArcadePrompt(
                promptText = "${lang.flagEmoji} ${lang.shortName} dari ${target.emoji} ${target.meaningIndo}?",
                speakText = "Apa ${lang.displayName} dari ${target.meaningIndo}?",
                correctLabel = targetShort,
                distractors = distractors.map { d ->
                    val (dn, dg, _) = extractWordForLanguage(d, lang)
                    dg ?: dn
                },
                world = LearningWorld.BAHASA
            )
        }
    }

    private fun extractWordForLanguage(word: MultiLangWord, lang: LanguageChoice): Triple<String, String?, String> {
        return when (lang) {
            LanguageChoice.SUNDA -> Triple(word.sunda, null, word.sunda)
            LanguageChoice.INDONESIA, LanguageChoice.ALL -> Triple(word.meaningIndo, null, word.meaningIndo)
            LanguageChoice.ARAB -> Triple(word.arabScript, word.arabLatin, word.arabScript)
            LanguageChoice.INGGRIS -> Triple(word.inggris, null, word.inggris)
        }
    }
}
