package com.unigym.app

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import java.util.Locale

/** Figma: "detalhes-aluno". */
class DetalhesAlunoActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_aluno)
        NavBar.configurarTopo(this, "Detalhes do aluno", voltar = true)
        NavBar.configurarAbasProf(this, NavBar.AbaProf.ALUNOS)

        val aluno = ProfRepo.alunos.firstOrNull { it.id == intent.getStringExtra("id") } ?: run { finish(); return }
        val br = Locale.forLanguageTag("pt-BR")
        findViewById<TextView>(R.id.alAvatar).apply {
            text = aluno.inicial
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(aluno.cor) }
        }
        findViewById<TextView>(R.id.alNome).text = aluno.nome
        findViewById<TextView>(R.id.alMatricula).text = "Matrícula ${aluno.matricula}"
        findViewById<TextView>(R.id.alIdade).text = "${aluno.idade} anos"
        findViewById<TextView>(R.id.alPeso).text = String.format(br, "%.0f kg", aluno.peso)
        findViewById<TextView>(R.id.alAltura).text = String.format(br, "%.2f m", aluno.altura)

        findViewById<TextView>(R.id.alMetaPct).text = "80%"
        findViewById<ProgressBar>(R.id.alMetaBarra).progress = 80
        findViewById<TextView>(R.id.alMetaTexto).text = "12 de 15 treinos concluídos · sequência de 4 semanas"
        findViewById<TextView>(R.id.alDeltaPeso).text = "↓ 2,4 kg"
        findViewById<TextView>(R.id.alDeltaCarga).text = "↑ 12%"

        findViewById<View>(R.id.btnFicha).setOnClickListener {
            startActivity(Intent(this, FichaTreinoActivity::class.java).putExtra("id", aluno.id))
        }
    }
}
