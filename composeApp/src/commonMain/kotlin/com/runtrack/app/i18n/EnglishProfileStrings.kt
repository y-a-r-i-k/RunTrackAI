package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object EnglishProfileStrings : ProfileStrings {
    override val title = "My profile"
    override val hint =
        "Used to work out your steps and calories. This is an estimate: it ignores hills, wind and heart rate. Everything is optional, and only you can see your height and weight."
    override val gender = "Gender"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Not set"
        Gender.MALE -> "Male"
        Gender.FEMALE -> "Female"
    }
    override val height = "Height, cm"
    override val weight = "Weight, kg"
    override val stepLength = "Step length, cm"
    override val stepLengthHint = "If empty, it is worked out from height and pace"
    override fun limits(min: Int, max: Int) = "From $min to $max"
    override val steps = "Steps"
    override val calories = "Calories"
    override val kilocalories = "kcal"
    override val fillIn = "Add height and weight to see steps and calories"
}
