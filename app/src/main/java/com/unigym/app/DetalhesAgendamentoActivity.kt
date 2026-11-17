package com.unigym.app

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView

/** Extra (existia no projeto do colega, nao esta no Figma): detalhes de uma aula da agenda. */
class DetalhesAgendamentoActivity : BaseActivity() {

    private lateinit var id: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_agendamento)
        NavBar.configurarTopo(this, "Detalhes do Compromisso", voltar = true)
        NavBar.configurarAbasProf(this, NavBar.AbaProf.AGENDA)

        id = intent.getStringExtra("id") ?: "1"
        val c = ProfRepo.compromissos.firstOrNull { it.id == id } ?: run { finish(); return }
        id = c.id
        findViewById<TextView>(R.id.agTipo).text = c.tipo
        findViewById<TextView>(R.id.agHora).text = "${ProfRepo.nomesDias[c.dia]}, ${c.dia} de setembro · ${c.horario}"
        findViewById<TextView>(R.id.agAluno).text = "Aluno: ${c.aluno}"
        findViewById<TextView>(R.id.agLocal).text = "Local: ${c.local}"
        val obs = findViewById<EditText>(R.id.etObs)
        obs.setText(ProfRepo.observacoes[id].orEmpty())
        atualizarStatus()

        findViewById<View>(R.id.btnIniciar).setOnClickListener {
            ProfRepo.iniciadas.add(id); Nuvem.salvarAgendamento(id); atualizarStatus(); toast("Aula iniciada")
        }
        findViewById<View>(R.id.btnConcluir).setOnClickListener {
            ProfRepo.iniciadas.remove(id); ProfRepo.concluidas.add(id); Nuvem.salvarAgendamento(id); atualizarStatus(); toast("Aula concluída")
        }
        findViewById<View>(R.id.btnSalvarObs).setOnClickListener {
            ProfRepo.observacoes[id] = obs.text.toString().trim(); Nuvem.salvarAgendamento(id); toast("Observação salva")
        }
    }

    private fun atualizarStatus() {
        findViewById<TextView>(R.id.agStatus).text = when {
            id in ProfRepo.concluidas -> "Concluída"
            id in ProfRepo.iniciadas -> "Em andamento"
            else -> "Aguardando"
        }
    }
}
