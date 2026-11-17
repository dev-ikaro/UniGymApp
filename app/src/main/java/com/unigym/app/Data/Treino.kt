package com.example.classesunigym

data class Treino(
    var id: Double,
    var horario: Horario,
    var exercicios: List<Exercicio>,
    var anotacoes: Long,
    var idAluno: Int,
    var idInstrutor: Int,

)
