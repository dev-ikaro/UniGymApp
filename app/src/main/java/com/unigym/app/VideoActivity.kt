package com.unigym.app

import android.os.Bundle
import android.view.View
import android.widget.TextView

/** Figma: "Video" (tela do video do exercicio). Ainda sem arquivo de video: mostra o espaco do player. */
class VideoActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video)
        NavBar.configurarTopo(this, voltar = true)
        findViewById<TextView>(R.id.textNome).text = intent.getStringExtra("nome") ?: "Exercício"
        findViewById<TextView>(R.id.textDescricao).text = "Vídeo demonstrativo do exercício."
        findViewById<View>(R.id.boxVideo).setOnClickListener { toast("Vídeo em breve") }
    }
}
