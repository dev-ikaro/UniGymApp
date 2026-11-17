package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.TextView

/**
 * Telas "Matrícula Unifor" (aluno/funcionário) e "Matrícula" com e-mail (avulso).
 * O mesmo layout serve para as duas; o extra "modo" escolhe os textos.
 */
class CadastroIdentActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_ident)

        val porEmail = intent.getStringExtra("modo") == "email"
        val titulo = findViewById<TextView>(R.id.caixaTitulo)
        val et1 = findViewById<EditText>(R.id.etValor)
        val et2 = findViewById<EditText>(R.id.etConfirma)
        val err1 = findViewById<TextView>(R.id.errValor)
        val err2 = findViewById<TextView>(R.id.errConfirma)

        if (porEmail) {
            titulo.text = "Informe seu email:"
            et1.hint = "Email"
            et2.hint = "Confirme o Email"
            val tipo = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            et1.inputType = tipo
            et2.inputType = tipo
        }

        fun marcar(et: EditText, err: TextView, texto: String?) {
            err.text = texto ?: err.text
            err.visibility = if (texto != null) View.VISIBLE else View.INVISIBLE
            et.setBackgroundResource(if (texto != null) R.drawable.bg_campo_erro else R.drawable.bg_campo)
        }

        findViewById<View>(R.id.btnProximo).setOnClickListener {
            val v1 = et1.text.toString().trim()
            val v2 = et2.text.toString().trim()
            val valido = if (porEmail) Patterns.EMAIL_ADDRESS.matcher(v1).matches() else v1.matches(Regex("\\d{7}"))

            marcar(et1, err1, when {
                !valido -> if (porEmail) "Email inválido" else "Matrícula inválida"
                else -> null
            })
            val diferente = v1 != v2
            marcar(et2, err2, when {
                porEmail && !Patterns.EMAIL_ADDRESS.matcher(v2).matches() -> "Email inválido"
                !porEmail && !v2.matches(Regex("\\d{7}")) -> "Matrícula inválida"
                diferente -> if (porEmail) "Os emails não correspondem" else "As matrículas não correspondem"
                else -> null
            })

            if (err1.visibility != View.VISIBLE && err2.visibility != View.VISIBLE) {
                startActivity(Intent(this, CriarSenhaActivity::class.java)
                    .putExtra("modo", "criar")
                    .putExtra("tipo", if (porEmail) "avulso" else "aluno")
                    .putExtra("identificador", v1))
            }
        }
    }
}
