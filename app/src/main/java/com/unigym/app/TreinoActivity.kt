package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView

/** Figma: "Aluno - Tela Treino" (dias da semana que abrem a lista de exercicios). */
class TreinoActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_treino)
        NavBar.configurarTopo(this)
        NavBar.configurarAbas(this, NavBar.Aba.TREINO)

        findViewById<ViewGroup>(R.id.listaDias).preencher(R.layout.item_dia_treino, AlunoRepo.dias) { v, dia ->
            v.findViewById<TextView>(R.id.diaNome).text = dia.nome
            val lista = v.findViewById<ViewGroup>(R.id.diaExercicios)
            val seta = v.findViewById<ImageView>(R.id.diaSeta)
            lista.preencher(R.layout.item_exercicio_aluno, dia.exercicios) { ev, nome ->
                ev.findViewById<TextView>(R.id.exNome).text = nome
                ev.setOnClickListener {
                    startActivity(Intent(this, VideoActivity::class.java).putExtra("nome", "$nome - ${dia.nome}"))
                }
            }
            fun abrir(aberto: Boolean) {
                lista.visibility = if (aberto) View.VISIBLE else View.GONE
                seta.setImageResource(if (aberto) R.drawable.ic_expand_less else R.drawable.ic_expand_more)
            }
            abrir(dia.nome.startsWith("Segunda"))
            v.findViewById<View>(R.id.diaCabecalho).setOnClickListener { abrir(lista.visibility != View.VISIBLE) }
        }
    }

    override fun onResume() {
        super.onResume()
        NavBar.atualizarBadge(this)
    }
}
