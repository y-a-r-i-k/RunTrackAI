package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object EnglishCommunityStrings : CommunityStrings {
    override val title = "Community"
    override val rulesTitle = "Rules"
    override val rules = listOf(
        "Respect others: no insults or threats.",
        "No ads or spam.",
        "Do not post other people's personal data or your home address.",
        "Advice from other runners does not replace a doctor.",
    )
    override val nickname = "Nickname"
    override fun nicknameHint(min: Int, max: Int) =
        "Others will see it, nobody will see your email. $min to $max letters, digits and _"
    override val acceptRules = "Accept the rules and join"
    override val noTopics = "No topics yet. Start the first one!"
    override val newTopic = "New topic"
    override val topicTitle = "Title"
    override val topicText = "Text"
    override val publish = "Publish"
    override val showMore = "Show more"
    override fun commentCount(count: Int) = "Comments: $count"
    override val noComments = "No comments yet."
    override val showEarlier = "Show earlier"
    override val yourComment = "Your comment"
    override val send = "Send"
    override val deleteTopicQuestion = "Delete the topic with all its comments?"
    override val deleteCommentQuestion = "Delete this comment?"
    override val cannotBeRestored = "This cannot be undone."
    override val city = "City"
    override val allCities = "All cities"
    override val otherCity = "Another city"
    override val noCity = "No city"
    override val findCity = "Find a city"
    override val cityHint = "Start typing its name"
    override val yourCity = "Your city"
    override val yourCityHint = "It comes first when you choose a city. Others cannot see it."
    override val noTopicsInCity = "No topics in this city yet. Start the first one!"
    override val actions = "Actions"
    override val report = "Report"
    override val reported = "Reported"
    override val reportQuestion = "What is wrong?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam or ads"
        ReportReason.INSULT -> "Insults"
        ReportReason.DANGER -> "Dangerous advice or threat"
        ReportReason.OTHER -> "Something else"
    }
    override val block = "Hide runner"
    override fun blockQuestion(nickname: String) = "Hide $nickname?"
    override val blockHint =
        "You will no longer see topics and comments from this runner. They will not be told. You can undo this in your profile."
    override val profile = "Profile"
    override val blockedRunners = "Hidden runners"
    override val nobodyBlocked = "You have not hidden anyone."
    override val unblock = "Show again"
    override val moderation = "Moderation"
    override val noReports = "No new reports."
    override val hide = "Hide from everyone"
    override val hideQuestion = "Hide from everyone?"
    override val dismiss = "Keep"
    override val ban = "Ban from writing"
    override fun banQuestion(nickname: String) = "Ban $nickname from writing?"
    override val banHint = "The runner will only be able to read. You can lift the ban on this screen."
    override val bannedRunners = "Banned from writing"
    override val unban = "Lift ban"
    override fun invalidNickname(min: Int, max: Int) =
        "Nickname: $min to $max letters, digits and _, without mixing Latin and Cyrillic letters"
    override val nicknameTaken = "This nickname is already taken"
    override val nicknameNeeded = "Choose a nickname first"
    override val writingBanned = "A moderator has banned you from writing"
    override val postNotFound = "This topic or comment no longer exists"
    override val runnerNotFound = "There is no such runner"
    override val moderatorOnly = "Only a moderator can do this"
    override val topicIncomplete = "Fill in the title and the text"
    override val cityNotFound = "This city is not on the list"
}
