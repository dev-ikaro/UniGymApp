package com.unigym.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "Tela Professores". */
class ProfessoresActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_professores)
        NavBar.configurarTopo(this, voltar = true)
        AcademiaRepo.professores.let { lista ->
            findViewById<ViewGroup>(R.id.listaProfessores).preencher(R.layout.item_card, lista.indices.toList()) { v, i ->
                val p = lista[i]
                v.findViewById<TextView>(R.id.itemAvatar).text = p.nome.take(1)
                v.findViewById<TextView>(R.id.itemTitulo).text = p.nome
                v.findViewById<TextView>(R.id.itemSub).visibility = View.GONE
                v.findViewById<View>(R.id.itemChevron).visibility = View.VISIBLE
                v.setOnClickListener {
                    startActivity(Intent(this, ProfessorDetalhesActivity::class.java).putExtra("indice", i))
                }
            }
        }
    }

    override fun onResume() { super.onResume(); NavBar.atualizarBadge(this) }
}
