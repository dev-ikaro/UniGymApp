package com.unigym.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/** compromissos/{id} — agenda do instrutor. */
data class Compromisso(
    @DocumentId val id: String = "",
    val instrutorId: String = "",
    val alunoId: String = "",
    val data: Timestamp? = null,
    val tipo: String = "",
    val local: String = "",
    val status: String = "",            // "", "andamento", "concluida"
    val obs: String = ""
)
