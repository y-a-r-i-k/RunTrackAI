package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object UkrainianLeaderboardStrings : LeaderboardStrings {
    override val title = "Рейтинги"
    override val weekDistance = "Дистанція за тиждень"
    override val streak = "Тижні поспіль"
    override fun weeksInRow(count: Int) = "$count тиж."
    override val allCities = "Усі міста"
    override val allDistricts = "Усі райони"
    override val inCity = "У місті"
    override val outside = "За містом"
    override val everyone = "Усі"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Чоловіки"
        Gender.FEMALE -> "Жінки"
    }
    override val you = "ви"
    override val empty = "Тут поки порожньо. Додайте пробіжку з файлу GPX або FIT."
    override val rules =
        "Враховуються лише пробіжки з файлів GPX і FIT із записом GPS, числа з них бере сервер. Місто визначається за " +
            "серединою пробіжки, біля межі міста воно може бути неточним. Час на 5 і 10 км це найкращий відрізок " +
            "усередині пробіжки. Тиждень зараховується, якщо в ньому щонайменше 2 пробіжки."
    override val participate = "Брати участь у рейтингах"
    override val participateHint =
        "Інші побачать ваш нік, місто і район пробіжок, дистанцію, час і дати рекордів. У невеликому місті вас можуть за ними " +
            "впізнати. Якщо вимкнути, ви одразу зникнете з таблиць."
    override val nicknameNeeded = "Щоб брати участь, потрібен нік. Його обирають у «Спільноті»."
    override val chooseNickname = "Обрати нік"
    override val youAreExcluded = "Модератор прибрав вас із рейтингів"
    override val gender = "Стать"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Не вказано"
        Gender.MALE -> "Чоловіча"
        Gender.FEMALE -> "Жіноча"
    }
    override val genderHint = "Вказувати не обов'язково. Якщо вказати, вас буде видно і у «Чоловіки» чи «Жінки»."
    override fun reportQuestion(nickname: String) = "Поскаржитися на $nickname?"
    override val reportHint = "Якщо результат схожий на помилку чи поїздку автомобілем, його перевірить модератор."
    override val reports = "Скарги на результати"
    override val excluded = "Прибрані з рейтингів"
    override val exclude = "Прибрати з рейтингів"
    override fun excludeQuestion(nickname: String) = "Прибрати $nickname з рейтингів?"
    override val excludeHint = "Щоденник не зміниться. Повернути можна тут само."
    override val restore = "Повернути"
}
