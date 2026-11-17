package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View

/** Tela "Cadastro Seleção Aluno/Funcionário ou Avulso". */
class CadastroTipoActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_tipo)
        findViewById<View>(R.id.btnAluno).setOnClickListener {
            startActivity(Intent(this, CadastroIdentActivity::class.java).putExtra("modo", "matricula"))
        }
        findViewById<View>(R.id.btnAvulso).setOnClickListener {
            startActivity(Intent(this, CadastroIdentActivity::class.java).putExtra("modo", "email"))
        }
    }
}
