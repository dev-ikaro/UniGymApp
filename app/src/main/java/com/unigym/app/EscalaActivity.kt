package com.unigym.app

import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "escala-trabalho". */
class EscalaActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_escala)
        NavBar.configurarTopo(this, "Escala")
        NavBar.configurarAbasProf(this, NavBar.AbaProf.ESCALA)
        findViewById<TextView>(R.id.textProf).text = Sessao.usuario?.nome ?: "Marcelo Andrade"
        findViewById<TextView>(R.id.textSemana).text = "Semana de 14 a 20 de setembro"
        findViewById<ViewGroup>(R.id.listaEscala).preencher(R.layout.item_escala, ProfRepo.escala) { v, d ->
            v.findViewById<TextView>(R.id.escDia).text = d.dia
            v.findViewById<TextView>(R.id.escHorario).apply {
                text = d.horario
                if (d.folga) setTextColor(getColor(R.color.azul_primario))
            }
        }
        findViewById<TextView>(R.id.textCarga).text = "Carga semanal: 40 horas"
    }
}
