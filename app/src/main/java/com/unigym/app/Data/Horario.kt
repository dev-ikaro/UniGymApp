package com.example.classesunigym

import java.time.LocalTime

data class Horario(
    var id: Int,
    var dia: String,
    var horaInicio: LocalTime,
    var horaFinal: LocalTime,
    var idForeign: Int
)
