package com.example.domain

import com.example.model.AgeTier
import com.example.model.ArcadeFilter
import com.example.model.ArcadePrompt
import com.example.model.LearningWorld
import com.example.model.QuizQuestion
import com.example.model.VisualAid
import kotlin.random.Random

private data class CountItem(val emoji: String, val name: String)
private data class TunasWord(val word: String, val syllables: List<String>, val emoji: String, val clue: String)
private data class ReadingStory(
    val story: String,
    val question: String,
    val answer: String,
    val distractors: List<String>,
    val explain: String
)

object QuestionGenerator {

    private val itemPool = listOf(
        CountItem("🍎", "apel"),
        CountItem("⭐", "bintang"),
        CountItem("🧁", "kue"),
        CountItem("🎈", "balon"),
        CountItem("🍓", "stroberi"),
        CountItem("🍊", "jeruk"),
        CountItem("🐟", "ikan"),
        CountItem("🌸", "bunga")
    )

    private val childNames = listOf("Ali", "Dila", "Syifa")

    private val tunasWords = listOf(
        TunasWord("BUKU", listOf("BU", "KU"), "📖", "Dipakai untuk membaca cerita."),
        TunasWord("BOLA", listOf("BO", "LA"), "⚽", "Bulat dan bisa ditendang."),
        TunasWord("APEL", listOf("A", "PEL"), "🍎", "Buah merah yang manis dan renyah."),
        TunasWord("KUDA", listOf("KU", "DA"), "🐴", "Hewan berkaki empat yang berlari cepat."),
        TunasWord("IKAN", listOf("I", "KAN"), "🐟", "Hewan yang berenang di air."),
        TunasWord("MATA", listOf("MA", "TA"), "👀", "Digunakan untuk melihat."),
        TunasWord("BAJU", listOf("BA", "JU"), "👕", "Pakaian yang kita kenakan setiap hari."),
        TunasWord("SAPI", listOf("SA", "PI"), "🐄", "Hewan penghasil susu segar."),
        TunasWord("ROTI", listOf("RO", "TI"), "🍞", "Makanan lembut untuk sarapan."),
        TunasWord("TOPI", listOf("TO", "PI"), "🧢", "Dipakai di kepala saat panas."),
        TunasWord("GIGI", listOf("GI", "GI"), "🦷", "Harus disikat agar bersih dan sehat."),
        TunasWord("PENA", listOf("PE", "NA"), "🖊️", "Alat untuk menulis di kertas.")
    )

    private val cerdasStories = listOf(
        ReadingStory(
            story = "Dila menyiram tanaman bunga di halaman setiap pagi. Setelah seminggu, kuncup bunga mawar mulai mekar indah.",
            question = "Mengapa bunga mawar Dila bisa mekar dengan indah?",
            answer = "Karena rajin disiram setiap pagi",
            distractors = listOf(
                "Karena ditaruh di dalam lemari",
                "Karena tidak pernah terkena matahari",
                "Karena dipetik setiap malam"
            ),
            explain = "Tanaman membutuhkan air setiap hari agar tumbuh sehat dan berbunga."
        ),
        ReadingStory(
            story = "Langit di luar tiba-tiba menjadi mendung gelap dan angin bertiup kencang. Ali segera membawa payung sebelum berangkat mengaji.",
            question = "Mengapa Ali membawa payung?",
            answer = "Karena sebentar lagi akan turun hujan",
            distractors = listOf(
                "Karena matahari sangat terik",
                "Karena Ali ingin bermain layangan",
                "Karena payungnya baru dibeli"
            ),
            explain = "Langit mendung gelap dan angin kencang adalah tanda akan turun hujan."
        ),
        ReadingStory(
            story = "Syifa menemukan dompet kecil di dekat bangku taman sekolah. Ia tidak membukanya sendiri, melainkan langsung menyerahkannya ke Ibu Guru.",
            question = "Sifat baik apa yang ditunjukkan oleh Syifa?",
            answer = "Jujur dan amanah",
            distractors = listOf(
                "Pemalu dan penakut",
                "Ceroboh dan pelupa",
                "Sombong dan pemarah"
            ),
            explain = "Mengembalikan barang temuan kepada guru menunjukkan sikap jujur dan dapat dipercaya."
        ),
        ReadingStory(
            story = "Sebelum makan siang, Ali selalu mencuci tangan memakai sabun dan air mengalir selama 20 detik.",
            question = "Apa manfaat utama dari kebiasaan Ali tersebut?",
            answer = "Tangan bersih dari kuman penyakit",
            distractors = listOf(
                "Makanan menjadi lebih pedas",
                "Tangan menjadi lebih berat",
                "Meja makan menjadi lebih luas"
            ),
            explain = "Mencuci tangan dengan sabun membersihkan kuman agar tidak masuk ke perut saat makan."
        ),
        ReadingStory(
            story = "Kelinci milik Dila sangat suka makan wortel dan sayuran hijau. Hari ini kandangnya dibersihkan agar kelinci tetap nyaman.",
            question = "Apa makanan kesukaan kelinci Dila berdasarkan cerita?",
            answer = "Wortel dan sayuran hijau",
            distractors = listOf(
                "Ikan goreng dan kerupuk",
                "Batu kerikil dan pasir",
                "Permen dan es krim"
            ),
            explain = "Di kalimat pertama disebutkan bahwa kelinci Dila suka makan wortel dan sayuran hijau."
        ),
        ReadingStory(
            story = "Lengkapi kalimat ini dengan kata yang tepat: \"Saat menyeberang jalan raya, kita harus melihat ke kanan dan ke ___ terlebih dahulu.\"",
            question = "Kata yang tepat untuk mengisi titik-titik adalah...",
            answer = "kiri",
            distractors = listOf("atas", "belakang", "dalam"),
            explain = "Aturan keselamatan menyeberang jalan adalah menengok ke kanan dan ke kiri untuk memastikan aman."
        ),
        ReadingStory(
            story = "Lengkapi kalimat ini: \"Syifa rajin menabung sebagian uang jajannya di ___ agar bisa membeli buku cerita baru.\"",
            question = "Kata yang tepat untuk melengkapi kalimat tersebut adalah...",
            answer = "celengan",
            distractors = listOf("wajan", "sepatu", "bantal"),
            explain = "Celengan adalah tempat menyimpan uang tabungan anak di rumah."
        )
    )

