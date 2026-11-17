package com.unigym.app

import android.os.Bundle
import android.view.View
import android.widget.EditText

/** Extra (existia no projeto do colega, nao esta no Figma): formulario de novo exercicio. */
class NovoExercicioActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_novo_exercicio)
        NavBar.configurarTopo(this, "Novo Exercício", voltar = true)
        NavBar.configurarAbasProf(this, NavBar.AbaProf.ALUNOS)

        fun txt(id: Int) = findViewById<EditText>(id).text.toString().trim()
        findViewById<View>(R.id.btnSalvar).setOnClickListener {
            val nome = txt(R.id.etNome)
            if (nome.isEmpty()) {
                findViewById<View>(R.id.errNovoEx).visibility = View.VISIBLE
                return@setOnClickListener
            }
            val treino = ProfRepo.treinosAluno.getOrNull(intent.getIntExtra("treino", 0)) ?: return@setOnClickListener
            treino.exercicios.add(
                ExercicioProf(
                    nome, txt(R.id.etAparelho).ifEmpty { "Área livre" },
                    txt(R.id.etSeries).toIntOrNull() ?: 4, txt(R.id.etReps).toIntOrNull() ?: 12,
                    txt(R.id.etCarga).replace(',', '.').toDoubleOrNull() ?: 0.0, txt(R.id.etDescanso).toIntOrNull() ?: 60
                )
            )
            Nuvem.salvarFicha(intent.getStringExtra("aluno").orEmpty())
            toast("Exercício adicionado ao ${treino.letra}")
            finish()
        }
    }
}
