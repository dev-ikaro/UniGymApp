package com.example.classesunigym.usuarios

data class Admin(
    override var id: Int,
    override var nome: String,
    override var email: String,
    override var senha: String,
) : Usuario(id, nome, email, TipoUsuario.ADMIN, senha)
