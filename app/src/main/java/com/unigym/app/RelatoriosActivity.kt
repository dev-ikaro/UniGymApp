package com.unigym.app

import android.os.Bundle
import android.view.View
import android.widget.TextView

/** Figma: "Admin - Relatórios". Numeros de exemplo (ainda sem servidor). */
class RelatoriosActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_relatorios)
        NavBar.configurarTopo(this, "Relatórios", voltar = true)
        NavBar.configurarAbasAdmin(this, false)

        findViewById<PieChartView>(R.id.graficoPizza).valores =
            listOf(AdminRepo.alunos.toFloat(), AdminRepo.professores.toFloat(), AdminRepo.avulsos.toFloat())
        findViewById<TextView>(R.id.numAlunos).text = AdminRepo.alunos.toString()
        findViewById<TextView>(R.id.numProfessores).text = AdminRepo.professores.toString()
        findViewById<TextView>(R.id.numAvulsos).text = AdminRepo.avulsos.toString()
        findViewById<TextView>(R.id.valAlunos).text = "${AdminRepo.alunos} ALUNOS"
        findViewById<TextView>(R.id.valAcessos).text = "${AdminRepo.acessos} ACESSOS"
        findViewById<TextView>(R.id.valNovos).text = "${AdminRepo.novosAlunos} NOVOS ALUNOS"
        findViewById<TextView>(R.id.valProfs).text = "${AdminRepo.professores} PROFESSORES"

        listOf(R.id.btnDetalhado, R.id.relAlunos, R.id.relAcessos, R.id.relNovos, R.id.relProfs).forEach {
            findViewById<View>(it).setOnClickListener { toast("Relatório detalhado em breve") }
        }
    }
}