    private val juaraStories = listOf(
        ReadingStory(
            story = "Lebah madu memiliki peran luar biasa bagi alam. Saat hinggap dari satu bunga ke bunga lain untuk menghisap nektar, serbuk sari menempel pada tubuh lebah dan membantu penyerbukan. Tanpa lebah, banyak buah dan sayuran tidak dapat tumbuh dengan baik.",
            question = "Apa gagasan utama (ide pokok) dari paragraf tersebut?",
            answer = "Lebah berperan penting membantu penyerbukan tanaman",
            distractors = listOf(
                "Lebah hanya menyukai bunga berwarna merah",
                "Semua tanaman bisa berbuah tanpa penyerbukan",
                "Nektar bunga rasanya sangat asin"
            ),
            explain = "Seluruh kalimat menjelaskan bagaimana lebah membantu penyerbukan agar buah dan sayur bisa tumbuh."
        ),
        ReadingStory(
            story = "Di sebuah desa, warga sepakat membuat lubang biopori di setiap halaman rumah. Saat musim hujan tiba, air hujan meresap cepat ke dalam tanah melalui lubang tersebut sehingga jalan desa tidak lagi tergenang banjir dan sumur warga tetap terisi saat kemarau.",
            question = "Hubungan sebab-akibat yang benar berdasarkan teks adalah...",
            answer = "Adanya biopori membuat air meresap sehingga mencegah banjir",
            distractors = listOf(
                "Musim kemarau membuat lubang biopori tertutup salju",
                "Warga membuat biopori agar jalan desa menjadi licin",
                "Biopori mengurangi jumlah air di dalam sumur warga"
            ),
            explain = "Sebab: dibuat lubang biopori. Akibat: air hujan meresap ke tanah, desa bebas banjir, dan cadangan air tanah terjaga."
        ),
        ReadingStory(
            story = "Ali ingin membeli tas sekolah seharga Rp80.000. Ia sudah memiliki tabungan Rp50.000 dan menyisihkan Rp5.000 setiap hari. Dengan sabar, ia menunda membeli mainan agar tujuannya segera tercapai.",
            question = "Nilai karakter dan penalaran apa yang tampak pada cerita Ali?",
            answer = "Disiplin menabung dan tahu prioritas kebutuhan",
            distractors = listOf(
                "Boros karena membeli semua barang sekaligus",
                "Mengeluh karena harga tas terlalu murah",
                "Meminjam uang tanpa berencana mengembalikan"
            ),
            explain = "Ali menunda keinginan (mainan) demi kebutuhan utama (tas sekolah) dengan menabung secara teratur."
        ),
        ReadingStory(
            story = "Tumbuhan hijau melakukan fotosintesis pada siang hari dengan bantuan cahaya matahari, air, dan karbon dioksida. Dari proses ini, tumbuhan menghasilkan makanan untuk dirinya sendiri serta melepaskan oksigen yang kita hirup setiap detik.",
            question = "Apa yang akan terjadi jika jumlah pohon di kota terus berkurang drastis?",
            answer = "Udara menjadi lebih panas dan pasokan oksigen berkurang",
            distractors = listOf(
                "Cahaya matahari akan berhenti menyinari bumi",
                "Air hujan akan berubah menjadi oksigen padat",
                "Tumbuhan tidak lagi memerlukan air"
            ),
            explain = "Pohon menghasilkan oksigen dan menyerap karbon dioksida; jika pohon berkurang, kualitas udara ikut menurun."
        ),
        ReadingStory(
            story = "Wayang kulit, batik, dan angklung adalah warisan budaya Indonesia yang telah diakui dunia oleh UNESCO. Generasi muda dapat melestarikannya dengan mengenal sejarahnya, bangga memakainya, dan memperkenalkannya secara kreatif.",
            question = "Apa arti kata \"melestarikan\" pada paragraf tersebut?",
            answer = "Menjaga agar tetap ada dan tidak punah",
            distractors = listOf(
                "Menyimpan rapat-rapat agar tidak dilihat orang",
                "Mengganti seluruh budaya lama dengan yang asing",
                "Melupakan sejarah agar lebih cepat"
            ),
            explain = "Melestarikan berarti merawat, menjaga, dan mewariskan budaya supaya tetap hidup sepanjang zaman."
        ),
        ReadingStory(
            story = "Ketika Dila dan Syifa bekerja kelompok membuat poster hemat energi, Dila pandai menggambar sedangkan Syifa mahir menyusun kalimat ajakan. Mereka membagi tugas sesuai keahlian masing-masing sehingga poster selesai tepat waktu dan sangat menarik.",
            question = "Kesimpulan terbaik dari cerita Dila dan Syifa adalah...",
            answer = "Kerja sama sesuai keahlian membuat tugas lebih cepat dan baik",
            distractors = listOf(
                "Bekerja sendiri selalu lebih baik daripada berkelompok",
                "Poster hemat energi tidak membutuhkan gambar sama sekali",
                "Membagi tugas membuat pekerjaan menjadi lambat"
            ),
            explain = "Kolaborasi yang memadukan kelebihan masing-masing anggota menghasilkan karya maksimal."
        )
    )

