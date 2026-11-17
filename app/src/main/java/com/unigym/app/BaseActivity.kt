package com.unigym.app

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Base de todas as telas: liga o modo tela cheia e ajusta os espacos da barra de status
 * e da barra de navegacao do Android, para a barra azul de cima e a barra inferior
 * ficarem sempre iguais em todas as telas.
 */
abstract class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        aplicarInsets()
    }

    private fun aplicarInsets() {
        val raiz = findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val topBar: View? = findViewById(R.id.topBar) ?: findViewById(R.id.topBarProf)
        val painel: View? = findViewById(R.id.gavetaPainel)
        val navBar: View? = findViewById(R.id.bottomNav) ?: findViewById(R.id.bottomNavAdmin) ?: findViewById(R.id.bottomNavProf)

        // Icones da barra de status: claros quando ha barra azul no topo, escuros nas telas claras
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
            topBar == null && painel == null

        ViewCompat.setOnApplyWindowInsetsListener(raiz) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            val tecladoAberto = teclado > 0
            v.setPadding(
                barras.left,
                if (topBar != null || painel != null) 0 else barras.top,
                barras.right,
                when {
                    tecladoAberto -> teclado
                    navBar != null || painel != null -> 0
                    else -> barras.bottom
                }
            )
            topBar?.setPadding(0, barras.top, 0, 0)
            painel?.setPadding(0, barras.top, 0, barras.bottom)
            navBar?.setPadding(0, 0, 0, if (tecladoAberto) 0 else barras.bottom)
            insets
        }
    }
}
