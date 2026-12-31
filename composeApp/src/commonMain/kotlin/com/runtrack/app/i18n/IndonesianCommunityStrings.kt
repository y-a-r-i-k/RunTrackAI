package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object IndonesianCommunityStrings : CommunityStrings {
    override val title = "Komunitas"
    override val rulesTitle = "Aturan"
    override val rules = listOf(
        "Hormati orang lain: tanpa hinaan dan ancaman.",
        "Tanpa iklan dan spam.",
        "Jangan bagikan data pribadi orang lain atau alamat rumahmu.",
        "Saran pelari lain tidak menggantikan dokter.",
    )
    override val nickname = "Nama panggilan"
    override fun nicknameHint(min: Int, max: Int) =
        "Orang lain akan melihatnya, emailmu tidak dilihat siapa pun. $min sampai $max huruf, angka, dan _"
    override val acceptRules = "Setujui aturan dan masuk"
    override val noTopics = "Belum ada topik. Mulai yang pertama!"
    override val newTopic = "Topik baru"
    override val topicTitle = "Judul"
    override val topicText = "Teks"
    override val publish = "Terbitkan"
    override val showMore = "Tampilkan lagi"
    override fun commentCount(count: Int) = "Komentar: $count"
    override val noComments = "Belum ada komentar."
    override val showEarlier = "Tampilkan sebelumnya"
    override val yourComment = "Komentarmu"
    override val send = "Kirim"
    override val deleteTopicQuestion = "Hapus topik beserta semua komentarnya?"
    override val deleteCommentQuestion = "Hapus komentar?"
    override val cannotBeRestored = "Tindakan ini tidak bisa dibatalkan."
    override val city = "Kota"
    override val allCities = "Semua kota"
    override val otherCity = "Kota lain"
    override val noCity = "Tanpa kota"
    override val findCity = "Cari kota"
    override val cityHint = "Mulai ketik namanya"
    override val yourCity = "Kota Anda"
    override val yourCityHint = "Muncul pertama saat memilih kota. Orang lain tidak melihatnya."
    override val noTopicsInCity = "Belum ada topik di kota ini. Mulai yang pertama!"
    override val actions = "Tindakan"
    override val report = "Laporkan"
    override val reported = "Sudah dilaporkan"
    override val reportQuestion = "Apa masalahnya?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam atau iklan"
        ReportReason.INSULT -> "Hinaan"
        ReportReason.DANGER -> "Saran berbahaya atau ancaman"
        ReportReason.OTHER -> "Lainnya"
    }
    override val block = "Sembunyikan pelari"
    override fun blockQuestion(nickname: String) = "Sembunyikan $nickname?"
    override val blockHint =
        "Kamu tidak akan melihat topik dan komentar pelari ini lagi. Ia tidak diberi tahu. Kamu bisa membatalkannya di profil."
    override val profile = "Profil"
    override val blockedRunners = "Pelari tersembunyi"
    override val nobodyBlocked = "Kamu belum menyembunyikan siapa pun."
    override val unblock = "Tampilkan"
    override val moderation = "Moderasi"
    override val noReports = "Tidak ada laporan baru."
    override val hide = "Sembunyikan dari semua"
    override val hideQuestion = "Sembunyikan dari semua?"
    override val dismiss = "Biarkan"
    override val ban = "Larang menulis"
    override fun banQuestion(nickname: String) = "Larang $nickname menulis?"
    override val banHint = "Pelari hanya bisa membaca. Larangan bisa dicabut di layar ini."
    override val bannedRunners = "Dilarang menulis"
    override val unban = "Izinkan"
    override fun invalidNickname(min: Int, max: Int) =
        "Nama panggilan: $min sampai $max huruf, angka, dan _, tanpa mencampur huruf Latin dan Kiril"
    override val nicknameTaken = "Nama panggilan ini sudah dipakai"
    override val nicknameNeeded = "Pilih nama panggilan dulu"
    override val writingBanned = "Moderator melarangmu menulis"
    override val postNotFound = "Topik atau komentar ini sudah tidak ada"
    override val runnerNotFound = "Pelari ini tidak ada"
    override val moderatorOnly = "Hanya moderator yang bisa melakukannya"
    override val topicIncomplete = "Isi judul dan teks"
    override val cityNotFound = "Kota ini tidak ada dalam daftar"
}
