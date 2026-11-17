package com.unigym.app

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "Admin - Detalhes dos Usuários". */
class DetalhesUsuarioActivity : BaseActivity() {

    private var usuario: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_usuario)
        NavBar.configurarTopo(this, "Detalhes do Usuário", voltar = true)
        NavBar.configurarAbasAdmin(this, false)

        usuario = UsuarioRepo.porMatricula(intent.getStringExtra("matricula").orEmpty())
        if (usuario == null) { finish(); return }
        mostrar()

        findViewById<View>(R.id.btnEditarUsuario).setOnClickListener {
            val u = usuario ?: return@setOnClickListener
            dialogoCampos("Editar Usuário", listOf("Nome completo", "E-mail"), listOf(u.nome, u.email)) { v ->
                u.nome = v[0]; u.email = v[1]; mostrar(); Nuvem.salvarUsuario(u); toast("Usuário atualizado")
            }
        }
        findViewById<View>(R.id.btnDesativar).setOnClickListener {
            val u = usuario ?: return@setOnClickListener
            if (u.ativo) {
                AlertDialog.Builder(this)
                    .setTitle("Desativar usuário?")
                    .setMessage("Tem certeza que deseja desativar ${u.nome}? O usuário perderá o acesso ao app.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Desativar") { _, _ -> u.ativo = false; mostrar(); Nuvem.salvarUsuario(u); toast("Usuário desativado") }
                    .show()
            } else {
                u.ativo = true; mostrar(); Nuvem.salvarUsuario(u); toast("Usuário reativado")
            }
        }
    }

    private fun mostrar() {
        val u = usuario ?: return
        findViewById<TextView>(R.id.detAvatar).text = u.inicial
        findViewById<TextView>(R.id.detResumoNome).text = u.nome
        findViewById<TextView>(R.id.detResumoSub).text = u.subtitulo
        findViewById<TextView>(R.id.detNome).text = u.nome
        findViewById<TextView>(R.id.detEmail).text = u.email
        findViewById<TextView>(R.id.detMatricula).text = u.matricula
        findViewById<TextView>(R.id.detTipo).text = u.tipoTexto
        findViewById<TextView>(R.id.detStatus).text = u.statusTexto
        ((findViewById<ViewGroup>(R.id.btnDesativar)).getChildAt(0) as TextView).text =
            if (u.ativo) "Desativar Usuário" else "Reativar Usuário"
    }
}