    fun generateRound(
        world: LearningWorld,
        ageTier: AgeTier,
        count: Int = 5,
        languageChoice: com.example.model.LanguageChoice = com.example.model.LanguageChoice.ALL
    ): List<QuizQuestion> {
        if (world == LearningWorld.BACA) {
            return generateReadingRound(ageTier, count)
        }
        if (world == LearningWorld.BAHASA) {
            return LanguageQuestionGenerator.generateRound(languageChoice, ageTier, count)
        }
        return List(count) { generateMathQuestion(world, ageTier) }
    }

    private fun generateReadingRound(ageTier: AgeTier, count: Int): List<QuizQuestion> {
        return when (ageTier) {
            AgeTier.TUNAS -> {
                tunasWords.shuffled().take(count).map { target ->
                    val distractors = tunasWords
                        .filter { it.word != target.word }
                        .shuffled()
                        .take(3)
                    val options = (listOf("${target.emoji} ${target.word}") +
                        distractors.map { "${it.emoji} ${it.word}" }).shuffled()
                    QuizQuestion(
                        world = LearningWorld.BACA,
                        tag = "Eja Suku Kata • Membaca",
                        question = "Ayo eja: ${target.syllables.joinToString(" - ")}",
                        story = "Petunjuk: ${target.clue} Ketuk kotak suku kata agar dibacakan, lalu pilih gambar yang cocok!",
                        speakText = "${target.syllables.joinToString(", ")}. ${target.word}. ${target.clue}",
                        options = options,
                        correctAnswer = "${target.emoji} ${target.word}",
                        visualAid = VisualAid.SyllableCards(
                            syllables = target.syllables,
                            word = target.word,
                            emoji = target.emoji,
                            clue = target.clue,
                            hint = "Ketuk setiap suku kata untuk mendengar suaranya!"
                        ),
                        explanation = "Suku kata ${target.syllables.joinToString(" + ")} dibaca ${target.word} (${target.emoji})."
                    )
                }
            }

            AgeTier.CERDAS -> {
                cerdasStories.shuffled().take(count).map { item ->
                    QuizQuestion(
                        world = LearningWorld.BACA,
                        tag = "Cerita Pendek • Membaca",
                        question = item.question,
                        story = item.story,
                        speakText = "${item.story} ${item.question}",
                        options = (listOf(item.answer) + item.distractors).shuffled(),
                        correctAnswer = item.answer,
                        visualAid = VisualAid.ReasoningSteps(
                            title = "Cara Nalar Membaca",
                            steps = listOf(
                                "Baca ulang kalimat kunci di dalam cerita dengan teliti.",
                                "Hubungkan kejadian dalam cerita dengan pertanyaan yang diminta.",
                                "Kesimpulan: ${item.explain}"
                            )
                        ),
                        explanation = item.explain
                    )
                }
            }

            AgeTier.JUARA -> {
                juaraStories.shuffled().take(count).map { item ->
                    QuizQuestion(
                        world = LearningWorld.BACA,
                        tag = "Penalaran Teks • Membaca",
                        question = item.question,
                        story = item.story,
                        speakText = "${item.story} ${item.question}",
                        options = (listOf(item.answer) + item.distractors).shuffled(),
                        correctAnswer = item.answer,
                        visualAid = VisualAid.ReasoningSteps(
                            title = "Strategi Analisis Bacaan",
                            steps = listOf(
                                "Temukan gagasan utama atau hubungan sebab-akibat pada paragraf.",
                                "Eliminasi jawaban yang tidak sesuai dengan isi teks.",
                                "Penalaran: ${item.explain}"
                            )
                        ),
                        explanation = item.explain
                    )
                }
            }
        }
    }

