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

internal class TurkishStrings(override val unit: DistanceUnit) : Strings {
    override val language = Language.TURKISH
    override val community = TurkishCommunityStrings
    override val leaderboard = TurkishLeaderboardStrings
    override val analysis = TurkishAnalysisStrings
    override val profile = TurkishProfileStrings

    override val languageLabel = "Dil"
    override val refresh = "Yenile"
    override val back = "Geri"
    override val cancel = "İptal"
    override val save = "Kaydet"
    override val edit = "Düzenle"
    override val delete = "Sil"
    override val signOut = "Çıkış yap"
    override val ok = "Tamam"

    override val signUpTitle = "Kayıt"
    override val signInTitle = "Giriş"
    override val email = "E-posta"
    override val password = "Şifre"
    override fun passwordHint(min: Int) = "En az $min karakter"
    override val createAccount = "Hesap oluştur"
    override val signIn = "Giriş yap"
    override val haveAccount = "Hesabınız var mı? Giriş yapın"
    override val noAccount = "Hesabınız yok mu? Kaydolun"
    override val signOutFailed = "Çıkış yapılamadı"
    override val stillSignedIn = "Hâlâ hesabınızdasınız, tekrar deneyin."

    override val diary = "Günlük"
    override val statistics = "İstatistik"
    override val workouts = "Antrenmanlar"
    override val routes = "Rotalar"
    override val settings = "Ayarlar"

    override val theme = "Tema"
    override val themeSystem = "Sistemle aynı"
    override val themeLight = "Açık"
    override val themeDark = "Koyu"
    override val mainColor = "Ana renk"
    override val mainColorHint = "Diğer renkler ona uyum sağlar."
    override val anyHue = "Herhangi bir ton"
    override val account = "Hesap"
    override val unitLabel = "Mesafe birimi"
    override fun unitTitle(unit: DistanceUnit) = when (unit) {
        DistanceUnit.KILOMETERS -> "Kilometre"
        DistanceUnit.MILES -> "Mil"
    }

    override val howWasRun = "Koşu nasıldı?"
    override fun phrasePlaceholder(run: String, series: String) = "$run veya $series"
    override val parse = "Çözümle"
    override val uploadGpx = "GPX / FIT yükle"
    override val recordWorkout = "Antrenman kaydet"
    override val inWords = "Kendi sözlerinle anlat"
    override val fromFile = "Ya da dosya yükle"
    override val gpxHint = "Koşu saatinden veya uygulamadan alınmış, en fazla 10 MB GPX / FIT dosyası. Kaydetmeden önce her şeyi kontrol edebilirsin."
    override val fromPhone = "Ya da telefondan al"
    override fun healthHint(days: Int) = "Health Connect ile veri paylaşan saat ve uygulamalardan son $days günün koşuları. Hangilerinin ekleneceğini sen seçersin."
    override val showRuns = "Koşuları göster"
    override fun noNewRuns(days: Int) = "Son $days günde yeni koşu yok. Koşu uygulamanın Health Connect ile veri paylaştığını kontrol et."
    override val similarInDiary = "Benzeri zaten günlükte var"
    override fun skippedRuns(count: Int) = "Atlanan kayıt: $count. Mesafe yok ya da veriler inandırıcı değil."
    override fun addSelected(count: Int) = "Günlüğe ekle: $count"
    override val changeLaterHint = "Hepsi hafif koşu olarak kaydedilir. Türü ve hissi günlükte değiştirebilirsin."
    override val healthNoAccess = "Koşularına erişim yok. Health Connect’te RunTrack AI’ın egzersiz ve mesafeyi okumasına izin ver."
    override val healthNotInstalled = "Health Connect yüklü değil ya da eski. Google Play’den yükle."
    override val healthReadFailed = "Health Connect verileri okunamadı. Tekrar dene."
    override val openHealthConnect = "Health Connect’i aç"
    override val healthPrivacyTitle = "Health Connect erişimi neden gerekli"
    override fun healthPrivacy(days: Int) =
        "RunTrack AI yalnızca son $days günün antrenmanlarını ve mesafelerini, yalnızca “Koşuları göster”e dokunduğunda okur. Sunucuya yalnızca günlüğe eklediğin koşular gönderilir: tarih, mesafe ve süre. Uygulama Health Connect’e hiçbir şey yazmaz. Erişimi istediğin zaman Health Connect ayarlarından kaldırabilirsin."
    override val noWorkouts = "Henüz antrenman yok. İlkini kaydedin!"
    override val editWorkout = "Antrenmanı düzenle"
    override val checkDraft = "Her şeyin doğru olduğunu kontrol edin"
    override val distance = "Mesafe"
    override val time = "Süre"
    override val date = "Tarih"
    override val feeling = "Nasıl hissettiniz"
    override val deleteWorkoutQuestion = "Bu antrenman silinsin mi?"
    override val workoutCannotBeRestored = "Geri getirilemez."
    override fun forExample(value: String) = "Örneğin: $value"

