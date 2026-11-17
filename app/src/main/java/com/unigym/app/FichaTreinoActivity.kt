package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/** Extra (existia no projeto do colega, nao esta no Figma): ficha de treino do aluno. */
class FichaTreinoActivity : BaseActivity() {

    private var aba = 0
    private var alunoId = ""
    private var carregou = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ficha_treino)
        NavBar.configurarTopo(this, "Ficha de Treino", voltar = true)
        NavBar.configurarAbasProf(this, NavBar.AbaProf.ALUNOS)
        alunoId = intent.getStringExtra("id").orEmpty()
        val aluno = ProfRepo.alunos.firstOrNull { it.id == alunoId }
        findViewById<TextView>(R.id.textAluno).text = aluno?.nome.orEmpty()
        listOf(R.id.abaA, R.id.abaB, R.id.abaC).forEachIndexed { i, id ->
            findViewById<View>(id).setOnClickListener { aba = i; atualizar() }
        }
        findViewById<View>(R.id.btnNovoExercicio).setOnClickListener {
            startActivity(Intent(this, NovoExercicioActivity::class.java).putExtra("treino", aba).putExtra("aluno", alunoId))
        }
    }

    override fun onResume() {
        super.onResume()
        if (!carregou) {
            Nuvem.carregarFicha(alunoId) { ok ->
                if (ok) { carregou = true; atualizar() } else toast("Não foi possível carregar a ficha")
            }
        } else atualizar()
    }

    private fun atualizar() {
        listOf(R.id.abaA, R.id.abaB, R.id.abaC).forEachIndexed { i, id ->
            findViewById<View>(id).setBackgroundResource(if (i == aba) R.drawable.bg_chip_filtro_ativo else R.drawable.bg_chip_filtro)
        }
        val treino = ProfRepo.treinosAluno.getOrNull(aba) ?: return
        findViewById<TextView>(R.id.textTituloTreino).text = "${treino.letra} · ${treino.titulo}"
        findViewById<ViewGroup>(R.id.listaExercicios).preencher(R.layout.item_exercicio_prof, treino.exercicios.toList()) { v, e ->
            v.findViewById<TextView>(R.id.exNome).text = e.nome
            v.findViewById<TextView>(R.id.exAparelho).text = e.aparelho
            v.findViewById<TextView>(R.id.exDetalhe).text =
                "${e.series}x${e.reps} · ${e.carga.toInt()} kg · descanso ${e.descanso}s"
            v.findViewById<View>(R.id.exRemover).setOnClickListener { treino.exercicios.remove(e); Nuvem.salvarFicha(alunoId); atualizar() }
        }
    }
}
