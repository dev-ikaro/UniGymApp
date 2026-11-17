package com.unigym.app

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "Tela Padrão - Transações". */
class TransacoesActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transacoes)
        NavBar.configurarTopo(this, voltar = true)
        findViewById<ViewGroup>(R.id.listaTransacoes).preencher(R.layout.item_card, AlunoRepo.transacoes) { v, t ->
            v.findViewById<TextView>(R.id.itemAvatar).text = t.first.take(1)
            v.findViewById<TextView>(R.id.itemTitulo).text = t.first
            v.findViewById<TextView>(R.id.itemSub).visibility = View.GONE
            v.findViewById<TextView>(R.id.itemValor).apply { text = t.second; visibility = View.VISIBLE }
        }
    }
}