    override fun planResult(title: String) = "Plan sonucu: $title"
    override val planHint =
        "Temponun nerede düştüğünü görmek için her tekrarın süresini virgülle ayırarak yazın. Dinlenmeyi yazmazsanız plandan alırız."
    override val recordWithoutPlan = "Plansız kaydet"

    override val kilometers = "km"
    override val miles = "mil"
    override val meters = "m"
    override val minutes = "dk"
    override val hours = "sa"

    override fun distanceInTime(distance: String, time: String) = "$distance, süre $time"
    override fun seriesInTime(series: String, time: String) = "$series, süre $time"
    override fun rest(time: String) = "dinlenme $time"
    override fun times(count: Int) = "$count kez"
    override fun total(time: String) = "toplam $time"

    override fun workoutType(type: WorkoutType) = when (type) {
        WorkoutType.EASY -> "Hafif"
        WorkoutType.LONG -> "Uzun"
        WorkoutType.INTERVALS -> "İnterval"
        WorkoutType.TEMPO -> "Tempo"
        WorkoutType.RACE -> "Yarış"
    }

    override fun feelingTitle(feeling: Int) = when (feeling) {
        1 -> "Çok zor"
        2 -> "Zor"
        3 -> "Normal"
        4 -> "Kolay"
        else -> "Çok kolay"
    }

    override fun level(level: TemplateLevel) = when (level) {
        TemplateLevel.ANY -> "Herkes için"
        TemplateLevel.BEGINNER -> "Başlangıç"
        TemplateLevel.INTERMEDIATE -> "Orta"
        TemplateLevel.ADVANCED -> "İleri"
    }

    override fun category(category: TemplateCategory) = when (category) {
        TemplateCategory.WARM_UP -> "Isınma"
        TemplateCategory.COOL_DOWN -> "Soğuma"
        TemplateCategory.RUN_WALK -> "Koşu ve yürüyüş"
        TemplateCategory.EASY_RUN -> "Hafif koşu"
        TemplateCategory.INTERVALS -> "İnterval"
        TemplateCategory.TEMPO -> "Tempo"
    }

    override fun stepUnit(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Süre"
        StepUnit.METERS -> "Mesafe"
        StepUnit.TIMES -> "Hareket sayısı"
    }

    override fun stepAmount(unit: StepUnit) = when (unit) {
        StepUnit.SECONDS -> "Dakika:saniye"
        StepUnit.METERS -> "Metre"
        StepUnit.TIMES -> "Kaç kez"
    }

    override val allLevels = "Tümü"
    override val createTemplate = "Şablon oluştur"
    override val myTemplates = "Benimkiler"
    override val readyTemplates = "Hazır"
    override val deleteTemplateQuestion = "Bu şablon silinsin mi?"
    override val templateCannotBeRestored = "Geri getirilemez."
    override val recordResult = "Sonucu kaydet"
    override val duplicate = "Çoğalt"
    override val copyToMine = "Benimkilere kopyala"