    private fun generateMathQuestion(world: LearningWorld, ageTier: AgeTier): QuizQuestion {
        val item = itemPool.random()
        val child = childNames.random()

        return when (world) {
            LearningWorld.TAMBAH -> generateAddition(ageTier, item, child)
            LearningWorld.KURANG -> generateSubtraction(ageTier, item, child)
            LearningWorld.KALI -> generateMultiplication(ageTier, item, child)
            LearningWorld.BAGI -> generateDivision(ageTier, item, child)
            LearningWorld.BACA -> generateReadingRound(ageTier, 1).first()
            LearningWorld.BAHASA -> LanguageQuestionGenerator.generateRound(com.example.model.LanguageChoice.ALL, ageTier, 1).first()
        }
    }

    private fun generateAddition(ageTier: AgeTier, item: CountItem, child: String): QuizQuestion {
        return when (ageTier) {
            AgeTier.TUNAS -> {
                val a = Random.nextInt(1, 6)
                val b = Random.nextInt(1, 6)
                val ans = a + b
                QuizQuestion(
                    world = LearningWorld.TAMBAH,
                    tag = "Hitung Gambar • Penjumlahan",
                    question = "$a + $b = ?",
                    story = "$child punya $a ${item.name}, lalu diberi lagi $b ${item.name}. Berapa semuanya?",
                    speakText = "Berapa hasil dari $a ditambah $b? Coba hitung gambar ${item.name} di layar.",
                    options = makeNumericOptions(ans, 1, 3),
                    correctAnswer = ans.toString(),
                    visualAid = VisualAid.AdditionGroups(
                        emoji = item.emoji,
                        leftCount = a,
                        rightCount = b,
                        hint = "Gabungkan $a ${item.name} dan $b ${item.name}, lalu hitung semuanya!"
                    ),
                    explanation = "$a ${item.name} ditambah $b ${item.name} semuanya menjadi $ans ${item.name}."
                )
            }

            AgeTier.CERDAS -> {
                val a = Random.nextInt(12, 46)
                val b = Random.nextInt(7, 35)
                val ans = a + b
                val aTens = (a / 10) * 10
                val aOnes = a % 10
                val bTens = (b / 10) * 10
                val bOnes = b % 10
                QuizQuestion(
                    world = LearningWorld.TAMBAH,
                    tag = "Puluhan & Satuan • Penjumlahan",
                    question = "$a + $b = ?",
                    story = "$child mengumpulkan $a ${item.name} pagi ini, lalu mendapat $b ${item.name} lagi di sore hari.",
                    speakText = "$child mengumpulkan $a ${item.name}, lalu mendapat $b lagi. Berapa jumlah semuanya?",
                    options = makeNumericOptions(ans, 10, 9),
                    correctAnswer = ans.toString(),
                    visualAid = VisualAid.ReasoningSteps(
                        title = "Cara Pecah Puluhan & Satuan",
                        steps = listOf(
                            "Jumlahkan puluhan: $aTens + $bTens = ${aTens + bTens}",
                            "Jumlahkan satuan: $aOnes + $bOnes = ${aOnes + bOnes}",
                            "Gabungkan: ${aTens + bTens} + ${aOnes + bOnes} = $ans"
                        ),
                        highlightEquation = "$a + $b = $ans"
                    ),
                    explanation = "Pisahkan puluhan (${aTens + bTens}) dan satuan (${aOnes + bOnes}), hasilnya $ans."
                )
            }

            AgeTier.JUARA -> {
                val missing = Random.nextInt(18, 65)
                val known = Random.nextInt(25, 85)
                val total = missing + known
                QuizQuestion(
                    world = LearningWorld.TAMBAH,
                    tag = "Angka Hilang • Penalaran Tambah",
                    question = "⬜ + $known = $total",
                    story = "Untuk mencapai total $total ${item.name}, berapa angka yang tepat mengisi kotak kosong?",
                    speakText = "Berapa angka yang tepat di kotak kosong agar jika ditambah $known hasilnya $total?",
                    options = makeNumericOptions(missing, 10, 12),
                    correctAnswer = missing.toString(),
                    visualAid = VisualAid.ReasoningSteps(
                        title = "Nalar Kebalikan Penjumlahan",
                        steps = listOf(
                            "Kotak kosong ditambah $known menghasilkan $total.",
                            "Balikkan operasi menjadi pengurangan: $total − $known.",
                            "Hasilnya: $total − $known = $missing."
                        ),
                        highlightEquation = "$missing + $known = $total"
                    ),
                    explanation = "Karena $missing + $known = $total, maka nilai kotak kosong adalah $total − $known = $missing."
                )
            }
        }
    }

