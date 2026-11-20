package com.unigym.app.data

import com.google.firebase.firestore.DocumentId

/** modalidades/{id} — Modalidade. */
data class Modalidade(
    @DocumentId val id: String = "",
    val nome: String = "",
    val valorMensal: Double = 0.0,
    val horarios: List<HorarioModalidade> = emptyList(),
    val ordem: Int = 0
)