    override val weekPlan = "Haftalık plan"
    override val templates = "Şablonlar"
    override val weekdays = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
    override val today = "bugün"
    override val thisWeek = "Bu hafta"
    override val previousWeek = "Önceki hafta"
    override val nextWeek = "Sonraki hafta"
    override val emptyWeekHint =
        "Bu hafta için henüz bir şey planlanmadı. Bir günün yanındaki “+” simgesine dokunup antrenman seçin."
    override val chooseWorkout = "Antrenman seçin"
    override val done = "Tamamlandı"
    override val moveTo = "Şu güne taşı"
    override val removeFromPlan = "Plandan çıkar"

    override val newTemplate = "Yeni şablon"
    override val editTemplate = "Şablonu düzenle"
    override val leaveQuestion = "Kaydetmeden çıkılsın mı?"
    override val leaveWarning = "Girdikleriniz kaybolacak."
    override val leave = "Çık"
    override val addStep = "Adım ekle"
    override val templateTitle = "Başlık"
    override val templateDescription = "Açıklama (isteğe bağlı)"
    override val categoryLabel = "Tür"
    override val levelLabel = "Seviye"
    override fun step(number: Int) = "Adım $number"
    override val whatToDo = "Ne yapılacak"
    override val whatToDoExample = "Hafif koşu"
    override val repsLabel = "Tekrar"
    override val restBetweenReps = "Tekrarlar arası dinlenme, dk:sn"
    override val hintLabel = "İpucu (isteğe bağlı)"
    override val moveUp = "Yukarı"
    override val moveDown = "Aşağı"
    override val removeStep = "Adımı kaldır"

    override fun plan(title: String) = "Plan: $title"
    override fun beyondPlan(series: String) = "Plan dışı: $series"
    override fun byPlan(series: String) = "Planlanan: $series"
    override fun repsDone(length: String, done: Int, planned: Int) = "$length: $planned tekrardan $done yapıldı"
    override fun averageRep(time: String, pace: String) = "Ortalama $time, tempo $pace"
    override fun paceHeld(usual: String) = "Tempo düşmedi: tüm tekrarlar olağan süreniz $usual değerine yakın veya daha hızlı"
    override fun paceDropped(reps: List<Int>, usual: String) = "Tempo düştü: tekrar ${reps.joinToString()}. Olağan süre $usual"

    override fun period(period: StatisticsPeriod) = when (period) {
        StatisticsPeriod.MONTH -> "4 hafta"
        StatisticsPeriod.QUARTER -> "12 hafta"
        StatisticsPeriod.HALF_YEAR -> "26 hafta"
    }

    override val totals = "Özet"
    override val thenAndNow = "Önce ve şimdi"
    override val byWeeks = "Haftalara göre"
    override val noWorkoutsInPeriod = "Bu dönemde antrenman yok. Günlüğe bir koşu kaydedin, grafikler burada görünecek."
    override val volume = "Hacim"
    override val averagePace = "Ortalama tempo"
    override val pace = "Tempo"
    override val week = "Hafta"
    override val showCalculation = "Hesabı göster"
    override val tapNumberHint = "Formülü ve sayının hangi antrenmanlardan geldiğini görmek için altı çizili sayıya dokunun."
    override val volumeByWeek get() = "Haftalık hacim, $distanceUnit"
    override val paceByWeek get() = "Tempo, $paceUnit (yukarısı daha hızlı)"
    override val noData = "veri yok"

    override val nothingToCompareYet = "henüz karşılaştıracak bir şey yok"
    override fun volumeMore(percent: Int) = "öncekinden %$percent fazla"
    override fun volumeLess(percent: Int) = "öncekinden %$percent az"
    override val volumeSame = "öncekiyle aynı"
    override fun paceFaster(difference: String) = "öncekinden $difference daha hızlı"
    override fun paceSlower(difference: String) = "öncekinden $difference daha yavaş"
    override val paceSame = "öncekiyle aynı"

