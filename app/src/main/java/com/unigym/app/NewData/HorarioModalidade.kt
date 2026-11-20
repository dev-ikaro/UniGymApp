package com.unigym.app.data

/** Item da lista de horários de uma modalidade — ModalidadeHorario + Horario. */
data class HorarioModalidade(
    val dia: String = "",
    val horaInicio: String = "",
    val horaTermino: String = ""
)
