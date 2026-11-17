package com.unigym.app

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat

/**
 * Barras UNICAS do app (superior e inferiores). Todas as telas chamam estas funcoes,
 * entao mudar um icone, um texto ou um destino aqui muda em todas as telas.
 * Layouts: view_top_bar, view_top_bar_prof, view_bottom_nav (aluno),
 * view_bottom_nav_admin e view_bottom_nav_prof.
 */
object NavBar {

    // ---------- Aluno: Inicio | Treino | Evolucao | Avisos ----------
    enum class Aba(
        val raiz: Int, val icone: Int, val rotulo: Int,
        val iconeAtivo: Int, val iconeInativo: Int,
        val destino: Class<out Activity>
    ) {
        INICIO(R.id.navProfAlunos, R.id.iconProfAlunos, R.id.labelProfAlunos, R.drawable.ic_home_f, R.drawable.ic_home_o, InicioActivity::class.java),
        TREINO(R.id.navProfAgenda, R.id.iconProfAgenda, R.id.labelProfAgenda, R.drawable.ic_exercise, R.drawable.ic_exercise, TreinoActivity::class.java),
        EVOLUCAO(R.id.navProfEscala, R.id.iconProfEscala, R.id.labelProfEscala, R.drawable.ic_analytics_f, R.drawable.ic_analytics_o, EvolucaoActivity::class.java),
        AVISOS(R.id.navAvisos, R.id.iconAvisos, R.id.labelAvisos, R.drawable.ic_alert_f, R.drawable.ic_alert_o, AvisosActivity::class.java)
    }

    /** Barra inferior do aluno. selecionada = null deixa todas desmarcadas. */
    fun configurarAbas(a: Activity, selecionada: Aba?) {
        Aba.values().forEach { aba ->
            val icone = a.findViewById<ImageView>(aba.icone)
            icone.setImageResource(if (aba == selecionada) aba.iconeAtivo else aba.iconeInativo)
            icone.alpha = 1f
            // So o icone da aba selecionada pisca (uma vez, rapido) ao abrir a tela
            if (aba == selecionada) {
                icone.alpha = 0.2f
                icone.animate().alpha(1f).setDuration(220).start()
            }
            a.findViewById<View>(aba.raiz).setOnClickListener { ir(a, aba.destino) }
        }
    }

    // ---------- Admin: Inicio | Mais ----------
    fun configurarAbasAdmin(a: Activity, inicioSelecionado: Boolean) {
        a.findViewById<ImageView>(R.id.iconAdminInicio).setImageResource(
            if (inicioSelecionado) R.drawable.ic_home_f else R.drawable.ic_home_o
        )
        a.findViewById<View>(R.id.navAdminInicio).setOnClickListener { ir(a, AdminHomeActivity::class.java) }
        a.findViewById<View>(R.id.navAdminMais).setOnClickListener { abrirMenu(a) }
    }

    // ---------- Professor: Alunos | Agenda | Escala ----------
    enum class AbaProf(val raiz: Int, val icone: Int, val rotulo: Int, val destino: Class<out Activity>) {
        ALUNOS(R.id.navProfAlunos, R.id.iconProfAlunos, R.id.labelProfAlunos, MeusAlunosActivity::class.java),
        AGENDA(R.id.navProfAgenda, R.id.iconProfAgenda, R.id.labelProfAgenda, AgendaActivity::class.java),
        ESCALA(R.id.navProfEscala, R.id.iconProfEscala, R.id.labelProfEscala, EscalaActivity::class.java)
    }

    fun configurarAbasProf(a: Activity, selecionada: AbaProf?) {
        AbaProf.values().forEach { aba ->
            val cor = ContextCompat.getColor(a, if (aba == selecionada) R.color.azul_primario else R.color.cinza_slate)
            a.findViewById<ImageView>(aba.icone).setColorFilter(cor)
            a.findViewById<TextView>(aba.rotulo).apply {
                setTextColor(cor)
                setTypeface(typeface, if (aba == selecionada) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
            }
            a.findViewById<View>(aba.raiz).setOnClickListener { ir(a, aba.destino) }
        }
    }

    // ---------- Barra superior ----------
    /**
     * Barra azul de cima: menu (ou voltar), titulo opcional e sino de avisos.
     * Serve para view_top_bar (aluno/admin) e view_top_bar_prof (professor).
     */
    fun configurarTopo(a: Activity, titulo: String = "", voltar: Boolean = false) {
        a.findViewById<TextView>(R.id.topBarTitle).text = titulo
        val botao = a.findViewById<ImageButton>(R.id.topBarMenu)
        if (voltar) {
            botao.setImageResource(R.drawable.ic_arrow_back)
            botao.contentDescription = "Voltar"
            botao.setOnClickListener { a.finish() }
        } else {
            botao.setImageResource(R.drawable.ic_menu)
            botao.contentDescription = "Menu"
            botao.setOnClickListener { abrirMenu(a) }
        }
        a.findViewById<ImageButton>(R.id.topBarBell).setOnClickListener {
            val destino = if (Sessao.papel == Papel.ADMIN) EnviarAvisosActivity::class.java else AvisosActivity::class.java
            if (a.javaClass != destino) a.startActivity(Intent(a, destino))
        }
        atualizarBadge(a)
    }

    /** Bolinha vermelha com o numero de avisos nao lidos (so para o aluno). */
    fun atualizarBadge(a: Activity) {
        val badge = a.findViewById<TextView>(R.id.topBarBadge) ?: return
        val n = if (Sessao.papel == Papel.ALUNO) AvisoRepo.naoLidos else 0
        badge.text = n.toString()
        badge.visibility = if (n > 0) View.VISIBLE else View.GONE
    }

    fun abrirMenu(a: Activity) {
        a.startActivity(Intent(a, MenuGavetaActivity::class.java))
        @Suppress("DEPRECATION") a.overridePendingTransition(0, 0)
    }

    /** Vai para uma tela sem empilhar copias dela. */
    fun ir(a: Activity, destino: Class<out Activity>) {
        if (a.javaClass == destino) return
        a.startActivity(
            Intent(a, destino).addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
        )
        @Suppress("DEPRECATION") a.overridePendingTransition(0, 0)
    }

    /** Primeira tela de cada tipo de usuario (apaga o historico). */
    fun irParaInicio(a: Activity) {
        val destino = when (Sessao.papel) {
            Papel.ALUNO -> InicioActivity::class.java
            Papel.PROFESSOR -> ProfInicioActivity::class.java
            Papel.ADMIN -> AdminHomeActivity::class.java
        }
        a.startActivity(Intent(a, destino).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }

    fun sair(a: Activity) {
        Nuvem.sair()
        a.startActivity(Intent(a, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }
}
