package com.unigym.app

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/** Figma: "Admin - Gerenciar Horários". */
class GerenciarHorariosActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gerenciar_horarios)
        NavBar.configurarTopo(this, "Gerenciar Horários", voltar = true)
        NavBar.configurarAbasAdmin(this, false)
        findViewById<View>(R.id.btnAdicionar).setOnClickListener {
            dialogoCampos("Nova exceção", listOf("Dia ou período", "Horário (ex.: Das 8:00 - 12:00)"), textoOk = "Adicionar") { v ->
                val novo = ItemSimples(v[0], v[1]); AdminRepo.horarios.add(novo); Nuvem.salvarItem("horarios_funcionamento", novo); atualizar()
            }
        }
        atualizar()
    }

    private fun atualizar() {
        findViewById<ViewGroup>(R.id.listaHorariosFunc).preencher(R.layout.item_card, AdminRepo.horarios) { v, h ->
            v.findViewById<View>(R.id.itemAvatar).visibility = View.GONE
            v.findViewById<TextView>(R.id.itemTitulo).text = h.titulo
            v.findViewById<TextView>(R.id.itemSub).text = h.detalhe
            v.findViewById<View>(R.id.itemChevron).visibility = View.VISIBLE
            v.setOnClickListener {
                dialogoCampos("Editar horário", listOf("Dia ou período", "Horário"), listOf(h.titulo, h.detalhe)) { n ->
                    h.titulo = n[0]; h.detalhe = n[1]; Nuvem.salvarItem("horarios_funcionamento", h); atualizar()
                }
            }
        }
    }
}
