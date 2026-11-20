package com.unigym.app.data

import com.google.firebase.firestore.DocumentId

/** professores/{uid} — perfil público do instrutor (tela Professores). Mesmo uid do usuário. */
data class Professor(
    @DocumentId val id: String = "",
    val nome: String = "",
    val telefone: String = "",
    val email: String = "",
    val especialidade: String = ""
)