    override val comparisonRules =
        "Tüm geçmişteki ilk ve son seferi karşılaştırıyoruz. Aynı koşular: aynı tür, mesafe farkı en fazla %5. Aynı intervaller: aynı tekrar, uzunluk ve dinlenme; süre ve tempo dinlenme olmadan hesaplanır. Hava, arazi ve yorgunluk da sonucu etkiler."
    override val nothingRepeated =
        "Henüz karşılaştıracak bir şey yok. Başka bir gün aynı mesafeyi veya aynı intervalleri tekrar koşun, neyin değiştiğini burada göreceksiniz."
    override val earlier = "Önce"
    override val between = "Arada"
    override val now = "Şimdi"
    override val addFeelingHint = "Kolaylaşıp kolaylaşmadığını görmek için iki antrenmanda da nasıl hissettiğinizi belirtin."
    override val collapse = "Daralt"
    override fun showAll(count: Int) = "Tümünü göster: $count"
    override val paceUnchanged = "Tempo aynı"
    private val perUnit = when (unit) {
        DistanceUnit.KILOMETERS -> "kilometrede"
        DistanceUnit.MILES -> "milde"
    }
    override fun paceFasterPerUnit(difference: String) = "Tempo $perUnit $difference daha hızlı"
    override fun paceSlowerPerUnit(difference: String) = "Tempo $perUnit $difference daha yavaş"

    override fun verdict(speed: Change, feeling: Change?) = when (feeling) {
        Change.BETTER -> when (speed) {
            Change.BETTER -> "Daha hızlı ve daha kolay"
            Change.SAME -> "Aynı tempoda daha kolay"
            Change.WORSE -> "Daha kolay ama daha yavaş"
        }
        Change.SAME -> when (speed) {
            Change.BETTER -> "Aynı hisle daha hızlı"
            Change.SAME -> "Değişiklik yok"
            Change.WORSE -> "Aynı hisle daha yavaş"
        }
        Change.WORSE -> when (speed) {
            Change.BETTER -> "Daha hızlı ama daha zor"
            Change.SAME -> "Aynı tempoda daha zor"
            Change.WORSE -> "Bu kez daha yavaş ve daha zor"
        }
        null -> when (speed) {
            Change.BETTER -> "Daha hızlı"
            Change.SAME -> "Tempo neredeyse değişmedi"
            Change.WORSE -> "Bu kez daha yavaş"
        }
    }

    override val goalsAndRecords = "Hedefler ve rekorlar"
    override fun goalTitle(period: GoalPeriod) = when (period) {
        GoalPeriod.WEEK -> "Haftalık hedef"
        GoalPeriod.MONTH -> "Aylık hedef"
    }
    override val setGoal = "Hedef belirle"
    override val removeGoal = "Hedefi kaldır"
    override fun doneOf(done: String, target: String) = "$done / $target"
    override fun goalLeft(distance: String) = "kalan: $distance"
    override val goalReached = "Hedefe ulaşıldı"
    override fun goalLimits(min: Int, max: Int) = "$min ile $max $distanceUnit arası"
    override val personalRecords = "Kişisel rekorlar"
    override val longestRun = "En uzun koşu"
    override val bestWeek = "En iyi hafta"
    override val bestMonth = "En iyi ay"
    override val noRecords = "Rekorların ilk koşundan sonra burada görünecek."
    override val recordRules =
        "En iyi süreler, neredeyse aynı mesafedeki koşulardan (en fazla %1 daha kısa veya %5 daha uzun) ve tek tek tekrarlardan alınır. Tekrarları girilmemiş interval antrenmanları sayılmaz, çünkü sürelerine dinlenme de dahildir."

