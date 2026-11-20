package com.unigym.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/** avisos/{id} — Aviso. Só o admin publica. */
data class Aviso(
    @DocumentId val id: String = "",
    val titulo: String = "",
    val mensagem: String = "",
    val autorId: String = "",
    @ServerTimestamp val criadoEm: Timestamp? = null
)
