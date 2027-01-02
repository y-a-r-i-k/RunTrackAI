package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object TurkishProfileStrings : ProfileStrings {
    override val title = "Profilim"
    override val hint =
        "Adımlar ve kaloriler bu verilerle hesaplanır. Bu bir tahmindir: yokuş, rüzgâr ve nabız hesaba katılmaz. Hiçbiri zorunlu değil, boyunu ve kilonu yalnızca sen görürsün."
    override val gender = "Cinsiyet"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Belirtilmedi"
        Gender.MALE -> "Erkek"
        Gender.FEMALE -> "Kadın"
    }
    override val height = "Boy, cm"
    override val weight = "Kilo, kg"
    override val stepLength = "Adım uzunluğu, cm"
    override val stepLengthHint = "Boş bırakılırsa boy ve tempodan hesaplanır"
    override fun limits(min: Int, max: Int) = "$min ile $max arası"
    override val steps = "Adımlar"
    override val calories = "Kalori"
    override val kilocalories = "kcal"
    override val fillIn = "Adım ve kalorileri görmek için boy ve kilonu gir"
}
