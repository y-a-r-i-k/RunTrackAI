package com.runtrack.app.i18n

import com.runtrack.domain.goal.GoalPeriod
import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.WorkoutType
import com.runtrack.domain.statistics.Change
import com.runtrack.domain.statistics.StatisticsPeriod
import com.runtrack.domain.template.StepUnit
import com.runtrack.domain.template.TemplateCategory
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.i18n.Language

internal class IndonesianStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.INDONESIAN
    override val community = IndonesianCommunityStrings
    override val leaderboard = IndonesianLeaderboardStrings
    override val analysis = IndonesianAnalysisStrings
    override val profile = IndonesianProfileStrings

    override val languageLabel = "Bahasa"
    override val refresh = "Muat ulang"
    override val back = "Kembali"
    override val cancel = "Batal"
    override val save = "Simpan"
    override val edit = "Ubah"
    override val delete = "Hapus"
    override val signOut = "Keluar"
    override val ok = "Mengerti"

    override val signUpTitle = "Daftar"
    override val signInTitle = "Masuk"
    override val email = "Email"
    override val password = "Kata sandi"
    override fun passwordHint(min: Int) = "Minimal $min karakter"
    override val createAccount = "Buat akun"
    override val signIn = "Masuk"
    override val haveAccount = "Sudah punya akun? Masuk"
    override val noAccount = "Belum punya akun? Daftar"
    override val signOutFailed = "Gagal keluar"
    override val stillSignedIn = "Anda masih masuk di akun, coba lagi."

    override val diary = "Catatan"
    override val statistics = "Statistik"
    override val workouts = "Latihan"
    override val routes = "Rute"
    override val settings = "Pengaturan"

    override val theme = "Tema"
    override val themeSystem = "Ikuti sistem"
    override val themeLight = "Terang"
    override val themeDark = "Gelap"
    override val mainColor = "Warna utama"
    override val mainColorHint = "Warna lain akan menyesuaikan."
    override val anyHue = "Rona apa pun"
    override val account = "Akun"
    override val unitLabel = "Satuan jarak"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Kilometer"
        DistanceUnit.MILES -> "Mil"
    }

    override val howWasRun = "Bagaimana larinya?"
    override fun phrasePlaceholder(run: String, series: String) = "$run atau $series"
    override val parse = "Baca"
    override val uploadGpx = "Unggah GPX / FIT"
    override val recordWorkout = "Catat latihan"
    override val inWords = "Ceritakan dengan kata-kata"
    override val fromFile = "Atau unggah file"
    override val gpxHint = "File GPX / FIT dari jam tangan atau aplikasi lari, maksimal 10 MB. Semuanya bisa diperiksa sebelum disimpan."
    override val fromPhone = "Atau ambil dari ponsel"
    override fun healthHint(days: Int) = "Lari $days hari terakhir dari jam tangan dan aplikasi yang membagikan data ke Health Connect. Kamu memilih mana yang ditambahkan."
    override val showRuns = "Tampilkan lari"
    override fun noNewRuns(days: Int) = "Tidak ada lari baru dalam $days hari terakhir. Pastikan aplikasi larimu membagikan data ke Health Connect."
    override val similarInDiary = "Yang serupa sudah ada di catatan"
    override fun skippedRuns(count: Int) = "Catatan dilewati: $count. Tidak ada jarak atau datanya tidak masuk akal."
    override fun addSelected(count: Int) = "Tambahkan ke catatan: $count"
    override val changeLaterHint = "Semua disimpan sebagai lari ringan. Jenis dan perasaan bisa diubah di catatan."
    override val healthNoAccess = "Tidak ada akses ke data lari. Izinkan RunTrack AI membaca olahraga dan jarak di Health Connect."
    override val healthNotInstalled = "Health Connect belum terpasang atau versinya lama. Pasang dari Google Play."
    override val healthReadFailed = "Data Health Connect tidak bisa dibaca. Coba lagi."
    override val openHealthConnect = "Buka Health Connect"
    override val healthPrivacyTitle = "Mengapa akses Health Connect diperlukan"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI hanya membaca latihan dan jaraknya dari $days hari terakhir, dan hanya saat kamu mengetuk “Tampilkan lari”. Hanya lari yang kamu tambahkan ke catatan yang dikirim ke server: tanggal, jarak, dan waktu. Aplikasi tidak menulis apa pun ke Health Connect. Akses bisa dicabut kapan saja di pengaturan Health Connect."
    override val noWorkouts = "Belum ada latihan. Catat yang pertama!"
    override val editWorkout = "Ubah latihan"
    override val checkDraft = "Periksa apakah semuanya benar"
    override val distance = "Jarak"
    override val time = "Waktu"
    override val date = "Tanggal"
    override val feeling = "Perasaan"
    override val deleteWorkoutQuestion = "Hapus latihan ini?"
    override val workoutCannotBeRestored = "Latihan ini tidak bisa dikembalikan."
    override fun forExample(value: String) = "Contoh: $value"

    override fun planResult(title: String) = "Hasil untuk rencana: $title"
    override val planHint =
        "Untuk melihat di mana pace menurun, tulis waktu setiap pengulangan dipisahkan koma. Jika istirahat tidak disebutkan, kami ambil dari rencana."
    override val recordWithoutPlan = "Catat tanpa rencana"

    override val kilometers = "km"
    override val miles = "mi"
    override val meters = "m"
    override val minutes = "mnt"
    override val hours = "jam"

    override fun distanceInTime(distance: String, time: String) = "$distance dalam $time"
    override fun seriesInTime(series: String, time: String) = "$series dalam $time"
    override fun rest(time: String) = "istirahat $time"
    override fun times(count: Int) = "$count kali"
    override fun total(time: String) = "total $time"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Ringan"
        WorkoutType.LONG -> "Lari jauh"
        WorkoutType.INTERVALS -> "Interval"
        WorkoutType.TEMPO -> "Tempo"
        WorkoutType.RACE -> "Lomba"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Sangat berat"
        2 -> "Berat"
        3 -> "Biasa"
        4 -> "Ringan"
        else -> "Sangat ringan"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Untuk semua"
        TemplateLevel.BEGINNER -> "Pemula"
        TemplateLevel.INTERMEDIATE -> "Menengah"
        TemplateLevel.ADVANCED -> "Mahir"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Pemanasan"
        TemplateCategory.COOL_DOWN -> "Pendinginan"
        TemplateCategory.RUN_WALK -> "Lari dan jalan"
        TemplateCategory.EASY_RUN -> "Lari ringan"
        TemplateCategory.INTERVALS -> "Interval"
        TemplateCategory.TEMPO -> "Tempo"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Waktu"
        StepUnit.METERS -> "Jarak"
        StepUnit.TIMES -> "Jumlah gerakan"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Menit:detik"
        StepUnit.METERS -> "Meter"
        StepUnit.TIMES -> "Berapa kali"
    }

    override val allLevels = "Semua"
    override val createTemplate = "Buat templat"
    override val myTemplates = "Milik saya"
    override val readyTemplates = "Siap pakai"
    override val deleteTemplateQuestion = "Hapus templat ini?"
    override val templateCannotBeRestored = "Templat ini tidak bisa dikembalikan."
    override val recordResult = "Catat hasil"
    override val duplicate = "Duplikat"
    override val copyToMine = "Salin ke milik saya"

    override val weekPlan = "Rencana mingguan"
    override val templates = "Templat"
    override val weekdays = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    override val today = "hari ini"
    override val thisWeek = "Minggu ini"
    override val previousWeek = "Minggu sebelumnya"
    override val nextWeek = "Minggu berikutnya"
    override val emptyWeekHint =
        "Belum ada rencana untuk minggu ini. Ketuk “+” di samping hari yang diinginkan, lalu pilih latihan."
    override val chooseWorkout = "Pilih latihan"
    override val done = "Selesai"
    override val moveTo = "Pindahkan ke"
    override val removeFromPlan = "Hapus dari rencana"

    override val newTemplate = "Templat baru"
    override val editTemplate = "Ubah templat"
    override val leaveQuestion = "Keluar tanpa menyimpan?"
    override val leaveWarning = "Yang sudah diisi akan hilang."
    override val leave = "Keluar"
    override val addStep = "Tambah langkah"
    override val templateTitle = "Judul"
    override val templateDescription = "Deskripsi, bila perlu"
    override val categoryLabel = "Jenis"
    override val levelLabel = "Tingkat"
    override fun step(number: Int) = "Langkah $number"
    override val whatToDo = "Yang dilakukan"
    override val whatToDoExample = "Lari ringan"
    override val repsLabel = "Pengulangan"
    override val restBetweenReps = "Istirahat antar pengulangan, mnt:dtk"
    override val hintLabel = "Petunjuk, bila perlu"
    override val moveUp = "Naik"
    override val moveDown = "Turun"
    override val removeStep = "Hapus langkah"

    override fun plan(title: String) = "Rencana: $title"
    override fun beyondPlan(series: String) = "Di luar rencana: $series"
    override fun byPlan(series: String) = "Direncanakan: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: $done dari $planned selesai"
    override fun averageRep(time: String, pace: String) = "Rata-rata $time, pace $pace"
    override fun paceHeld(usual: String) =
        "Pace tidak menurun: semua pengulangan dekat dengan waktu biasa $usual atau lebih cepat"
    override fun paceDropped(reps: List<Int>, usual: String) =
        "Pace menurun: pengulangan ${reps.joinToString()}. Waktu biasa $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 minggu"
        StatisticsPeriod.QUARTER -> "12 minggu"
        StatisticsPeriod.HALF_YEAR -> "26 minggu"
    }

    override val totals = "Ringkasan"
    override val thenAndNow = "Dulu dan sekarang"
    override val byWeeks = "Per minggu"
    override val noWorkoutsInPeriod =
        "Tidak ada latihan pada periode ini. Catat lari di catatan, lalu grafik akan muncul di sini."
    override val volume = "Volume"
    override val averagePace = "Pace rata-rata"
    override val pace = "Pace"
    override val week = "Minggu"
    override val showCalculation = "Tampilkan perhitungan"
    override val tapNumberHint = "Ketuk angka bergaris bawah untuk melihat rumus dan latihan yang membentuknya."
    override val volumeByWeek get() = "Volume mingguan, $distanceUnit"
    override val paceByWeek get() = "Pace, $paceUnit (lebih tinggi lebih cepat)"
    override val noData = "tidak ada data"

    override val nothingToCompareYet = "belum ada pembanding"
    override fun volumeMore(percent: Int) = "$percent% lebih banyak dari sebelumnya"
    override fun volumeLess(percent: Int) = "$percent% lebih sedikit dari sebelumnya"
    override val volumeSame = "sama seperti sebelumnya"
    override fun paceFaster(difference: String) = "$difference lebih cepat dari sebelumnya"
    override fun paceSlower(difference: String) = "$difference lebih lambat dari sebelumnya"
    override val paceSame = "sama seperti sebelumnya"

    override val comparisonRules =
        "Kami membandingkan yang pertama dan yang terakhir sepanjang waktu. Lari yang sama: jenis sama, jarak berbeda paling banyak 5%. Interval yang sama: pengulangan, panjang, dan istirahat sama; waktu dan pace dihitung tanpa istirahat. Cuaca, medan, dan kelelahan juga berpengaruh."
    override val nothingRepeated =
        "Belum ada yang bisa dibandingkan. Ulangi lari dengan jarak yang sama atau interval yang sama di hari lain, dan perubahannya akan terlihat di sini."
    override val earlier = "Dulu"
    override val between = "Di antaranya"
    override val now = "Sekarang"
    override val addFeelingHint = "Isi perasaan di kedua latihan untuk melihat apakah menjadi lebih ringan."
    override val collapse = "Ciutkan"
    override fun showAll(count: Int) = "Tampilkan semua: $count"
    override val paceUnchanged = "Pace sama"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "per kilometer"
        DistanceUnit.MILES -> "per mil"
    }
    override fun paceFasterPerUnit(difference: String) = "Pace $difference $perUnit lebih cepat"
    override fun paceSlowerPerUnit(difference: String) = "Pace $difference $perUnit lebih lambat"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Lebih cepat dan lebih ringan"
            Change.SAME -> "Lebih ringan pada pace yang sama"
            Change.WORSE -> "Lebih ringan tetapi lebih lambat"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Lebih cepat dengan perasaan yang sama"
            Change.SAME -> "Tidak ada perubahan"
            Change.WORSE -> "Lebih lambat dengan perasaan yang sama"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Lebih cepat tetapi lebih berat"
            Change.SAME -> "Lebih berat pada pace yang sama"
            Change.WORSE -> "Kali ini lebih lambat dan lebih berat"
        }
        null -> when (speed) {
            Change.BETTER -> "Lebih cepat"
            Change.SAME -> "Pace hampir tidak berubah"
            Change.WORSE -> "Kali ini lebih lambat"
        }
    }

    override val goalsAndRecords = "Target dan rekor"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Target mingguan"
        GoalPeriod.MONTH -> "Target bulanan"
    }
    override val setGoal = "Tetapkan target"
    override val removeGoal = "Hapus target"
    override fun doneOf(done: String, target: String) = "$done dari $target"
    override fun goalLeft(distance: String) = "sisa $distance"
    override val goalReached = "Target tercapai"
    override fun goalLimits(min: Int, max: Int) = "Dari $min sampai $max $distanceUnit"
    override val personalRecords = "Rekor pribadi"
    override val longestRun = "Lari terjauh"
    override val bestWeek = "Minggu terbaik"
    override val bestMonth = "Bulan terbaik"
    override val noRecords = "Rekormu akan muncul di sini setelah lari pertama."
    override val recordRules =
        "Waktu terbaik diambil dari lari dengan jarak hampir sama (paling banyak 1% lebih pendek atau 5% lebih jauh) dan dari repetisi tunggal. Interval yang dicatat tanpa repetisi tidak dihitung karena waktunya termasuk istirahat."

    override val whereFrom = "Dari mana angka ini"
    override val after = "Sekarang"
    override val before = "Sebelumnya"
    override val notInPace = "Tidak dihitung dalam pace"
    override val notInPaceReason =
        "Waktunya termasuk istirahat, sehingga pace rata-rata akan tampak lebih lambat dari sebenarnya."
    override val volumeChange = "Perubahan volume"
    override val paceChange = "Perubahan pace"
    override fun sumOfDistances(total: String) = "Jumlah jarak semua latihan di bawah = $total"
    override fun sumOfTimes(total: String) = "Jumlah waktu semua latihan di bawah = $total"
    override val timeByDistance = "Waktu ÷ jarak"
    override val percentFormula = "(sekarang − sebelumnya) ÷ sebelumnya × 100%"
    override val differenceFormula = "Sekarang − sebelumnya"
    override fun roundedInStatistics(value: String) = "Di statistik dibulatkan menjadi $value."
    override fun roundedToMinutes(value: String) = "Di statistik dibulatkan ke menit: $value."
    override val paceIsNotAveraged get() =
        "Kami menjumlahkan waktu dan jarak, bukan pace: jika tidak, 1 $distanceUnit akan memengaruhi rata-rata sama besar dengan 30 $distanceUnit."
    override val secondsDropped = "Pecahan detik diabaikan."
    override val milesRounded =
        "Mil dihitung dari meter dan dibulatkan, jadi angka terakhir bisa sedikit berbeda."
    override val percentsRounded = "Persentase dibulatkan ke bilangan bulat."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Tanda minus berarti lebih cepat: satu kilometer butuh waktu lebih sedikit."
        DistanceUnit.MILES -> "Tanda minus berarti lebih cepat: satu mil butuh waktu lebih sedikit."
    }
    override val samePeriodLength = "Kedua periode sama panjang dan berakhir pada hari yang sama dalam minggu."

    override val startAddress = "Alamat atau tempat mulai"
    override val startHint = "Atau ketuk peta"
    override val startPoint = "Mulai"
    override val pointOnMap = "titik di peta"
    override val findPlace = "Cari"
    override val fewerHills = "Lebih sedikit tanjakan"
    override val withoutStairs = "Tanpa tangga"
    override val buildRoute = "Buat rute"
    override val anotherRoute = "Pilihan lain"
    override val climb = "Tanjakan"
    override val routeHint = "Rute berbentuk putaran: mulai dan selesai di titik yang sama. Jaraknya bisa sedikit berbeda. Alamat dan titik mulai dikirim ke OpenRouteService."
    override val zoomIn = "Perbesar"
    override val zoomOut = "Perkecil"

    override val invalidEmail = "Periksa alamat email"
    override fun passwordTooShort(min: Int) = "Kata sandi minimal $min karakter"
    override fun passwordTooLong(max: Int) = "Kata sandi maksimal $max karakter"
    override val passwordBlank = "Kata sandi tidak boleh hanya berisi spasi"
    override val emailTaken = "Email ini sudah terdaftar. Coba masuk"
    override val wrongCredentials = "Email atau kata sandi salah"
    override val sessionExpired = "Sesi Anda sudah berakhir. Masuk lagi"

    override val noConnection = "Tidak bisa terhubung ke server"
    override val tooManyAttempts = "Terlalu banyak percobaan. Tunggu satu menit"
    override val invalidRequest = "Server tidak menerima permintaan"
    override val requestTooLarge = "Permintaan terlalu besar"
    override val unsupportedContent = "Jenis data tidak didukung"
    override val internalError = "Kesalahan internal server"
    override fun serverStatus(status: Int) = "Server menjawab dengan kesalahan $status"

    override val phraseNotUnderstood = "Kalimat tidak dipahami"
    override val phraseTooLong = "Kalimat terlalu panjang"
    override fun unknownNumber(number: String) = "Angka tidak dipahami: $number"
    override val numbersTooBig = "Angkanya terlalu besar. Periksa jarak dan waktu"
    override val restNotInTime = "Tulis istirahat sebagai waktu, bukan jarak"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "Ada $reps pengulangan tetapi $times waktu. Tulis waktu tiap pengulangan atau satu untuk semua"
    override val implausiblePace = "Pace tampak tidak masuk akal. Periksa jarak dan waktu"
    override val timeAndPaceDiffer = "Waktu dan pace tidak cocok. Sisakan salah satu"
    override val aiNotUnderstood = "AI tidak bisa membaca latihan ini. Tulis pengulangan dan waktunya"
    override val aiUnavailable = "Layanan AI sedang tidak tersedia"

    override val planDistanceNeeded = "Rencana berisi pengulangan dengan panjang berbeda, sebutkan panjangnya"
    override val planTimeNeeded = "Tambahkan waktu pengulangan"
    override val planSeriesNeeded = "Tidak ada pengulangan dalam kalimat"

    override val workoutExists = "Latihan dengan id ini sudah ada"
    override val workoutNotFound = "Latihan ini tidak ada"
    override val templateExists = "Templat dengan id ini sudah ada"
    override val templateNotFound = "Templat tidak ditemukan"
    override val templateIdMismatch = "Id pada alamat tidak cocok dengan templat"
    override fun tooManyTemplates(max: Int) = "Anda bisa memiliki paling banyak $max templat sendiri"
    override fun tooManyPlanned(max: Int) = "Anda bisa merencanakan paling banyak $max latihan per hari"
    override val templateTitleNeeded = "Isi judul templat"

    override val stepTitleNeeded = "isi judul"
    override fun stepDuration(max: String) = "tulis waktu seperti 1:30 atau 5, paling banyak $max"
    override fun stepDistance(max: Int) = "jarak dari 1 sampai $max meter"
    override fun stepCount(max: Int) = "jumlah gerakan dari 1 sampai $max"
    override fun stepReps(max: Int) = "pengulangan dari 1 sampai $max"
    override fun stepRest(max: String) = "tulis istirahat seperti 1:30 atau 2, paling banyak $max"

    override val routesNotConfigured = "Rute belum terhubung: kunci OpenRouteService belum ada di server"
    override val routesUnavailable = "Layanan rute sedang tidak tersedia"
    override val routesLimitReached = "Layanan rute menerima terlalu banyak permintaan. Coba lagi nanti"
    override val routeNotFound = "Rute tidak bisa dibuat dari sini. Pilih titik yang lebih dekat ke jalan atau jarak lain"
    override val placeNotFound = "Tempat tidak ditemukan. Tulis alamat yang lebih lengkap"

    override fun onlyFormats(formats: String) = "Hanya berkas $formats yang bisa diunggah"
    override val importOff = "Impor berkas dimatikan"
    override val fileTooLarge = "Berkas lebih besar dari 10 MB"
    override val fileUnreadable = "Berkas tidak bisa dibaca"
    override val notGpx = "Ini bukan berkas GPX atau berkasnya rusak"
    override val notFit = "Ini bukan berkas FIT atau berkasnya rusak"
    override val notRunning = "Jam merekam olahraga lain. Hanya lari yang bisa diimpor"
    override val gpxSeveralTracks = "Berkas berisi beberapa latihan. Unggah satu per satu"
    override val gpxNoTime = "Berkas tidak berisi waktu. Tampaknya ini rute, bukan rekaman lari"
    override val gpxWrongTime = "Berkas berisi waktu yang salah"
    override val gpxWrongPosition = "Berkas berisi koordinat yang salah"
    override val gpxNoRun = "Tidak ada rekaman lari dalam berkas"
    override val gpxTimeDisorder = "Urutan waktu titik kacau"
    override val gpxWrongDate = "Tanggal lari dalam berkas salah"
    override val gpxTooLong = "Rekaman lebih dari dua hari"
    override val gpxNoMovement = "Tidak ada pergerakan dalam berkas"
    override fun gpxTooFar(limit: String) = "Jarak lebih dari $limit"
    override val gpxTooFast = "Terlalu cepat untuk lari. Pastikan berkas berisi lari"

    override val typeLabel = "Jenis"
    override val segmentsLabel = "Interval"
    override val planLabel = "Rencana"
    override val exportDiary = "Unduh catatan sebagai CSV"
    override val downloadReport = "Unduh laporan"
    override val reportTitle = "Laporan latihan"
    override val reportPrintHint = "Untuk mendapatkan PDF, buka Cetak di browser lalu pilih simpan sebagai PDF."
    override val fileNotSaved = "File tidak tersimpan"
    override val tryAgain = "Silakan coba lagi."
}
