package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "agenda". */
class AgendaActivity : BaseActivity() {

    private var diaSelecionado = ProfRepo.diaDeHoje

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agenda)
        NavBar.configurarTopo(this, "Agenda")
        NavBar.configurarAbasProf(this, NavBar.AbaProf.AGENDA)
        findViewById<TextView>(R.id.textMes).text = "Setembro 2026"
    }

    override fun onResume() { super.onResume(); atualizar() }

    private fun atualizar() {
        findViewById<ViewGroup>(R.id.listaDiasSemana).preencher(R.layout.item_dia_agenda, ProfRepo.dias) { v, d ->
            v.findViewById<TextView>(R.id.diaLetra).text = d.letra
            val num = v.findViewById<TextView>(R.id.diaNumero)
            num.text = d.numero.toString()
            if (d.numero == diaSelecionado) {
                num.setBackgroundResource(R.drawable.bg_dia_ativo)
                num.setTextColor(getColor(R.color.branco))
            }
            v.setOnClickListener { diaSelecionado = d.numero; atualizar() }
        }
        val aulas = ProfRepo.compromissos.filter { it.dia == diaSelecionado }.sortedBy { it.horario }
        val nomeDia = ProfRepo.nomesDias[diaSelecionado] ?: ""
        findViewById<TextView>(R.id.textDiaSelecionado).text =
            "$nomeDia, $diaSelecionado de setembro · ${aulas.size} ${if (aulas.size == 1) "aula" else "aulas"}"
        findViewById<View>(R.id.textSemCompromissos).visibility = if (aulas.isEmpty()) View.VISIBLE else View.GONE
        findViewById<ViewGroup>(R.id.listaCompromissos).preencher(R.layout.item_compromisso, aulas) { v, c ->
            v.findViewById<TextView>(R.id.cmpHora).text = c.horario
            v.findViewById<TextView>(R.id.cmpTipo).text = c.tipo
            v.findViewById<TextView>(R.id.cmpDetalhe).text = "Aluno: ${c.aluno} · ${c.local}"
            v.setOnClickListener {
                startActivity(Intent(this, DetalhesAgendamentoActivity::class.java).putExtra("id", c.id))
            }
        }
    }
}
