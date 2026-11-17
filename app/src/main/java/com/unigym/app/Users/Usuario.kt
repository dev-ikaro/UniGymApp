package com.example.classesunigym.usuarios

open class Usuario(
    open var id: Int,
    open var nome: String,
    open var email: String,
    var tipo: TipoUsuario,
    open var senha: String
)