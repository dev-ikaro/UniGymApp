package com.unigym.app

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView

/** Figma: "Tela Padrão - Aparelhos" e "Aparelhos / Filtro" (Tipo > Cardio/Força, Status > Disponível/Indisponível). */
class AparelhosActivity : BaseActivity() {

    private var tipo: String? = null
    private var subtipo: String? = null
    private var disponivel: Boolean? = null
    private var busca = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_aparelhos)
        NavBar.configurarTopo(this, voltar = true)

        findViewById<EditText>(R.id.etPesquisar).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { busca = s.toString().trim(); atualizar() }
        })

        findViewById<View>(R.id.chipTipo).setOnClickListener { v ->
            val menu = PopupMenu(this, v)
            val cardio = menu.menu.addSubMenu("Cardio")
            cardio.add("Todos os cardios")
            cardio.add("Bicicleta")
            cardio.add("Esteira")
            menu.menu.add("Força")
            menu.setOnMenuItemClickListener { item ->
                when (item.title.toString()) {
                    "Força" -> { tipo = "Força"; subtipo = null }
                    "Todos os cardios" -> { tipo = "Cardio"; subtipo = null }
                    else -> { tipo = "Cardio"; subtipo = item.title.toString() }
                }
                atualizar(); true
            }
            menu.show()
        }
        findViewById<View>(R.id.chipStatus).setOnClickListener { v ->
            val menu = PopupMenu(this, v)
            menu.menu.add("Disponível")
            menu.menu.add("Indisponível")
            menu.setOnMenuItemClickListener { item ->
                disponivel = item.title.toString() == "Disponível"
                atualizar(); true
            }
            menu.show()
        }
        findViewById<View>(R.id.chipLimpar).setOnClickListener {
            tipo = null; subtipo = null; disponivel = null; atualizar()
        }
        atualizar()
    }

    private fun atualizar() {
        findViewById<TextView>(R.id.chipTipoTexto).text = subtipo ?: tipo ?: "Tipo"
        findViewById<TextView>(R.id.chipStatusTexto).text =
            when (disponivel) { true -> "Disponível"; false -> "Indisponível"; null -> "Status" }
        findViewById<View>(R.id.chipTipo).setBackgroundResource(if (tipo != null) R.drawable.bg_chip_ativo else R.drawable.bg_chip)
        findViewById<View>(R.id.chipStatus).setBackgroundResource(if (disponivel != null) R.drawable.bg_chip_ativo else R.drawable.bg_chip)
        findViewById<View>(R.id.chipLimpar).visibility = if (tipo != null || disponivel != null) View.VISIBLE else View.GONE

        val lista = AcademiaRepo.aparelhos.filter {
            (tipo == null || it.tipo == tipo) &&
                (subtipo == null || it.subtipo == subtipo) &&
                (disponivel == null || it.disponivel == disponivel) &&
                (busca.isEmpty() || it.nome.contains(busca, true))
        }
        findViewById<View>(R.id.textSemAparelhos).visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        findViewById<ViewGroup>(R.id.listaAparelhos).preencher(R.layout.item_aparelho, lista) { v, a ->
            v.findViewById<TextView>(R.id.apNome).text = a.nome
            v.findViewById<TextView>(R.id.apStatus).text = if (a.disponivel) "Disponível" else "Indisponível"
            v.findViewById<View>(R.id.apStatusPonto).setBackgroundResource(
                if (a.disponivel) R.drawable.bg_ponto_ok else R.drawable.bg_ponto_off
            )
        }
    }
}
