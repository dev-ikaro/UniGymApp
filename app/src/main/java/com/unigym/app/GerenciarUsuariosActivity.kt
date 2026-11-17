package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView

/** Figma: "Admin - Gerenciar Usuários". */
class GerenciarUsuariosActivity : BaseActivity() {

    private var filtro: Papel? = null
    private var busca = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gerenciar_usuarios)
        NavBar.configurarTopo(this, "Gerenciar Usuários", voltar = true)
        NavBar.configurarAbasAdmin(this, false)

        findViewById<EditText>(R.id.etBusca).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { busca = s.toString().trim(); atualizar() }
        })
        findViewById<View>(R.id.filtroTodos).setOnClickListener { filtro = null; atualizar() }
        findViewById<View>(R.id.filtroAlunos).setOnClickListener { filtro = Papel.ALUNO; atualizar() }
        findViewById<View>(R.id.filtroProfessores).setOnClickListener { filtro = Papel.PROFESSOR; atualizar() }
        findViewById<View>(R.id.filtroAdmins).setOnClickListener { filtro = Papel.ADMIN; atualizar() }
    }

    override fun onResume() { super.onResume(); atualizar() }

    private fun atualizar() {
        listOf(R.id.filtroTodos to null, R.id.filtroAlunos to Papel.ALUNO,
            R.id.filtroProfessores to Papel.PROFESSOR, R.id.filtroAdmins to Papel.ADMIN).forEach { (id, p) ->
            findViewById<View>(id).setBackgroundResource(if (p == filtro) R.drawable.bg_chip_filtro_ativo else R.drawable.bg_chip_filtro)
        }
        val lista = UsuarioRepo.usuarios.filter {
            (filtro == null || it.papel == filtro) &&
                (busca.isEmpty() || it.nome.contains(busca, true) || it.matricula.contains(busca, true))
        }
        findViewById<View>(R.id.textSemUsuarios).visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        findViewById<ViewGroup>(R.id.listaUsuarios).preencher(R.layout.item_card, lista) { v, u ->
            v.findViewById<TextView>(R.id.itemAvatar).text = u.inicial
            v.findViewById<TextView>(R.id.itemTitulo).text = u.nome
            v.findViewById<TextView>(R.id.itemSub).text = u.subtitulo
            v.findViewById<View>(R.id.itemChevron).visibility = View.VISIBLE
            v.setOnClickListener {
                startActivity(Intent(this, DetalhesUsuarioActivity::class.java).putExtra("matricula", u.matricula))
            }
        }
    }
}