    override val whereFrom = "Bu sayı nereden geliyor"
    override val after = "Şimdi"
    override val before = "Önce"
    override val notInPace = "Tempoya dahil değil"
    override val notInPaceReason = "Süreleri dinlenmeyi de içerir, ortalama tempo olduğundan yavaş görünürdü."
    override val volumeChange = "Hacim değişimi"
    override val paceChange = "Tempo değişimi"
    override fun sumOfDistances(total: String) = "Aşağıdaki tüm antrenmanların mesafe toplamı = $total"
    override fun sumOfTimes(total: String) = "Aşağıdaki tüm antrenmanların süre toplamı = $total"
    override val timeByDistance = "Süre ÷ mesafe"
    override val percentFormula = "(şimdi − önce) ÷ önce × %100"
    override val differenceFormula = "Şimdi − önce"
    override fun roundedInStatistics(value: String) = "İstatistikte yuvarlanmış değer: $value."
    override fun roundedToMinutes(value: String) = "İstatistikte dakikaya yuvarlanmış değer: $value."
    override val paceIsNotAveraged get() =
        "Tempoları değil, süre ve mesafeyi topluyoruz: aksi halde 1 $distanceUnit ortalamayı 30 $distanceUnit kadar etkilerdi."
    override val secondsDropped = "Saniyenin kesirleri atılır."
    override val milesRounded =
        "Mil değerleri metreden çevrilip yuvarlanır, bu yüzden son basamak biraz farklı olabilir."
    override val percentsRounded = "Yüzdeler tam sayıya yuvarlanır."
    override val minusMeansFaster = when (unit) {
        DistanceUnit.KILOMETERS -> "Eksi işareti daha hızlı demektir: bir kilometre daha az sürer."
        DistanceUnit.MILES -> "Eksi işareti daha hızlı demektir: bir mil daha az sürer."
    }
    override val samePeriodLength = "İki dönem aynı uzunluktadır ve haftanın aynı gününde biter."

    override val startAddress = "Başlangıç adresi veya yeri"
    override val startHint = "Ya da haritaya dokunun"
    override val startPoint = "Başlangıç"
    override val pointOnMap = "haritadaki nokta"
    override val findPlace = "Bul"
    override val fewerHills = "Daha az yokuş"
    override val withoutStairs = "Merdivensiz"
    override val buildRoute = "Rota oluştur"
    override val anotherRoute = "Başka seçenek"
    override val climb = "Tırmanış"
    override val routeHint = "Rota bir döngüdür: aynı noktada başlar ve biter. Uzunluk biraz farklı olabilir. Adres ve başlangıç noktası OpenRouteService hizmetine gönderilir."
    override val zoomIn = "Yakınlaştır"
    override val zoomOut = "Uzaklaştır"

    override val invalidEmail = "E-posta adresini kontrol edin"
    override fun passwordTooShort(min: Int) = "Şifre en az $min karakter olmalı"
    override fun passwordTooLong(max: Int) = "Şifre en fazla $max karakter olabilir"
    override val passwordBlank = "Şifre yalnızca boşluklardan oluşamaz"
    override val emailTaken = "Bu e-posta zaten kayıtlı. Giriş yapmayı deneyin"
    override val wrongCredentials = "E-posta veya şifre yanlış"
    override val sessionExpired = "Oturumun süresi doldu. Yeniden giriş yapın"

    override val noConnection = "Sunucuya bağlanılamadı"
    override val tooManyAttempts = "Çok fazla deneme. Bir dakika bekleyin"
    override val invalidRequest = "Sunucu isteği kabul etmedi"
    override val requestTooLarge = "İstek çok büyük"
    override val unsupportedContent = "Desteklenmeyen veri türü"
    override val internalError = "Sunucu iç hatası"
    override fun serverStatus(status: Int) = "Sunucu $status hatasıyla yanıt verdi"

    override val phraseNotUnderstood = "Cümle anlaşılamadı"
    override val phraseTooLong = "Cümle çok uzun"
    override fun unknownNumber(number: String) = "Anlaşılmayan sayı: $number"
    override val numbersTooBig = "Sayılar çok büyük. Mesafeyi ve süreyi kontrol edin"
    override val restNotInTime = "Dinlenmeyi mesafe değil, süre olarak yazın"
    override fun repTimesMismatch(reps: Int, times: Int) =
        "$reps tekrar var ama $times süre var. Her biri için ayrı ya da hepsi için tek süre yazın"
    override val implausiblePace = "Tempo gerçekçi görünmüyor. Mesafeyi ve süreyi kontrol edin"
    override val timeAndPaceDiffer = "Süre ile tempo uyuşmuyor. Yalnızca birini bırakın"
    override val aiNotUnderstood = "Yapay zekâ antrenmanı çözümleyemedi. Tekrarları ve süreleri yazın"
    override val aiUnavailable = "Yapay zekâ hizmeti şu anda kullanılamıyor"

