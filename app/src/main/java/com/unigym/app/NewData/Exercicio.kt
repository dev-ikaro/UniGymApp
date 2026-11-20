package com.unigym.app.data

import com.google.firebase.firestore.DocumentId

/** exercicios/{id} — Exercicio + ExercicioEquipamento (lista de IDs de aparelhos). */
data class Exercicio(
    @DocumentId val id: String = "",
    val nome: String = "",
    val descricao: String = "",
    val tipo: String = "",
    val equipamentoIds: List<String> = emptyList()
)
