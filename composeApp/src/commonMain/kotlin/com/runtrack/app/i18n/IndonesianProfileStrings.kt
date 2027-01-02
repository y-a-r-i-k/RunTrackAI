package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object IndonesianProfileStrings : ProfileStrings {
    override val title = "Profil saya"
    override val hint =
        "Data ini dipakai untuk menghitung langkah dan kalori. Ini perkiraan: tanjakan, angin, dan detak jantung tidak dihitung. Semuanya opsional, dan hanya Anda yang melihat tinggi dan berat badan."
    override val gender = "Jenis kelamin"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Tidak diisi"
        Gender.MALE -> "Pria"
        Gender.FEMALE -> "Wanita"
    }
    override val height = "Tinggi, cm"
    override val weight = "Berat, kg"
    override val stepLength = "Panjang langkah, cm"
    override val stepLengthHint = "Jika kosong, dihitung dari tinggi dan pace"
    override fun limits(min: Int, max: Int) = "Dari $min sampai $max"
    override val steps = "Langkah"
    override val calories = "Kalori"
    override val kilocalories = "kkal"
    override val fillIn = "Isi tinggi dan berat untuk melihat langkah dan kalori"
}
