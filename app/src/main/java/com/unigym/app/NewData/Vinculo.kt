package com.unigym.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/** vinculos/{instrutorId_alunoId} — InstrutorAluno. */
data class Vinculo(
    @DocumentId val id: String = "",
    val instrutorId: String = "",
    val alunoId: String = "",
    @ServerTimestamp val desde: Timestamp? = null
)
