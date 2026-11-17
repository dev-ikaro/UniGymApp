package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView

/** Figma: "Aluno - Tela Evolução". */
class EvolucaoActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_evolucao)
        NavBar.configurarTopo(this)
        NavBar.configurarAbas(this, NavBar.Aba.EVOLUCAO)
        findViewById<View>(R.id.btnEditar).setOnClickListener {
            startActivity(Intent(this, EditarEvolucaoActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        findViewById<TextView>(R.id.textIMC).text = DadosRepo.imcTexto()
        findViewById<TextView>(R.id.textAltura).text = DadosRepo.alturaLinha()
        findViewById<TextView>(R.id.textPeso).text = DadosRepo.pesoLinha()
        findViewById<TextView>(R.id.textBraco).text = DadosRepo.bracoLinha()
        findViewById<TextView>(R.id.textPeito).text = DadosRepo.peitoLinha()
        findViewById<TextView>(R.id.textCintura).text = DadosRepo.cinturaLinha()
        NavBar.atualizarBadge(this)
    }
}
