package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView

/** Figma: "Tela Padrão - Admin" (5 atalhos). */
class AdminHomeActivity : BaseActivity() {

    private class Atalho(val icone: Int, val texto: String, val destino: Class<*>)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)
        NavBar.configurarTopo(this)
        NavBar.configurarAbasAdmin(this, true)

        val atalhos = listOf(
            Atalho(R.drawable.ic_f_users, "Gerenciar Usuários", GerenciarUsuariosActivity::class.java),
            Atalho(R.drawable.ic_exercise, "Gerenciar Treinos", GerenciarTreinosActivity::class.java),
            Atalho(R.drawable.ic_f_clock, "Gerenciar Horários", GerenciarHorariosActivity::class.java),
            Atalho(R.drawable.ic_f_bell, "Enviar Avisos", EnviarAvisosActivity::class.java),
            Atalho(R.drawable.ic_f_bar_chart, "Relatórios", RelatoriosActivity::class.java)
        )
        findViewById<ViewGroup>(R.id.listaAdmin).preencher(R.layout.item_admin_menu, atalhos) { v, a ->
            v.findViewById<ImageView>(R.id.admIcone).setImageResource(a.icone)
            v.findViewById<TextView>(R.id.admTexto).text = a.texto
            v.setOnClickListener { startActivity(Intent(this, a.destino)) }
        }
    }
}
