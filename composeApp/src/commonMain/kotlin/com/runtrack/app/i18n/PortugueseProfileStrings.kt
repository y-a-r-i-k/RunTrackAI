package com.runtrack.app.i18n

import com.runtrack.domain.profile.Gender

internal object PortugueseProfileStrings : ProfileStrings {
    override val title = "Meu perfil"
    override val hint =
        "Com estes dados calculamos passos e calorias. É uma estimativa: não considera subidas, vento nem pulso. Tudo é opcional, e só você vê sua altura e seu peso."
    override val gender = "Sexo"
    override fun genderTitle(gender: Gender?) = when (gender) {
        null -> "Não informado"
        Gender.MALE -> "Masculino"
        Gender.FEMALE -> "Feminino"
    }
    override val height = "Altura, cm"
    override val weight = "Peso, kg"
    override val stepLength = "Comprimento do passo, cm"
    override val stepLengthHint = "Se ficar vazio, calculamos pela altura e pelo ritmo"
    override fun limits(min: Int, max: Int) = "De $min a $max"
    override val steps = "Passos"
    override val calories = "Calorias"
    override val kilocalories = "kcal"
    override val fillIn = "Informe altura e peso para ver passos e calorias"
}
