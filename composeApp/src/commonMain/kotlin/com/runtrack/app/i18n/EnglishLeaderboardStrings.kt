package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object EnglishLeaderboardStrings : LeaderboardStrings {
    override val title = "Leaderboards"
    override val weekDistance = "Distance this week"
    override val streak = "Weeks in a row"
    override fun weeksInRow(count: Int) = "$count wk"
    override val allCities = "All cities"
    override val allDistricts = "All districts"
    override val inCity = "In the city"
    override val outside = "Outside the city"
    override val everyone = "Everyone"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Men"
        Gender.FEMALE -> "Women"
    }
    override val you = "you"
    override val empty = "Nothing here yet. Add a run from a GPX or FIT file."
    override val rules =
        "Only runs from GPX and FIT files with a GPS track count, and the server reads the numbers from them. The " +
            "city is taken from the middle of the run and may be inaccurate near the city limits. The 5 and 10 km times " +
            "are the best stretch within a run. A week counts if it has at least 2 runs."
    override val participate = "Take part in leaderboards"
    override val participateHint =
        "Others will see your nickname, the city and district of your runs, distance, times and record dates. In a small city this " +
            "may be enough to recognize you. If you switch it off, you disappear from the tables at once."
    override val nicknameNeeded = "You need a nickname to take part. Choose it in Community."
    override val chooseNickname = "Choose a nickname"
    override val youAreExcluded = "A moderator removed you from the leaderboards"
    override val gender = "Gender"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Not set"
        Gender.MALE -> "Male"
        Gender.FEMALE -> "Female"
    }
    override val genderHint = "Optional. If you set it, you also appear under Men or Women."
    override fun reportQuestion(nickname: String) = "Report $nickname?"
    override val reportHint = "If the result looks like an error or a car ride, a moderator will check it."
    override val reports = "Reported results"
    override val excluded = "Removed from leaderboards"
    override val exclude = "Remove from leaderboards"
    override fun excludeQuestion(nickname: String) = "Remove $nickname from the leaderboards?"
    override val excludeHint = "The runner's diary will not change. You can undo this here."
    override val restore = "Restore"
}
