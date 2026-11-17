package com.unigym.app

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView

/** Figma: "Admin - Gerenciar Treinos". */
class GerenciarTreinosActivity : BaseActivity() {

    private var busca = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gerenciar_treinos)
        NavBar.configurarTopo(this, "Gerenciar Treinos", voltar = true)
        NavBar.configurarAbasAdmin(this, false)
        findViewById<EditText>(R.id.etBusca).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { busca = s.toString().trim(); atualizar() }
        })
        findViewById<View>(R.id.btnAdicionar).setOnClickListener {
            dialogoCampos("Novo treino padrão", listOf("Nome do treino", "Descrição"), textoOk = "Adicionar") { v ->
                val novo = ItemSimples(v[0], v[1]); AdminRepo.treinos.add(novo); Nuvem.salvarItem("treinos_padrao", novo); atualizar()
            }
        }
        atualizar()
    }

    private fun atualizar() {
        val lista = AdminRepo.treinos.filter { busca.isEmpty() || it.titulo.contains(busca, true) }
        findViewById<ViewGroup>(R.id.listaTreinos).preencher(R.layout.item_card, lista) { v, t ->
            v.findViewById<View>(R.id.itemAvatar).visibility = View.GONE
            v.findViewById<TextView>(R.id.itemTitulo).text = t.titulo
            v.findViewById<TextView>(R.id.itemSub).text = t.detalhe
            v.findViewById<View>(R.id.itemChevron).visibility = View.VISIBLE
            v.setOnClickListener {
                dialogoCampos("Editar treino", listOf("Nome do treino", "Descrição"), listOf(t.titulo, t.detalhe)) { n ->
                    t.titulo = n[0]; t.detalhe = n[1]; Nuvem.salvarItem("treinos_padrao", t); atualizar()
                }
            }
        }
    }
}
