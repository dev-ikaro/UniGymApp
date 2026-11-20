package com.unigym.app.data

import com.google.firebase.firestore.DocumentId

/** escala/{instrutorId_dia} — DisponibilidadeInstrutor. */
data class Escala(
    @DocumentId val id: String = "",
    val instrutorId: String = "",
    val dia: String = "",              // "Segunda", "Terça"...
    val horaInicio: String = "",       // "08:00"
    val horaTermino: String = "",      // "12:00"
    val folga: Boolean = false
)
