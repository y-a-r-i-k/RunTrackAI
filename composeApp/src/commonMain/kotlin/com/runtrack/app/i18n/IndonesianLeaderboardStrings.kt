package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object IndonesianLeaderboardStrings : LeaderboardStrings {
    override val title = "Peringkat"
    override val weekDistance = "Jarak minggu ini"
    override val streak = "Minggu beruntun"
    override fun weeksInRow(count: Int) = "$count mgg"
    override val allCities = "Semua kota"
    override val allDistricts = "Semua distrik"
    override val inCity = "Di dalam kota"
    override val outside = "Di luar kota"
    override val everyone = "Semua"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Pria"
        Gender.FEMALE -> "Wanita"
    }
    override val you = "Anda"
    override val empty = "Belum ada apa-apa di sini. Tambahkan lari dari berkas GPX atau FIT."
    override val rules =
        "Hanya lari dari berkas GPX dan FIT dengan rekaman GPS yang dihitung, dan server membaca angkanya dari berkas " +
            "itu. Kota ditentukan dari titik tengah lari dan bisa kurang tepat di dekat batas kota. Waktu 5 dan 10 km " +
            "adalah bagian terbaik dalam satu lari. Satu minggu dihitung jika ada minimal 2 lari."
    override val participate = "Ikut peringkat"
    override val participateHint =
        "Orang lain akan melihat nama panggilan, kota dan distrik lari, jarak, waktu, dan tanggal rekor Anda. Di kota kecil, Anda " +
            "bisa dikenali dari situ. Jika dimatikan, Anda langsung hilang dari tabel."
    override val nicknameNeeded = "Untuk ikut, Anda perlu nama panggilan. Pilih di Komunitas."
    override val chooseNickname = "Pilih nama panggilan"
    override val youAreExcluded = "Moderator mengeluarkan Anda dari peringkat"
    override val gender = "Jenis kelamin"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Tidak diisi"
        Gender.MALE -> "Pria"
        Gender.FEMALE -> "Wanita"
    }
    override val genderHint = "Tidak wajib. Jika diisi, Anda juga muncul di “Pria” atau “Wanita”."
    override fun reportQuestion(nickname: String) = "Laporkan $nickname?"
    override val reportHint = "Jika hasilnya tampak seperti kesalahan atau perjalanan mobil, moderator akan memeriksanya."
    override val reports = "Hasil yang dilaporkan"
    override val excluded = "Dikeluarkan dari peringkat"
    override val exclude = "Keluarkan dari peringkat"
    override fun excludeQuestion(nickname: String) = "Keluarkan $nickname dari peringkat?"
    override val excludeHint = "Buku harian pelari tidak berubah. Anda bisa membatalkannya di sini."
    override val restore = "Kembalikan"
}
