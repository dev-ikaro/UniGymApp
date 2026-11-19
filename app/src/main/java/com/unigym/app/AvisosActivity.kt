package com.unigym.app

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Figma: "Tela Central de Eventos - Aluno" (central de avisos). */
class AvisosActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_avisos)
        val aluno = Sessao.papel == Papel.ALUNO
        NavBar.configurarTopo(this, voltar = !aluno)
        if (aluno) NavBar.configurarAbas(this, NavBar.Aba.AVISOS)
        else findViewById<View>(R.id.bottomNav).visibility = View.GONE
    }

    override fun onResume() {
        super.onResume()
        val avisos = AvisoRepo.avisos
        findViewById<View>(R.id.textSemAvisos).visibility = if (avisos.isEmpty()) View.VISIBLE else View.GONE
        findViewById<ViewGroup>(R.id.listaAvisos).preencher(R.layout.item_card, avisos) { v, a ->
            v.findViewById<View>(R.id.itemAvatar).visibility = View.GONE
            v.findViewById<TextView>(R.id.itemTitulo).text = a.titulo
            v.findViewById<TextView>(R.id.itemSub).text = a.mensagem

            val tvData = v.findViewById<TextView>(R.id.itemValor)
            val timestamp = if (a.criadoEm > 0) a.criadoEm else System.currentTimeMillis()
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            tvData.text = sdf.format(Date(timestamp))
            tvData.textSize = 12f
            tvData.setTextColor(v.context.getColor(R.color.texto_secundario))
            tvData.visibility = View.VISIBLE
        }
        AvisoRepo.marcarTodosLidos()
        Nuvem.salvarLidos()
        NavBar.atualizarBadge(this)
    }
}
