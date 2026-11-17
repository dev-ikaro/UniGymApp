package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View

/** Tela "Conta Criada" (SUCESSO!!). */
class ContaCriadaActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conta_criada)
        findViewById<View>(R.id.btnVoltar).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        }
    }
}