    private fun generateSubtraction(ageTier: AgeTier, item: CountItem, child: String): QuizQuestion {
        return when (ageTier) {
            AgeTier.TUNAS -> {
                val start = Random.nextInt(4, 10)
                val take = Random.nextInt(1, start)
                val ans = start - take
                QuizQuestion(
                    world = LearningWorld.KURANG,
                    tag = "Coret Gambar • Pengurangan",
                    question = "$start − $take = ?",
                    story = "$child punya $start ${item.name}, lalu diberikan $take ${item.name} ke temannya. Berapa sisanya?",
                    speakText = "Berapa hasil dari $start dikurangi $take? Hitung ${item.name} yang belum dicoret.",
                    options = makeNumericOptions(ans, 0, 3),
                    correctAnswer = ans.toString(),
                    visualAid = VisualAid.SubtractionCrossOut(
                        emoji = item.emoji,
                        startCount = start,
                        takeCount = take,
                        hint = "Dari $start ${item.name}, dicoret $take. Hitung sisanya yang masih cerah!"
                    ),
                    explanation = "Dari $start ${item.name} diambil $take, jadi sisanya tinggal $ans ${item.name}."
                )
            }

            AgeTier.CERDAS -> {
                val start = Random.nextInt(28, 75)
                val take = Random.nextInt(8, start - 5)
                val ans = start - take
                val takeTens = (take / 10) * 10
                val takeOnes = take % 10
                val mid = start - takeTens
                QuizQuestion(
                    world = LearningWorld.KURANG,
                    tag = "Lompat Mundur • Pengurangan",
                    question = "$start − $take = ?",
                    story = "Di keranjang ada $start ${item.name}. $child membagikan $take ${item.name} kepada teman-temannya.",
                    speakText = "Ada $start ${item.name}, lalu dibagikan $take. Berapa sisanya sekarang?",
                    options = makeNumericOptions(ans, 2, 9),
                    correctAnswer = ans.toString(),
                    visualAid = VisualAid.ReasoningSteps(
                        title = "Cara Lompat Mundur",
                        steps = listOf(
                            "Kurangi puluhannya dulu: $start − $takeTens = $mid",
                            "Lalu kurangi satuannya: $mid − $takeOnes = $ans"
                        ),
                        highlightEquation = "$start − $take = $ans"
                    ),
                    explanation = "Kurangi $takeTens dulu menjadi $mid, lalu kurangi $takeOnes sehingga tersisa $ans."
                )
            }

            AgeTier.JUARA -> {
                val start = Random.nextInt(80, 150)
                val firstTake = Random.nextInt(15, 40)
                val secondTake = Random.nextInt(12, 35)
                val ans = start - firstTake - secondTake
                val totalTake = firstTake + secondTake
                QuizQuestion(
                    world = LearningWorld.KURANG,
                    tag = "Dua Langkah • Penalaran Kurang",
                    question = "$start − $firstTake − $secondTake = ?",
                    story = "Perpustakaan punya $start buku. Hari Senin dipinjam $firstTake buku dan hari Selasa dipinjam $secondTake buku. Berapa sisa buku di rak?",
                    speakText = "Ada $start buku, dipinjam $firstTake lalu dipinjam lagi $secondTake. Berapa sisanya?",
                    options = makeNumericOptions(ans, 5, 12),
                    correctAnswer = ans.toString(),
                    visualAid = VisualAid.ReasoningSteps(
                        title = "Nalar Pengurangan 2 Langkah",
                        steps = listOf(
                            "Jumlahkan semua yang dipinjam: $firstTake + $secondTake = $totalTake",
                            "Kurangkan dari jumlah awal: $start − $totalTake = $ans"
                        ),
                        highlightEquation = "$start − $totalTake = $ans"
                    ),
                    explanation = "Total dipinjam adalah $totalTake buku, sehingga sisanya $start − $totalTake = $ans buku."
                )
            }
        }
    }

