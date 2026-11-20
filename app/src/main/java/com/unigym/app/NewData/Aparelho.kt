package com.unigym.app.data

import com.google.firebase.firestore.DocumentId

/** aparelhos/{id} — Equipamento. */
data class Aparelho(
    @DocumentId val id: String = "",
    val nome: String = "",
    val tipo: String = "",
    val subtipo: String = "",
    val disponivel: Boolean = true
)
