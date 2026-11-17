package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView

/**
 * Tela "Criar/Redefinir Senha". Extras:
 *  modo = "criar" (cadastro novo) ou "redefinir" (recuperar acesso)
 *  tipo = "aluno" ou "avulso" (so no cadastro)
 *  identificador = matricula ou e-mail informado antes
 */
class CriarSenhaActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_criar_senha)

        val redefinir = intent.getStringExtra("modo") == "redefinir"
        val identificador = intent.getStringExtra("identificador").orEmpty()
        val etSenha = findViewById<EditText>(R.id.etSenha)
        val etConfirma = findViewById<EditText>(R.id.etConfirma)
        val errSenha = findViewById<TextView>(R.id.errSenha)
        val errConfirma = findViewById<TextView>(R.id.errConfirma)

        fun erro(texto: String?) {
            for ((et, err) in listOf(etSenha to errSenha, etConfirma to errConfirma)) {
                err.text = texto ?: err.text
                err.visibility = if (texto != null) View.VISIBLE else View.INVISIBLE
                et.setBackgroundResource(if (texto != null) R.drawable.bg_campo_erro else R.drawable.bg_campo)
            }
        }

        findViewById<View>(R.id.btnFinalizar).setOnClickListener {
            val senha = etSenha.text.toString()
            val confirma = etConfirma.text.toString()
            when {
                !SenhaRegras.valida(senha) -> erro("Senha não atende aos requisitos mínimos")
                senha != confirma -> erro("As senhas não correspondem")
                else -> {
                    erro(null)
                    if (redefinir) {
                        // A redefinicao e feita por e-mail do Firebase (RecuperarEscolhaActivity).
                        startActivity(Intent(this, LoginActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                    } else {
                        val avulso = intent.getStringExtra("tipo") == "avulso"
                        val nome = if (avulso) identificador.substringBefore("@").replaceFirstChar { it.uppercase() }
                                   else "Aluno $identificador"
                        val novo = Usuario(
                            nome = nome,
                            email = if (avulso) identificador else "$identificador@edu.unifor.br",
                            matricula = identificador,
                            papel = Papel.ALUNO, senha = senha, avulso = avulso,
                            cadastro = java.time.LocalDate.now()
                                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        )
                        val btn = findViewById<View>(R.id.btnFinalizar)
                        btn.isEnabled = false
                        Nuvem.cadastrar(novo,
                            ok = { startActivity(Intent(this, ContaCriadaActivity::class.java)) },
                            falha = { msg ->
                                btn.isEnabled = true
                                if (msg == "JA_CADASTRADO") {
                                    toast(if (avulso) "Email já cadastrado" else "Matrícula já cadastrada")
                                } else erro(msg)
                            })
                    }
                }
            }
        }
    }
}
