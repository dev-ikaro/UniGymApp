package com.example.classesunigym.usuarios

import com.example.classesunigym.Horario

data class Instrutor(
    override var id: Int,
    override var nome: String,
    override var email: String,
    override var senha: String,
    var alunos: List<Aluno>,
    var telefone: Int,
    var disponibilade: List<Horario>
) : Usuario(id, nome, email, TipoUsuario.INSTRUTOR, senha)
