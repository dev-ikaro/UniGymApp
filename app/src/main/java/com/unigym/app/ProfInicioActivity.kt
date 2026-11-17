package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Figma: "inicio" (professor). */
class ProfInicioActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prof_inicio)
        NavBar.configurarTopo(this, "Início")
        NavBar.configurarAbasProf(this, null)

        val nome = Sessao.usuario?.primeiroNome ?: "Marcelo"
        findViewById<TextView>(R.id.textOla).text = "Olá, professor $nome!"
        val agora = LocalDateTime.now()
        val dia = agora.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Locale.forLanguageTag("pt-BR"))
        findViewById<TextView>(R.id.textDataHora).text =
            dia.replaceFirstChar { it.uppercase() } + ", " + agora.format(DateTimeFormatter.ofPattern("HH:mm"))

        val proxima = ProfRepo.compromissos.firstOrNull()
        if (proxima != null) {
            findViewById<TextView>(R.id.textHoraAula).text = proxima.horario
            findViewById<TextView>(R.id.textEmBreve).text = "em breve"
            findViewById<TextView>(R.id.textTipoAula).text = proxima.tipo
            findViewById<TextView>(R.id.textDetalheAula).text = "Aluno: ${proxima.aluno} · ${proxima.local}"
            findViewById<View>(R.id.cardProximaAula).setOnClickListener {
                startActivity(Intent(this, DetalhesAgendamentoActivity::class.java).putExtra("id", proxima.id))
            }
        } else {
            findViewById<TextView>(R.id.textHoraAula).text = "--:--"
            findViewById<TextView>(R.id.textEmBreve).text = ""
            findViewById<TextView>(R.id.textTipoAula).text = "Nenhum compromisso"
            findViewById<TextView>(R.id.textDetalheAula).text = ""
        }
        findViewById<TextView>(R.id.numAulas).text = ProfRepo.compromissos.size.toString()
        findViewById<TextView>(R.id.numAlunos).text = ProfRepo.totalAlunos.toString()
        findViewById<View>(R.id.btnMeusAlunos).setOnClickListener {
            startActivity(Intent(this, MeusAlunosActivity::class.java))
        }
    }
}
