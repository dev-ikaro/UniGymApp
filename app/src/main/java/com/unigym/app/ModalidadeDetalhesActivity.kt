package com.unigym.app

import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "Tela Modalidades - Detalhes" (versao com Sábado e Domingo). */
class ModalidadeDetalhesActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_modalidade_detalhes)
        NavBar.configurarTopo(this, voltar = true)
        val m = AcademiaRepo.modalidades[intent.getIntExtra("indice", 0)]
        findViewById<TextView>(R.id.textNome).text = m.nome
        findViewById<TextView>(R.id.rotuloHorarios).text = "Horários"
        findViewById<TextView>(R.id.textValor).text = "Valor: ${m.valor}"
        findViewById<ViewGroup>(R.id.listaHorarios).preencher(R.layout.item_horario, m.horarios) { v, h ->
            v.findViewById<TextView>(R.id.horDia).text = h.first
            v.findViewById<TextView>(R.id.horValor).text = h.second
        }
    }
}
