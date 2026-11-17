package com.unigym.app

import android.app.Activity
import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.FrameLayout
import android.widget.Toast
import androidx.annotation.LayoutRes

/** Preenche um LinearLayout com um item (layout) para cada elemento da lista. */
fun <T> ViewGroup.preencher(@LayoutRes layoutId: Int, itens: List<T>, bind: (View, T) -> Unit) {
    removeAllViews()
    val inflater = LayoutInflater.from(context)
    itens.forEach { item ->
        val v = inflater.inflate(layoutId, this, false)
        bind(v, item)
        // Itens com raiz FrameLayout + cartao clicavel por dentro: repassa o clique do cartao para a raiz
        if (v is FrameLayout && v.childCount == 1 && v.hasOnClickListeners()) {
            val cartao = v.getChildAt(0)
            if (cartao.isClickable) cartao.setOnClickListener { v.performClick() }
        }
        addView(v)
    }
}

fun Activity.toast(texto: String) = Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()

/** Dialogo com 1 ou 2 campos de texto. */
fun Activity.dialogoCampos(
    titulo: String,
    dicas: List<String>,
    iniciais: List<String> = emptyList(),
    textoOk: String = "Salvar",
    aoConfirmar: (List<String>) -> Unit
) {
    val campos = dicas.mapIndexed { i, dica ->
        EditText(this).apply {
            hint = dica
            setText(iniciais.getOrNull(i).orEmpty())
            setSingleLine(true)
        }
    }
    val caixa = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val p = (20 * resources.displayMetrics.density).toInt()
        setPadding(p, p / 2, p, 0)
        campos.forEach { addView(it) }
    }
    AlertDialog.Builder(this)
        .setTitle(titulo)
        .setView(caixa)
        .setNegativeButton("Cancelar", null)
        .setPositiveButton(textoOk) { _, _ ->
            val valores = campos.map { it.text.toString().trim() }
            if (valores.any { it.isEmpty() }) toast("Preencha todos os campos") else aoConfirmar(valores)
        }
        .show()
}

fun TextView.mostrarErro(visivel: Boolean) {
    visibility = if (visivel) View.VISIBLE else View.INVISIBLE
}
