package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "Tela Modalidades". */
class ModalidadesActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_modalidades)
        NavBar.configurarTopo(this, voltar = true)
        val lista = AcademiaRepo.modalidades
        findViewById<ViewGroup>(R.id.listaModalidades).preencher(R.layout.item_card, lista.indices.toList()) { v, i ->
            v.findViewById<View>(R.id.itemAvatar).visibility = View.GONE
            v.findViewById<TextView>(R.id.itemTitulo).text = lista[i].nome
            v.findViewById<TextView>(R.id.itemSub).visibility = View.GONE
            v.findViewById<View>(R.id.itemChevron).visibility = View.VISIBLE
            v.setOnClickListener {
                startActivity(Intent(this, ModalidadeDetalhesActivity::class.java).putExtra("indice", i))
            }
        }
    }

    override fun onResume() { super.onResume(); NavBar.atualizarBadge(this) }
}
