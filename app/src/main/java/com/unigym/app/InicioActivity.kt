package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView

/** Figma: "Aluno - Tela Inicial". */
class InicioActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio)
        NavBar.configurarTopo(this)
        NavBar.configurarAbas(this, NavBar.Aba.INICIO)

        val nome = Sessao.usuario?.nome ?: "nome do usuário"
        findViewById<TextView>(R.id.textOla).text = "Olá, $nome!"

        val treinos = AlunoRepo.treinosHoje
        findViewById<View>(R.id.textSemTreino).visibility = if (treinos.isEmpty()) View.VISIBLE else View.GONE
        findViewById<android.view.ViewGroup>(R.id.listaTreinoHoje).preencher(R.layout.item_treino_hoje, treinos) { v, t ->
            v.findViewById<TextView>(R.id.tTitulo).text = t.titulo
            v.findViewById<TextView>(R.id.tPartes).text = t.partes
            v.findViewById<TextView>(R.id.tReps).text = "Repetições : ${t.repeticoes}"
            v.findViewById<TextView>(R.id.tSeries).text = "Series: ${t.series}"
            v.findViewById<View>(R.id.btnPlay).setOnClickListener {
                startActivity(Intent(this, VideoActivity::class.java).putExtra("nome", t.titulo))
            }
        }

        findViewById<TextView>(R.id.textTreinosFeitos).text = "${AlunoRepo.treinosRealizados} / ${AlunoRepo.treinosMeta}"
        findViewById<ProgressBar>(R.id.progressoTreinos).progress = AlunoRepo.percentual
        findViewById<TextView>(R.id.textPercentual).text = "${AlunoRepo.percentual}%"

        findViewById<android.view.ViewGroup>(R.id.listaPagamentos).preencher(R.layout.item_dia_pagamento, AlunoRepo.pagamentos) { v, p ->
            v.findViewById<TextView>(R.id.pagData).text = p.data
            v.findViewById<TextView>(R.id.pagTitulo).text = p.titulo
            v.findViewById<ImageView>(R.id.pagIcone).setImageResource(
                when (p.situacao) { 0 -> R.drawable.ic_check; 1 -> R.drawable.ic_close; else -> R.drawable.ic_warning }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        NavBar.atualizarBadge(this)
    }
}
