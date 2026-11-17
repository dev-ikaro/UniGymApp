package com.example.classesunigym

data class Modalidade(
    var id: Int,
    var nome: String,
    var valor: Double,
    var disponibilidade: List<Horario>

)
