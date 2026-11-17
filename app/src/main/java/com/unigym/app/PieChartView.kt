package com.unigym.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

/** Grafico de pizza simples (Relatorios): alunos, professores e avulsos. */
class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val tinta = Paint(Paint.ANTI_ALIAS_FLAG)
    private val area = RectF()

    private val cores = intArrayOf(
        ContextCompat.getColor(context, R.color.grafico_alunos),
        ContextCompat.getColor(context, R.color.grafico_professores),
        ContextCompat.getColor(context, R.color.grafico_avulsos)
    )

    var valores: List<Float> = listOf(120f, 8f, 12f)
        set(novo) {
            field = novo
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val total = valores.sum()
        if (total <= 0f) return
        val lado = minOf(width, height).toFloat()
        area.set((width - lado) / 2f, (height - lado) / 2f, (width + lado) / 2f, (height + lado) / 2f)
        var inicio = -90f
        valores.forEachIndexed { i, v ->
            tinta.color = cores[i % cores.size]
            val varredura = 360f * v / total
            canvas.drawArc(area, inicio, varredura, true, tinta)
            inicio += varredura
        }
    }
}
