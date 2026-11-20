package com.unigym.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/** usuarios/{uid} — Usuario, Aluno, Instrutor e Admin. O ID é o uid do Firebase Auth. */
data class Usuario(
    @DocumentId val id: String = "",
    val nome: String = "",
    val email: String = "",
    val matricula: String = "",
    val papel: Papel = Papel.ALUNO,
    val telefone: String = "",
    val ativo: Boolean = true,
    val avisosLidos: List<String> = emptyList(),
    @ServerTimestamp val criadoEm: Timestamp? = null
)
