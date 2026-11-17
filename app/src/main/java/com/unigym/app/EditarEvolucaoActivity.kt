package com.unigym.app

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView

/** Figma: "Aluno - Tela Evolução/Edição" e "Evolução/Edição - Erro" ("Valor inválido"). */
class EditarEvolucaoActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_evolucao)
        NavBar.configurarTopo(this)
        NavBar.configurarAbas(this, NavBar.Aba.EVOLUCAO)

        findViewById<TextView>(R.id.textIMC).text = DadosRepo.imcTexto()

        val altura = findViewById<EditText>(R.id.etAltura).also { it.setText(DadosRepo.alturaCampo()) }
        val peso = findViewById<EditText>(R.id.etPeso).also { it.setText(DadosRepo.pesoCampo()) }
        val braco = findViewById<EditText>(R.id.etBraco).also { it.setText(DadosRepo.bracoCampo()) }
        val peito = findViewById<EditText>(R.id.etPeito).also { it.setText(DadosRepo.peitoCampo()) }
        val cintura = findViewById<EditText>(R.id.etCintura).also { it.setText(DadosRepo.cinturaCampo()) }

        // campo, mensagem de erro, minimo, maximo
        class Regra(val campo: EditText, val erro: TextView, val min: Double, val max: Double)
        val regras = listOf(
            Regra(altura, findViewById(R.id.errAltura), 0.5, 2.5),
            Regra(peso, findViewById(R.id.errPeso), 20.0, 400.0),
            Regra(braco, findViewById(R.id.errBraco), 10.0, 100.0),
            Regra(peito, findViewById(R.id.errPeito), 30.0, 250.0),
            Regra(cintura, findViewById(R.id.errCintura), 30.0, 250.0)
        )

        findViewById<View>(R.id.btnSalvar).setOnClickListener {
            var tudoCerto = true
            val valores = regras.map { r ->
                val v = DadosRepo.ler(r.campo.text.toString())
                val ok = v != null && v >= r.min && v <= r.max
                r.erro.visibility = if (ok) View.GONE else View.VISIBLE
                r.campo.setBackgroundResource(if (ok) R.drawable.bg_campo else R.drawable.bg_campo_erro)
                if (!ok) tudoCerto = false
                v ?: 0.0
            }
            if (tudoCerto) {
                DadosRepo.altura = valores[0]
                DadosRepo.peso = valores[1]
                DadosRepo.braco = valores[2]
                DadosRepo.peito = valores[3]
                DadosRepo.cintura = valores[4]
                Nuvem.salvarMedidas()
                toast("Medidas salvas!")
                finish()
            }
        }
    }
}
