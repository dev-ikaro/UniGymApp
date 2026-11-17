package com.unigym.app

import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "Tela Professor - Detalhes". */
class ProfessorDetalhesActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_professor_detalhes)
        NavBar.configurarTopo(this, voltar = true)
        val p = AcademiaRepo.professores[intent.getIntExtra("indice", 0)]
        findViewById<TextView>(R.id.textNome).text = p.nome
        findViewById<TextView>(R.id.textTelefone).text = p.telefone
        findViewById<TextView>(R.id.textEmail).text = p.email
        // so de segunda a sexta, como no Figma
        findViewById<ViewGroup>(R.id.listaHorarios).preencher(R.layout.item_horario, p.horarios.take(5)) { v, h ->
            v.findViewById<TextView>(R.id.horDia).text = h.first
            v.findViewById<TextView>(R.id.horValor).text = h.second
        }
    }
}
