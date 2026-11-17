package com.unigym.app

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView

/** Figma: "meus-alunos". */
class MeusAlunosActivity : BaseActivity() {

    private var busca = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meus_alunos)
        NavBar.configurarTopo(this, "Meus alunos")
        NavBar.configurarAbasProf(this, NavBar.AbaProf.ALUNOS)
        findViewById<EditText>(R.id.etBusca).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { busca = s.toString().trim(); atualizar() }
        })
        atualizar()
    }

    private fun atualizar() {
        findViewById<TextView>(R.id.textContagem).text = "${ProfRepo.totalAlunos} alunos vinculados a você"
        val lista = ProfRepo.alunos.filter { busca.isEmpty() || it.nome.contains(busca, true) || it.matricula.contains(busca) }
        findViewById<ViewGroup>(R.id.listaAlunos).preencher(R.layout.item_aluno, lista) { v, a ->
            v.findViewById<TextView>(R.id.alAvatar).apply {
                text = a.inicial
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(a.cor) }
            }
            v.findViewById<TextView>(R.id.alNome).text = a.nome
            v.findViewById<TextView>(R.id.alSub).text = "Matrícula ${a.matricula} · ${a.objetivo}"
            v.setOnClickListener {
                startActivity(Intent(this, DetalhesAlunoActivity::class.java).putExtra("id", a.id))
            }
        }
    }
}
