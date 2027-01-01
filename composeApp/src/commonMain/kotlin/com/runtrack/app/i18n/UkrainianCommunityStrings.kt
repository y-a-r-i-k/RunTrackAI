package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object UkrainianCommunityStrings : CommunityStrings {
    override val title = "Спільнота"
    override val rulesTitle = "Правила"
    override val rules = listOf(
        "Поважайте інших: без образ і погроз.",
        "Без реклами та спаму.",
        "Не публікуйте чужі особисті дані та свою домашню адресу.",
        "Поради інших бігунів не замінюють лікаря.",
    )
    override val nickname = "Нік"
    override fun nicknameHint(min: Int, max: Int) =
        "Його побачать інші, пошту не побачить ніхто. Від $min до $max літер, цифр і _"
    override val acceptRules = "Прийняти правила й увійти"
    override val noTopics = "Тем поки немає. Почніть першу!"
    override val newTopic = "Нова тема"
    override val topicTitle = "Заголовок"
    override val topicText = "Текст"
    override val publish = "Опублікувати"
    override val showMore = "Показати ще"
    override fun commentCount(count: Int) = "Коментарі: $count"
    override val noComments = "Коментарів поки немає."
    override val showEarlier = "Показати попередні"
    override val yourComment = "Ваш коментар"
    override val send = "Надіслати"
    override val deleteTopicQuestion = "Видалити тему з усіма коментарями?"
    override val deleteCommentQuestion = "Видалити коментар?"
    override val cannotBeRestored = "Повернути буде не можна."
    override val city = "Місто"
    override val allCities = "Усі міста"
    override val otherCity = "Інше місто"
    override val noCity = "Без міста"
    override val findCity = "Знайти місто"
    override val cityHint = "Почніть вводити назву"
    override val yourCity = "Ваше місто"
    override val yourCityHint = "Воно стоїть першим під час вибору. Інші його не бачать."
    override val noTopicsInCity = "У цьому місті тем поки немає. Почніть першу!"
    override val actions = "Дії"
    override val report = "Поскаржитися"
    override val reported = "Скаргу надіслано"
    override val reportQuestion = "На що скаржитеся?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Спам або реклама"
        ReportReason.INSULT -> "Образи"
        ReportReason.DANGER -> "Небезпечна порада або погроза"
        ReportReason.OTHER -> "Інше"
    }
    override val block = "Приховати бігуна"
    override fun blockQuestion(nickname: String) = "Приховати $nickname?"
    override val blockHint =
        "Ви більше не бачитимете теми й коментарі цього бігуна. Він про це не дізнається. Повернути можна в профілі."
    override val profile = "Профіль"
    override val blockedRunners = "Приховані бігуни"
    override val nobodyBlocked = "Ви нікого не приховали."
    override val unblock = "Повернути"
    override val moderation = "Модерація"
    override val noReports = "Нових скарг немає."
    override val hide = "Приховати від усіх"
    override val hideQuestion = "Приховати від усіх?"
    override val dismiss = "Залишити"
    override val ban = "Заборонити писати"
    override fun banQuestion(nickname: String) = "Заборонити $nickname писати?"
    override val banHint = "Бігун зможе лише читати. Зняти заборону можна тут само."
    override val bannedRunners = "Кому заборонено писати"
    override val unban = "Дозволити"
    override fun invalidNickname(min: Int, max: Int) = "Нік: від $min до $max літер, цифр і _, без суміші кирилиці та латиниці"
    override val nicknameTaken = "Цей нік уже зайнятий"
    override val nicknameNeeded = "Спочатку виберіть нік"
    override val writingBanned = "Модератор заборонив вам писати"
    override val postNotFound = "Цієї теми або коментаря вже немає"
    override val runnerNotFound = "Такого бігуна немає"
    override val moderatorOnly = "Це може лише модератор"
    override val topicIncomplete = "Заповніть заголовок і текст"
    override val cityNotFound = "Такого міста немає в списку"
}
