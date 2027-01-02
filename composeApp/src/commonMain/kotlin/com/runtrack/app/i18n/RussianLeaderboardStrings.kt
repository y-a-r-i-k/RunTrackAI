package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object RussianLeaderboardStrings : LeaderboardStrings {
    override val title = "Рейтинги"
    override val weekDistance = "Дистанция за неделю"
    override val streak = "Недели подряд"
    override fun weeksInRow(count: Int) = "$count нед."
    override val allCities = "Все города"
    override val allDistricts = "Все районы"
    override val inCity = "В городе"
    override val outside = "За городом"
    override val everyone = "Все"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Мужчины"
        Gender.FEMALE -> "Женщины"
    }
    override val you = "вы"
    override val empty = "Здесь пока пусто. Добавьте пробежку из файла GPX или FIT."
    override val rules =
        "Считаются только пробежки из файлов GPX и FIT с записью GPS, числа берёт из них сервер. Город определяется " +
            "по середине пробежки, у границы города он может быть неточным. Время на 5 и 10 км это лучший отрезок внутри " +
            "пробежки. Неделя засчитывается, если в ней хотя бы 2 пробежки."
    override val participate = "Участвовать в рейтингах"
    override val participateHint =
        "Другие увидят ваш ник, город и район пробежек, дистанцию, время и даты рекордов. В небольшом городе по ним вас могут " +
            "узнать. Если выключить, вы сразу исчезнете из таблиц."
    override val nicknameNeeded = "Чтобы участвовать, нужен ник. Его выбирают в «Сообществе»."
    override val chooseNickname = "Выбрать ник"
    override val youAreExcluded = "Модератор убрал вас из рейтингов"
    override val gender = "Пол"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Не указан"
        Gender.MALE -> "Мужской"
        Gender.FEMALE -> "Женский"
    }
    override val genderHint = "Указывать не обязательно. Если указать, вас будет видно и при выборе «Мужчины» или «Женщины»."
    override fun reportQuestion(nickname: String) = "Пожаловаться на $nickname?"
    override val reportHint = "Если результат похож на ошибку или поездку на машине, его проверит модератор."
    override val reports = "Жалобы на результаты"
    override val excluded = "Убраны из рейтингов"
    override val exclude = "Убрать из рейтингов"
    override fun excludeQuestion(nickname: String) = "Убрать $nickname из рейтингов?"
    override val excludeHint = "Дневник бегуна не изменится. Вернуть можно здесь же."
    override val restore = "Вернуть"
}
