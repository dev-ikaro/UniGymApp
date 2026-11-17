package com.example.classesunigym.usuarios

import com.example.classesunigym.FormaPagamento
import com.example.classesunigym.Pagamento
import com.example.classesunigym.Treino

data class Aluno(
    override var id: Int,
    override var nome: String,
    override var email: String,
    override var senha: String,
    var matricula: String,
    var altura: Double,
    var peso: Double,
    var medidaBraco: Double,
    var medidaPeito: Double,
    var medidaCintura: Double,
    var pagamentos: List<Pagamento>,
    var formasPagamentos: List<FormaPagamento>,
    var treinos: List<Treino>
) : Usuario(id, nome, email, TipoUsuario.ALUNO, senha) {

    fun calcularIMC(): Double {
        return peso/(altura * altura)
    }
}