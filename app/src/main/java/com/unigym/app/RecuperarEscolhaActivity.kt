package com.unigym.app

import android.os.Bundle
import android.view.View

/**
 * Tela "Escolher meio de recuperação".
 * O Firebase Authentication envia um e-mail com o link para criar nova senha.
 * Funciona para contas cadastradas com e-mail real (aluno avulso). Para matricula
 * ("2526133@unigym.app") nao existe caixa de e-mail: o admin redefine pelo console.
 */
class RecuperarEscolhaActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar_escolha)
        val login = intent.getStringExtra("matricula").orEmpty()

        fun enviar() {
            when {
                login.isBlank() -> toast("Digite sua matrícula ou e-mail na tela de login primeiro")
                !login.contains('@') -> toast("Contas por matrícula não têm e-mail: procure a administração da academia")
                else -> Nuvem.recuperarSenha(login) { ok ->
                    toast(if (ok) "Enviamos um link de redefinição para $login" else "Não foi possível enviar o e-mail")
                }
            }
        }
        findViewById<View>(R.id.btnEmail).setOnClickListener { enviar() }
        findViewById<View>(R.id.btnSms).setOnClickListener { toast("SMS indisponível. Use a recuperação por e-mail.") }
    }
}
