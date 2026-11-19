package com.unigym.app

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Figma: "Admin - Enviar Avisos". Os avisos enviados aparecem na Central de Avisos do aluno. */
class EnviarAvisosActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enviar_avisos)
        NavBar.configurarTopo(this, "Enviar Avisos", voltar = true)
        NavBar.configurarAbasAdmin(this, false)

        val titulo = findViewById<EditText>(R.id.etTitulo)
        val mensagem = findViewById<EditText>(R.id.etMensagem)
        findViewById<View>(R.id.btnEnviar).setOnClickListener {
            val t = titulo.text.toString().trim()
            val m = mensagem.text.toString().trim()
            if (t.isEmpty() || m.isEmpty()) {
                toast("Preencha o título e a mensagem")
            } else {
                Nuvem.enviarAviso(t, m) { ok ->
                    if (ok) { titulo.setText(""); mensagem.setText(""); atualizar(); toast("Aviso enviado!") }
                    else toast("Não foi possível enviar o aviso")
                }
            }
        }
        atualizar()
    }

    private fun atualizar() {
        findViewById<ViewGroup>(R.id.listaAvisosAtivos).preencher(R.layout.item_card, AvisoRepo.avisos.toList()) { v, a ->
            v.findViewById<View>(R.id.itemAvatar).visibility = View.GONE
            v.findViewById<TextView>(R.id.itemTitulo).text = a.titulo
            v.findViewById<TextView>(R.id.itemSub).apply {
                text = a.mensagem; maxLines = 1; ellipsize = TextUtils.TruncateAt.END
            }

            val tvData = v.findViewById<TextView>(R.id.itemValor)
            val timestamp = if (a.criadoEm > 0) a.criadoEm else System.currentTimeMillis()
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            tvData.text = sdf.format(Date(timestamp))
            tvData.textSize = 12f
            tvData.setTextColor(v.context.getColor(R.color.texto_secundario))
            tvData.visibility = View.VISIBLE

            v.setOnLongClickListener {
                AvisoRepo.avisos.remove(a); Nuvem.removerAviso(a); atualizar(); toast("Aviso removido"); true
            }
        }
    }
}
