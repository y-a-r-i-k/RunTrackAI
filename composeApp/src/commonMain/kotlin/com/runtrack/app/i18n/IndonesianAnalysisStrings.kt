package com.runtrack.app.i18n

internal object IndonesianAnalysisStrings : AnalysisStrings {
    override val title = "Analisis AI"
    override val explainWorkout = "Jelaskan latihan ini"
    override val explainWeek = "Jelaskan minggu ini"
    override val thinking = "AI sedang membaca angkanya. Ini bisa memakan waktu hingga dua menit."
    override val summary = "Yang berjalan baik"
    override val attention = "Yang perlu diperhatikan"
    override val disclaimer =
        "Ditulis oleh AI berdasarkan angka di buku harian Anda. Aplikasi yang menghitung angkanya, tetapi AI bisa keliru dalam kata-katanya."
    override val notConfigured = "Analisis AI tidak diaktifkan di server"
    override val unreliable = "AI salah menyebut angka, jadi jawabannya tidak ditampilkan. Coba lagi"
    override val phraseReadByAi = "AI membaca kalimat ini. Periksa angka dan tanggalnya."
    override fun unusedNumbers(numbers: String) = "Tidak disertakan: $numbers"
}
