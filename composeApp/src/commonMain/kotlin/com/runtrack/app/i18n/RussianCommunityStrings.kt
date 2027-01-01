package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object RussianCommunityStrings : CommunityStrings {
    override val title = "Сообщество"
    override val rulesTitle = "Правила"
    override val rules = listOf(
        "Уважайте других: без оскорблений и угроз.",
        "Без рекламы и спама.",
        "Не публикуйте чужие личные данные и свой домашний адрес.",
        "Советы других бегунов не заменяют врача.",
    )
    override val nickname = "Ник"
    override fun nicknameHint(min: Int, max: Int) = "Его увидят другие, почту не увидит никто. От $min до $max букв, цифр и _"
    override val acceptRules = "Принять правила и войти"
    override val noTopics = "Тем пока нет. Начните первую!"
    override val newTopic = "Новая тема"
    override val topicTitle = "Заголовок"
    override val topicText = "Текст"
    override val publish = "Опубликовать"
    override val showMore = "Показать ещё"
    override fun commentCount(count: Int) = "Комментарии: $count"
    override val noComments = "Комментариев пока нет."
    override val showEarlier = "Показать предыдущие"
    override val yourComment = "Ваш комментарий"
    override val send = "Отправить"
    override val deleteTopicQuestion = "Удалить тему со всеми комментариями?"
    override val deleteCommentQuestion = "Удалить комментарий?"
    override val cannotBeRestored = "Вернуть будет нельзя."
    override val city = "Город"
    override val allCities = "Все города"
    override val otherCity = "Другой город"
    override val noCity = "Без города"
    override val findCity = "Найти город"
    override val cityHint = "Начните вводить название"
    override val yourCity = "Ваш город"
    override val yourCityHint = "Он стоит первым при выборе. Другие его не видят."
    override val noTopicsInCity = "В этом городе тем пока нет. Начните первую!"
    override val actions = "Действия"
    override val report = "Пожаловаться"
    override val reported = "Жалоба отправлена"
    override val reportQuestion = "На что жалуетесь?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Спам или реклама"
        ReportReason.INSULT -> "Оскорбления"
        ReportReason.DANGER -> "Опасный совет или угроза"
        ReportReason.OTHER -> "Другое"
    }
    override val block = "Скрыть бегуна"
    override fun blockQuestion(nickname: String) = "Скрыть $nickname?"
    override val blockHint =
        "Вы больше не увидите темы и комментарии этого бегуна. Он об этом не узнает. Вернуть можно в профиле."
    override val profile = "Профиль"
    override val blockedRunners = "Скрытые бегуны"
    override val nobodyBlocked = "Вы никого не скрыли."
    override val unblock = "Вернуть"
    override val moderation = "Модерация"
    override val noReports = "Новых жалоб нет."
    override val hide = "Скрыть от всех"
    override val hideQuestion = "Скрыть от всех?"
    override val dismiss = "Оставить"
    override val ban = "Запретить писать"
    override fun banQuestion(nickname: String) = "Запретить $nickname писать?"
    override val banHint = "Бегун сможет только читать. Снять запрет можно здесь же."
    override val bannedRunners = "Кому запрещено писать"
    override val unban = "Разрешить"
    override fun invalidNickname(min: Int, max: Int) = "Ник: от $min до $max букв, цифр и _, без смеси русских и латинских букв"
    override val nicknameTaken = "Этот ник уже занят"
    override val nicknameNeeded = "Сначала выберите ник"
    override val writingBanned = "Модератор запретил вам писать"
    override val postNotFound = "Этой темы или комментария уже нет"
    override val runnerNotFound = "Такого бегуна нет"
    override val moderatorOnly = "Это может только модератор"
    override val topicIncomplete = "Заполните заголовок и текст"
    override val cityNotFound = "Такого города нет в списке"
}
