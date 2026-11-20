package com.unigym.app.data

import com.google.firebase.firestore.DocumentId

/** treinos/{id} — Treino. Um documento por dia de treino ("Dia 1 — Perna"). */
data class Treino(
    @DocumentId val id: String = "",
    val alunoId: String = "",
    val instrutorId: String = "",
    val nome: String = "",
    val ordem: Int = 0,
    val anotacoes: String = ""
)
