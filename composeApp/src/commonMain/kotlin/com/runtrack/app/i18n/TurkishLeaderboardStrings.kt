package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object TurkishLeaderboardStrings : LeaderboardStrings {
    override val title = "Sıralamalar"
    override val weekDistance = "Bu haftaki mesafe"
    override val streak = "Art arda haftalar"
    override fun weeksInRow(count: Int) = "$count hf."
    override val allCities = "Tüm şehirler"
    override val allDistricts = "Tüm ilçeler"
    override val inCity = "Şehirde"
    override val outside = "Şehir dışında"
    override val everyone = "Herkes"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Erkekler"
        Gender.FEMALE -> "Kadınlar"
    }
    override val you = "sen"
    override val empty = "Burada henüz bir şey yok. GPX veya FIT dosyasından bir koşu ekle."
    override val rules =
        "Yalnızca GPS kaydı olan GPX ve FIT dosyalarındaki koşular sayılır, sayıları sunucu dosyadan okur. Şehir " +
            "koşunun orta noktasına göre belirlenir ve şehir sınırında hatalı olabilir. 5 ve 10 km süreleri koşu içindeki " +
            "en iyi bölümdür. En az 2 koşu olan hafta sayılır."
    override val participate = "Sıralamalara katıl"
    override val participateHint =
        "Başkaları takma adını, koştuğun şehri ve ilçeyi, mesafeyi, süreleri ve rekor tarihlerini görür. Küçük bir şehirde " +
            "bunlardan tanınabilirsin. Kapatırsan tablolardan hemen çıkarsın."
    override val nicknameNeeded = "Katılmak için takma ad gerekir. Topluluk bölümünde seçilir."
    override val chooseNickname = "Takma ad seç"
    override val youAreExcluded = "Moderatör seni sıralamalardan çıkardı"
    override val gender = "Cinsiyet"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Belirtilmedi"
        Gender.MALE -> "Erkek"
        Gender.FEMALE -> "Kadın"
    }
    override val genderHint = "Zorunlu değil. Belirtirsen “Erkekler” veya “Kadınlar” tablosunda da görünürsün."
    override fun reportQuestion(nickname: String) = "$nickname şikayet edilsin mi?"
    override val reportHint = "Sonuç hataya veya araba yolculuğuna benziyorsa moderatör kontrol eder."
    override val reports = "Şikayet edilen sonuçlar"
    override val excluded = "Sıralamalardan çıkarılanlar"
    override val exclude = "Sıralamalardan çıkar"
    override fun excludeQuestion(nickname: String) = "$nickname sıralamalardan çıkarılsın mı?"
    override val excludeHint = "Koşucunun günlüğü değişmez. Buradan geri alabilirsin."
    override val restore = "Geri al"
}
