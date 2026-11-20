package com.unigym.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/** matriculas/{alunoId_modalidadeId} — MatriculaModalidade. */
data class Matricula(
    @DocumentId val id: String = "",
    val alunoId: String = "",
    val modalidadeId: String = "",
    @ServerTimestamp val dataInicio: Timestamp? = null,
    val ativa: Boolean = true
)
