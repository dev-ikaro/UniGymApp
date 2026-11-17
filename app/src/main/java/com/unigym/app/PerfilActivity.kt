package com.unigym.app

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText

/** Figma: "Tela Usuário - Perfil" (visualizacao) e a versao de edicao (Cancelar / Salvar). */
class PerfilActivity : BaseActivity() {

    private lateinit var nome: EditText
    private lateinit var email: EditText
    private lateinit var telefone: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)
        NavBar.configurarTopo(this, voltar = true)

        val u = Sessao.usuario ?: return
        nome = findViewById(R.id.etNome)
        email = findViewById(R.id.etEmail)
        telefone = findViewById(R.id.etTelefone)
        findViewById<EditText>(R.id.etMatricula).setText(u.matricula)
        findViewById<EditText>(R.id.etCadastro).setText(u.cadastro)

        fun preencher() {
            nome.setText(u.nome); email.setText(u.email); telefone.setText(u.telefone)
        }
        fun editar(ligado: Boolean) {
            listOf(email, telefone, nome).forEach {
                it.isEnabled = ligado
                it.setBackgroundResource(if (ligado) R.drawable.bg_campo else android.R.color.transparent)
            }
            findViewById<View>(R.id.btnEditar).visibility = if (ligado) View.GONE else View.VISIBLE
            findViewById<View>(R.id.linhaEdicao).visibility = if (ligado) View.VISIBLE else View.GONE
        }
        preencher()
        findViewById<View>(R.id.btnEditar).setOnClickListener { editar(true) }
        findViewById<View>(R.id.btnCancelar).setOnClickListener { preencher(); editar(false) }
        findViewById<View>(R.id.btnSalvar).setOnClickListener {
            val n = nome.text.toString().trim()
            val e = email.text.toString().trim()
            val t = telefone.text.toString().trim()
            when {
                n.isEmpty() -> toast("Informe o nome")
                !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> toast("Email inválido")
                t.isEmpty() -> toast("Informe o telefone")
                else -> { u.nome = n; u.email = e; u.telefone = t; Nuvem.salvarUsuario(u); editar(false); toast("Perfil atualizado!") }
            }
        }
    }
}
