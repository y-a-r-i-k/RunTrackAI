package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object SpanishCommunityStrings : CommunityStrings {
    override val title = "Comunidad"
    override val rulesTitle = "Reglas"
    override val rules = listOf(
        "Respeta a los demás: sin insultos ni amenazas.",
        "Sin publicidad ni spam.",
        "No publiques datos personales de otros ni tu dirección.",
        "Los consejos de otros corredores no sustituyen a un médico.",
    )
    override val nickname = "Apodo"
    override fun nicknameHint(min: Int, max: Int) =
        "Lo verán los demás; tu correo no lo verá nadie. De $min a $max letras, cifras y _"
    override val acceptRules = "Aceptar las reglas y entrar"
    override val noTopics = "Aún no hay temas. ¡Crea el primero!"
    override val newTopic = "Nuevo tema"
    override val topicTitle = "Título"
    override val topicText = "Texto"
    override val publish = "Publicar"
    override val showMore = "Mostrar más"
    override fun commentCount(count: Int) = "Comentarios: $count"
    override val noComments = "Aún no hay comentarios."
    override val showEarlier = "Mostrar anteriores"
    override val yourComment = "Tu comentario"
    override val send = "Enviar"
    override val deleteTopicQuestion = "¿Eliminar el tema con todos sus comentarios?"
    override val deleteCommentQuestion = "¿Eliminar el comentario?"
    override val cannotBeRestored = "No se podrá recuperar."
    override val city = "Ciudad"
    override val allCities = "Todas las ciudades"
    override val otherCity = "Otra ciudad"
    override val noCity = "Sin ciudad"
    override val findCity = "Buscar ciudad"
    override val cityHint = "Empieza a escribir el nombre"
    override val yourCity = "Tu ciudad"
    override val yourCityHint = "Aparece primero al elegir ciudad. Los demás no la ven."
    override val noTopicsInCity = "Aún no hay temas en esta ciudad. ¡Crea el primero!"
    override val actions = "Acciones"
    override val report = "Denunciar"
    override val reported = "Denuncia enviada"
    override val reportQuestion = "¿Qué ocurre?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam o publicidad"
        ReportReason.INSULT -> "Insultos"
        ReportReason.DANGER -> "Consejo peligroso o amenaza"
        ReportReason.OTHER -> "Otro motivo"
    }
    override val block = "Ocultar corredor"
    override fun blockQuestion(nickname: String) = "¿Ocultar a $nickname?"
    override val blockHint =
        "Ya no verás los temas ni los comentarios de este corredor. No lo sabrá. Puedes deshacerlo en tu perfil."
    override val profile = "Perfil"
    override val blockedRunners = "Corredores ocultos"
    override val nobodyBlocked = "No has ocultado a nadie."
    override val unblock = "Mostrar"
    override val moderation = "Moderación"
    override val noReports = "No hay denuncias nuevas."
    override val hide = "Ocultar a todos"
    override val hideQuestion = "¿Ocultar a todos?"
    override val dismiss = "Mantener"
    override val ban = "Prohibir escribir"
    override fun banQuestion(nickname: String) = "¿Prohibir escribir a $nickname?"
    override val banHint = "Solo podrá leer. Puedes levantar la prohibición en esta pantalla."
    override val bannedRunners = "No pueden escribir"
    override val unban = "Permitir"
    override fun invalidNickname(min: Int, max: Int) =
        "Apodo: de $min a $max letras, cifras y _, sin mezclar letras latinas y cirílicas"
    override val nicknameTaken = "Este apodo ya está ocupado"
    override val nicknameNeeded = "Primero elige un apodo"
    override val writingBanned = "Un moderador te ha prohibido escribir"
    override val postNotFound = "Este tema o comentario ya no existe"
    override val runnerNotFound = "No existe ese corredor"
    override val moderatorOnly = "Solo puede hacerlo un moderador"
    override val topicIncomplete = "Rellena el título y el texto"
    override val cityNotFound = "Esta ciudad no está en la lista"
}
