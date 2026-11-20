package com.unigym.app.data

import com.google.firebase.firestore.DocumentId

/** treinos/{treinoId}/exercicios/{id} — TreinoExercicio (a sequência do dia). */
data class TreinoExercicio(
    @DocumentId val id: String = "",
    val exercicioId: String = "",
    val nome: String = "",
    val series: Int = 0,
    val repeticoes: Int = 0,
    val carga: Double = 0.0,            // kg
    val descanso: Int = 0,              // segundos
    val ordem: Int = 0,
    val concluido: Boolean = false
)