    private fun generateMultiplication(ageTier: AgeTier, item: CountItem, child: String): QuizQuestion {
        return when (ageTier) {
            AgeTier.TUNAS -> {
                val groups = Random.nextInt(2, 5)
                val perGroup = Random.nextInt(2, 5)
                val ans = groups * perGroup
                val repeatedSum = List(groups) { perGroup }.joinToString(" + ")
                QuizQuestion(
                    world = LearningWorld.KALI,
                    tag = "Kelompok Sama • Perkalian",
                    question = "$groups × $perGroup = ?",
                    story = "$child menyiapkan $groups kotak, setiap kotak berisi $perGroup ${item.name}. Berapa semuanya?",
                    speakText = "$groups kali $perGroup artinya ada $groups kelompok berisi $perGroup ${item.name}. Berapa semuanya?",
                    options = makeNumericOptions(ans, 2, 4),
                    correctAnswer = ans.toString(),
                    visualAid = VisualAid.MultiplicationGroups(
                        emoji = item.emoji,
                        groups = groups,
                        perGroup = perGroup,
                        hint = "$groups × $perGroup = $repeatedSum"
                    ),
                    explanation = "Perkalian adalah penjumlahan berulang: $repeatedSum = $ans."
                )
            }

            AgeTier.CERDAS -> {
                val a = Random.nextInt(3, 10)
                val b = Random.nextInt(3, 10)
                val ans = a * b
                val repeated = List(a) { b }.joinToString(" + ")
                QuizQuestion(
                    world = LearningWorld.KALI,
                    tag = "Tabel Kali • Perkalian",
                    question = "$a × $b = ?",
                    story = "Ada $a baris kursi di kelas. Setiap baris berisi $b siswa. Berapa seluruh siswa?",
                    speakText = "Berapa hasil dari $a dikali $b?",
                    options = makeNumericOptions(ans, 6, 8),
                    correctAnswer = ans.toString(),
                    visualAid = VisualAid.ReasoningSteps(
                        title = "Nalar Penjumlahan Berulang",
                        steps = listOf(
                            "$a × $b artinya menjumlahkan angka $b sebanyak $a kali.",
                            "$repeated = $ans"
                        ),
                        highlightEquation = "$a × $b = $ans"
                    ),
                    explanation = "$a kelompok masing-masing $b menghasilkan $ans."
                )
            }

            AgeTier.JUARA -> {
                val a = Random.nextInt(12, 20)
                val b = Random.nextInt(4, 9)
                val ans = a * b
                val tens = (a / 10) * 10
                val ones = a % 10
                QuizQuestion(
                    world = LearningWorld.KALI,
                    tag = "Pecah Distributif • Perkalian",
                    question = "$a × $b = ?",
                    story = "$child membeli $b paket pensil warna. Setiap paket berisi $a batang pensil. Berapa total pensil?",
                    speakText = "Berapa hasil dari $a dikali $b? Coba pecah angka $a menjadi puluhan dan satuan.",
                    options = makeNumericOptions(ans, 20, 14),
                    correctAnswer = ans.toString(),
                    visualAid = VisualAid.ReasoningSteps(
                        title = "Trik Distributif Cepat",
                        steps = listOf(
                            "Pecah $a menjadi $tens + $ones.",
                            "Kalikan masing-masing dengan $b: ($tens × $b) + ($ones × $b)",
                            "Hasilnya: ${tens * b} + ${ones * b} = $ans"
                        ),
                        highlightEquation = "$a × $b = $ans"
                    ),
                    explanation = "Pecah $a = $tens + $ones, maka (${tens * b}) + (${ones * b}) = $ans."
                )
            }
        }
    }

