package com.unigym.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/** usuarios/{uid}/avaliacoes/{id} — AvaliacaoFisica (histórico para a tela Evolução). */
data class AvaliacaoFisica(
    @DocumentId val id: String = "",
    @ServerTimestamp val data: Timestamp? = null,
    val altura: Double? = null,         // metros
    val peso: Double? = null,           // kg
    val medidaBraco: Double? = null,    // cm
    val medidaPeito: Double? = null,    // cm
    val medidaCintura: Double? = null   // cm
) {
    fun imc(): Double? {
        val a = altura ?: return null
        val p = peso ?: return null
        return if (a > 0) p / (a * a) else null
    }
}
