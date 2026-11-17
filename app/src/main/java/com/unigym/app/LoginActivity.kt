package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView

/**
 * Tela Login (Figma: "Tela Login" e "Tela Login (Erro)").
 * Entra pelo Firebase Authentication e baixa os dados do Firestore (Nuvem.kt).
 * Dica de professor: segurar o dedo na logo da Unifor popula o banco na 1a vez.
 */
class LoginActivity : BaseActivity() {

    private var ocupado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etMatricula = findViewById<EditText>(R.id.etMatricula)
        val etSenha = findViewById<EditText>(R.id.etSenha)
        val erro = findViewById<TextView>(R.id.errLogin)
        val btn = findViewById<TextView>(R.id.btnLogin)
        val textoBotao = btn.text
        etSenha.imeOptions = EditorInfo.IME_ACTION_DONE

        fun carregando(sim: Boolean) {
            ocupado = sim
            btn.isEnabled = !sim
            btn.text = if (sim) "Carregando..." else textoBotao
        }

        fun mostrarErro(msg: String) {
            carregando(false)
            erro.text = msg
            erro.visibility = View.VISIBLE
            etMatricula.setBackgroundResource(R.drawable.bg_campo_erro)
            etSenha.setBackgroundResource(R.drawable.bg_campo_erro)
        }

        fun entrar() {
            if (ocupado) return
            carregando(true)
            Nuvem.entrar(etMatricula.text.toString(), etSenha.text.toString(),
                ok = { NavBar.irParaInicio(this) },
                falha = { mostrarErro(it) })
        }

        // Sessao anterior ainda valida: entra direto, sem pedir senha.
        if (Nuvem.logado()) {
            carregando(true)
            Nuvem.retomarSessao(
                ok = { NavBar.irParaInicio(this) },
                falha = { carregando(false) })
        }

        btn.setOnClickListener { entrar() }
        etSenha.setOnEditorActionListener { _, acao, _ ->
            if (acao == EditorInfo.IME_ACTION_DONE) { entrar(); true } else false
        }
        findViewById<View>(R.id.btnEsqueci).setOnClickListener {
            startActivity(Intent(this, RecuperarEscolhaActivity::class.java)
                .putExtra("matricula", etMatricula.text.toString().trim()))
        }
        findViewById<View>(R.id.textCadastrar).setOnClickListener {
            startActivity(Intent(this, CadastroTipoActivity::class.java))
        }

        // Popular o banco (so na 1a vez, ou para restaurar os dados de exemplo)
        findViewById<View>(R.id.imgLogo).setOnLongClickListener {
            if (ocupado) return@setOnLongClickListener true
            carregando(true)
            toast("Populando o banco...")
            Nuvem.semear(
                progresso = { },
                fim = { _, msg -> carregando(false); toast(msg) })
            true
        }
    }
}
