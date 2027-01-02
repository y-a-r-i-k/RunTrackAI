package com.runtrack.profile

import com.runtrack.domain.profile.BodyProfile
import com.runtrack.domain.profile.Gender
import com.runtrack.i18n.Language
import com.runtrack.i18n.formatThousandths

private val WHOLE = Regex("""\d{1,3}""")
private val WEIGHT = Regex("""(\d{1,3})(?:[.,](\d))?""")

/** Поля личного кабинета текстом, как их вводит бегун. Пустое поле верно: указывать ничего не обязательно. */
data class ProfileForm(
    val gender: Gender? = null,
    val height: String = "",
    val weight: String = "",
    val stepLength: String = "",
) {
    constructor(profile: BodyProfile, language: Language) : this(
        gender = profile.gender,
        height = profile.heightCm?.toString().orEmpty(),
        weight = profile.weightGrams?.let { language.formatThousandths(it.toLong()) }.orEmpty(),
        stepLength = profile.stepLengthCm?.toString().orEmpty(),
    )

    val isHeightValid: Boolean get() = height.isBlank() || heightCm() != null
    val isWeightValid: Boolean get() = weight.isBlank() || weightGrams() != null
    val isStepLengthValid: Boolean get() = stepLength.isBlank() || stepLengthCm() != null

    /** null, если какое-то поле заполнено неверно. */
    fun toProfile(): BodyProfile? =
        if (isHeightValid && isWeightValid && isStepLengthValid) {
            BodyProfile(gender, heightCm(), weightGrams(), stepLengthCm())
        } else {
            null
        }

    private fun heightCm(): Int? = parseWhole(height, BodyProfile.HEIGHT_CM)
    private fun stepLengthCm(): Int? = parseWhole(stepLength, BodyProfile.STEP_LENGTH_CM)

    private fun weightGrams(): Int? {
        val (kilograms, tenths) = WEIGHT.matchEntire(weight.trim())?.destructured ?: return null
        return (kilograms.toInt() * 1000 + tenths.ifEmpty { "0" }.toInt() * 100).takeIf { it in BodyProfile.WEIGHT_GRAMS }
    }

    private fun parseWhole(text: String, limits: IntRange): Int? =
        text.trim().takeIf(WHOLE::matches)?.toInt()?.takeIf { it in limits }

    companion object {
        /** «300,0»: длиннее не бывает ни одно верное значение. */
        const val MAX_FIELD_LENGTH = 5
    }
}
