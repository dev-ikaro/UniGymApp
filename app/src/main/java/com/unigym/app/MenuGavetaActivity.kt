package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View

/**
 * Menu lateral (Figma: "Tela Padrão - Aluno" aberta). Mostra os itens de cada tipo de usuario:
 * aluno (Perfil, Transacoes, Professores, Modalidades, Aparelhos), professor (Inicio, Perfil, Aparelhos)
 * e admin (Perfil). "Sair" aparece para todos.
 */
class MenuGavetaActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_gaveta)

        val mostrar = when (Sessao.papel) {
            Papel.ALUNO -> setOf(R.id.gavPerfil, R.id.gavTransacoes, R.id.gavProfessores, R.id.gavModalidades, R.id.gavAparelhos)
            Papel.PROFESSOR -> setOf(R.id.gavInicio, R.id.gavPerfil, R.id.gavAparelhos)
            Papel.ADMIN -> setOf(R.id.gavPerfil)
        }
        listOf(R.id.gavInicio, R.id.gavPerfil, R.id.gavTransacoes, R.id.gavProfessores, R.id.gavModalidades, R.id.gavAparelhos)
            .forEach { findViewById<View>(it).visibility = if (it in mostrar) View.VISIBLE else View.GONE }

        fun abrir(id: Int, destino: Class<*>) =
            findViewById<View>(id).setOnClickListener { startActivity(Intent(this, destino)); fechar() }
        abrir(R.id.gavPerfil, PerfilActivity::class.java)
        abrir(R.id.gavTransacoes, TransacoesActivity::class.java)
        abrir(R.id.gavProfessores, ProfessoresActivity::class.java)
        abrir(R.id.gavModalidades, ModalidadesActivity::class.java)
        abrir(R.id.gavAparelhos, AparelhosActivity::class.java)
        findViewById<View>(R.id.gavInicio).setOnClickListener { NavBar.irParaInicio(this) }
        findViewById<View>(R.id.gavSair).setOnClickListener { NavBar.sair(this) }

        findViewById<View>(R.id.gavetaVoltar).setOnClickListener { fechar() }
        findViewById<View>(R.id.gavetaFundo).setOnClickListener { fechar() }
    }

    private fun fechar() {
        finish()
        @Suppress("DEPRECATION") overridePendingTransition(0, 0)
    }
}