    private fun generateDivision(ageTier: AgeTier, item: CountItem, child: String): QuizQuestion {
        return when (ageTier) {
            AgeTier.TUNAS -> {
                val plates = Random.nextInt(2, 5)
                val perPlate = Random.nextInt(1, 5)
                val total = plates * perPlate
                QuizQuestion(
                    world = LearningWorld.BAGI,
                    tag = "Berbagi Rata • Pembagian",
                    question = "$total ÷ $plates = ?",
                    story = "$child punya $total ${item.name} dan membaginya sama rata ke $plates piring. Berapa isi tiap piring?",
                    speakText = "$total dibagi $plates sama rata. Berapa isi setiap piring?",
                    options = makeNumericOptions(perPlate, 1, 3),
                    correctAnswer = perPlate.toString(),
                    visualAid = VisualAid.DivisionPlates(
                        emoji = item.emoji,
                        total = total,
                        plates = plates,
                        perPlate = perPlate,
                        hint = "Bagikan $total ${item.name} ke $plates piring sampai sama banyak!"
                    ),
                    explanation = "Jika $total ${item.name} dibagi sama rata ke $plates piring, setiap piring mendapat $perPlate ${item.name}."
                )
            }

            AgeTier.CERDAS -> {
                val divisor = Random.nextInt(3, 9)
                val quotient = Random.nextInt(3, 10)
                val total = divisor * quotient
                QuizQuestion(
                    world = LearningWorld.BAGI,
                    tag = "Kebalikan Kali • Pembagian",
                    question = "$total ÷ $divisor = ?",
                    story = "$total ${item.name} dimasukkan sama banyak ke dalam $divisor kantong. Berapa isi tiap kantong?",
                    speakText = "Berapa hasil dari $total dibagi $divisor?",
                    options = makeNumericOptions(quotient, 1, 4),
                    correctAnswer = quotient.toString(),
                    visualAid = VisualAid.ReasoningSteps(
                        title = "Trik Kebalikan Perkalian",
                        steps = listOf(
                            "Pikirkan perkaliannya: $divisor × ⬜ = $total",
                            "Karena $divisor × $quotient = $total, maka jawabannya $quotient."
                        ),
                        highlightEquation = "$total ÷ $divisor = $quotient"
                    ),
                    explanation = "Pembagian adalah kebalikan perkalian: $divisor × $quotient = $total, jadi $total ÷ $divisor = $quotient."
                )
            }

            AgeTier.JUARA -> {
                val divisor = Random.nextInt(4, 10)
                val quotient = Random.nextInt(11, 19)
                val total = divisor * quotient
                val tenPart = 10 * divisor
                val remPart = total - tenPart
                val remQuot = remPart / divisor
                QuizQuestion(
                    world = LearningWorld.BAGI,
                    tag = "Pembagian Besar • Penalaran Bagi",
                    question = "$total ÷ $divisor = ?",
                    story = "Sebanyak $total buku cerita dibagikan sama rata ke $divisor kelas. Berapa buku yang diterima tiap kelas?",
                    speakText = "Berapa hasil dari $total dibagi $divisor?",
                    options = makeNumericOptions(quotient, 5, 6),
                    correctAnswer = quotient.toString(),
                    visualAid = VisualAid.ReasoningSteps(
                        title = "Pecah Pembagian Besar",
                        steps = listOf(
                            "Pecah $total menjadi $tenPart + $remPart.",
                            "$tenPart ÷ $divisor = 10, dan $remPart ÷ $divisor = $remQuot.",
                            "Jumlahkan: 10 + $remQuot = $quotient."
                        ),
                        highlightEquation = "$total ÷ $divisor = $quotient"
                    ),
                    explanation = "Pecah $total = $tenPart + $remPart, lalu bagi masing-masing dengan $divisor: 10 + $remQuot = $quotient."
                )
            }
        }
    }

