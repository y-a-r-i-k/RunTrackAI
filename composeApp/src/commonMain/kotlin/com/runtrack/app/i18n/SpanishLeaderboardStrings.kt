package com.runtrack.app.i18n

import com.runtrack.domain.leaderboard.Gender

internal object SpanishLeaderboardStrings : LeaderboardStrings {
    override val title = "Clasificaciones"
    override val weekDistance = "Distancia esta semana"
    override val streak = "Semanas seguidas"
    override fun weeksInRow(count: Int) = "$count sem."
    override val allCities = "Todas las ciudades"
    override val allDistricts = "Todos los distritos"
    override val inCity = "En la ciudad"
    override val outside = "Fuera de la ciudad"
    override val everyone = "Todos"
    override fun onlyGender(gender: Gender) = when (gender) {
        Gender.MALE -> "Hombres"
        Gender.FEMALE -> "Mujeres"
    }
    override val you = "tú"
    override val empty = "Aquí aún no hay nada. Añade una carrera desde un archivo GPX o FIT."
    override val rules =
        "Solo cuentan las carreras de archivos GPX y FIT con registro GPS, y el servidor lee las cifras de ellos. La " +
            "ciudad se determina por la mitad de la carrera y puede ser imprecisa en el límite urbano. Los tiempos de 5 y " +
            "10 km son el mejor tramo dentro de una carrera. Una semana cuenta si tiene al menos 2 carreras."
    override val participate = "Participar en las clasificaciones"
    override val participateHint =
        "Los demás verán tu apodo, la ciudad y el distrito de tus carreras, la distancia, los tiempos y las fechas de tus récords. " +
            "En una ciudad pequeña podrían reconocerte. Si lo desactivas, desapareces de las tablas al momento."
    override val nicknameNeeded = "Para participar necesitas un apodo. Se elige en Comunidad."
    override val chooseNickname = "Elegir apodo"
    override val youAreExcluded = "Un moderador te ha quitado de las clasificaciones"
    override val gender = "Sexo"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Sin indicar"
        Gender.MALE -> "Hombre"
        Gender.FEMALE -> "Mujer"
    }
    override val genderHint = "Es opcional. Si lo indicas, también aparecerás en «Hombres» o «Mujeres»."
    override fun reportQuestion(nickname: String) = "¿Denunciar a $nickname?"
    override val reportHint = "Si el resultado parece un error o un viaje en coche, un moderador lo revisará."
    override val reports = "Resultados denunciados"
    override val excluded = "Fuera de las clasificaciones"
    override val exclude = "Quitar de las clasificaciones"
    override fun excludeQuestion(nickname: String) = "¿Quitar a $nickname de las clasificaciones?"
    override val excludeHint = "El diario del corredor no cambiará. Puedes deshacerlo aquí mismo."
    override val restore = "Restaurar"
}