    override val planDistanceNeeded = "Planda farklı uzunlukta tekrarlar var, uzunluğu yazın"
    override val planTimeNeeded = "Tekrarın süresini ekleyin"
    override val planSeriesNeeded = "Cümlede tekrar yok"

    override val workoutExists = "Bu id ile bir antrenman zaten var"
    override val workoutNotFound = "Böyle bir antrenman yok"
    override val templateExists = "Bu id ile bir şablon zaten var"
    override val templateNotFound = "Şablon bulunamadı"
    override val templateIdMismatch = "Adresteki id şablondakiyle uyuşmuyor"
    override fun tooManyTemplates(max: Int) = "En fazla $max kendi şablonunuz olabilir"
    override fun tooManyPlanned(max: Int) = "Bir güne en fazla $max antrenman planlayabilirsiniz"
    override val templateTitleNeeded = "Şablon başlığını girin"

    override val stepTitleNeeded = "başlık girin"
    override fun stepDuration(max: String) = "süreyi 1:30 veya 5 gibi yazın, en fazla $max"
    override fun stepDistance(max: Int) = "mesafe 1 ile $max metre arasında olmalı"
    override fun stepCount(max: Int) = "hareket sayısı 1 ile $max arasında olmalı"
    override fun stepReps(max: Int) = "tekrar 1 ile $max arasında olmalı"
    override fun stepRest(max: String) = "dinlenmeyi 1:30 veya 2 gibi yazın, en fazla $max"

    override val routesNotConfigured = "Rotalar henüz bağlı değil: sunucuda OpenRouteService anahtarı yok"
    override val routesUnavailable = "Rota hizmeti şu anda kullanılamıyor"
    override val routesLimitReached = "Rota hizmeti çok fazla istek aldı. Daha sonra tekrar deneyin"
    override val routeNotFound = "Buradan rota oluşturulamıyor. Yola daha yakın bir nokta veya başka bir uzunluk seçin"
    override val placeNotFound = "Böyle bir yer bulunamadı. Adresi daha ayrıntılı yazın"

    override fun onlyFormats(formats: String) = "Yalnızca $formats dosyaları yüklenebilir"
    override val importOff = "Dosya yükleme kapalı"
    override val fileTooLarge = "Dosya 10 MB’den büyük"
    override val fileUnreadable = "Dosya okunamadı"
    override val notGpx = "Bu bir GPX dosyası değil veya bozuk"
    override val notFit = "Bu bir FIT dosyası değil veya bozuk"
    override val notRunning = "Saat başka bir spor kaydetmiş. Yalnızca koşular içe aktarılabilir"
    override val gpxSeveralTracks = "Dosyada birden fazla antrenman var. Tek tek yükleyin"
    override val gpxNoTime = "Dosyada zaman bilgisi yok. Kaydedilmiş bir koşu değil, rota gibi görünüyor"
    override val gpxWrongTime = "Dosyada geçersiz bir zaman var"
    override val gpxWrongPosition = "Dosyada geçersiz koordinatlar var"
    override val gpxNoRun = "Dosyada kaydedilmiş koşu yok"
    override val gpxTimeDisorder = "Noktaların zamanları karışık"
    override val gpxWrongDate = "Dosyadaki koşu tarihi yanlış"
    override val gpxTooLong = "Kayıt iki günden uzun"
    override val gpxNoMovement = "Dosyada hareket yok"
    override fun gpxTooFar(limit: String) = "Mesafe $limit’den fazla"
    override val gpxTooFast = "Koşu için fazla hızlı. Dosyada bir koşu olduğunu kontrol edin"

    override val typeLabel = "Tür"
    override val segmentsLabel = "Tekrarlar"
    override val planLabel = "Plan"
    override val exportDiary = "Günlüğü CSV olarak indir"
    override val downloadReport = "Raporu indir"
    override val reportTitle = "Antrenman raporu"
    override val reportPrintHint = "PDF almak için tarayıcıda Yazdır’ı açın ve PDF olarak kaydetmeyi seçin."
    override val fileNotSaved = "Dosya kaydedilmedi"
    override val tryAgain = "Lütfen tekrar deneyin."
}