    fun generateArcadePrompt(filter: ArcadeFilter, ageTier: AgeTier): ArcadePrompt {
        val chosenWorld = filter.world ?: LearningWorld.entries.random()
        if (chosenWorld == LearningWorld.BAHASA) {
            return LanguageQuestionGenerator.generateArcadePrompt(ageTier)
        }
        if (chosenWorld == LearningWorld.BACA) {
            val target = tunasWords.random()
            val distractors = tunasWords.filter { it.word != target.word }.shuffled().take(3)
            return if (ageTier == AgeTier.TUNAS) {
                ArcadePrompt(
                    promptText = "Cari kata: ${target.syllables.joinToString("-")}",
                    speakText = "Pecahkan balon ${target.word}",
                    correctLabel = "${target.emoji} ${target.word}",
                    distractors = distractors.map { "${it.emoji} ${it.word}" },
                    world = LearningWorld.BACA
                )
            } else {
                ArcadePrompt(
                    promptText = "${target.emoji} ${target.clue}",
                    speakText = "Cari kata yang tepat: ${target.clue}",
                    correctLabel = target.word,
                    distractors = distractors.map { it.word },
                    world = LearningWorld.BACA
                )
            }
        }

        val (expr, speak, ans, spread) = when (chosenWorld) {
            LearningWorld.TAMBAH -> {
                val max = when (ageTier) {
                    AgeTier.TUNAS -> 6
                    AgeTier.CERDAS -> 25
                    AgeTier.JUARA -> 50
                }
                val a = Random.nextInt(1, max)
                val b = Random.nextInt(1, max)
                Quad("$a + $b = ?", "$a ditambah $b", a + b, if (ageTier == AgeTier.TUNAS) 3 else 7)
            }

            LearningWorld.KURANG -> {
                val max = when (ageTier) {
                    AgeTier.TUNAS -> 10
                    AgeTier.CERDAS -> 35
                    AgeTier.JUARA -> 80
                }
                val a = Random.nextInt(3, max)
                val b = Random.nextInt(1, a)
                Quad("$a − $b = ?", "$a dikurangi $b", a - b, if (ageTier == AgeTier.TUNAS) 3 else 7)
            }

            LearningWorld.KALI -> {
                val max = when (ageTier) {
                    AgeTier.TUNAS -> 5
                    AgeTier.CERDAS -> 9
                    AgeTier.JUARA -> 13
                }
                val a = Random.nextInt(2, max)
                val b = Random.nextInt(2, max)
                Quad("$a × $b = ?", "$a dikali $b", a * b, 6)
            }

            LearningWorld.BAGI -> {
                val maxDiv = when (ageTier) {
                    AgeTier.TUNAS -> 4
                    AgeTier.CERDAS -> 8
                    AgeTier.JUARA -> 10
                }
                val d = Random.nextInt(2, maxDiv + 1)
                val q = Random.nextInt(2, if (ageTier == AgeTier.TUNAS) 5 else 11)
                val total = d * q
                Quad("$total ÷ $d = ?", "$total dibagi $d", q, 4)
            }

            LearningWorld.BACA, LearningWorld.BAHASA -> Quad("1 + 1 = ?", "1 ditambah 1", 2, 2)
        }

        val opts = makeNumericOptions(ans, 0, spread)
        val correctStr = ans.toString()
        return ArcadePrompt(
            promptText = expr,
            speakText = "Berapa $speak?",
            correctLabel = correctStr,
            distractors = opts.filter { it != correctStr },
            world = chosenWorld
        )
    }

    private data class Quad(val expr: String, val speak: String, val ans: Int, val spread: Int)

    private fun makeNumericOptions(answer: Int, minVal: Int, spread: Int): List<String> {
        val set = linkedSetOf(answer)
        var guard = 0
        while (set.size < 4 && guard < 80) {
            guard++
            val delta = Random.nextInt(1, spread + 1) * if (Random.nextBoolean()) 1 else -1
            val candidate = answer + delta
            if (candidate >= minVal && candidate != answer) {
                set.add(candidate)
            }
        }
        var fallback = answer + 1
        while (set.size < 4) {
            set.add(fallback++)
        }
        return set.map { it.toString() }.shuffled()
    }
}
