package com.example.classesunigym

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Pagamento(
    var id: Int,
    var descricao: Long,
    var valorBase: Double,
    var dataDeEmissao: LocalDate,
    var dataDeValidade: LocalDate,
    var dataDePagamento: LocalDate? = null,
    var temDescontoUnifor: Boolean = false,
    var formaPagamento: FormaPagamento,
    var foiPago: Boolean,
    var idAluno: Int
) {

    fun diasDeAtraso(): Long {
        val pagamento = dataDePagamento ?: return 0
        if (pagamento <= dataDeValidade) return 0
        return ChronoUnit.DAYS.between(dataDeValidade, pagamento)
    }
    fun definirMulta(): Double {
        if (diasDeAtraso() > 0) return 0.0
        return valorBase * 0.1
    }

    fun definirJuros(): Double {
        return (valorBase * 0.1) * diasDeAtraso()
    }

    fun definirDesconto(): Double {
        return if (temDescontoUnifor) valorBase * 0.1 else 0.0
    }

    fun definirValorFinal(): Double {
        return valorBase - definirDesconto() + definirJuros() + definirMulta()
    }

    fun estaPago() {
        foiPago = true
    }

}
