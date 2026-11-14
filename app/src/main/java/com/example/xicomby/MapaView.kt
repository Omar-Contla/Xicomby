package com.example.xicomby

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

class MapaView(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    private val green = ContextCompat.getColor(context, R.color.x_green)
    private var puntos = 0
    private var numerado = false

    fun mostrar(paradas: List<String>, numerado: Boolean) {
        puntos = paradas.size.coerceAtMost(12)
        this.numerado = numerado
        contentDescription = "Esquema de la ruta con $puntos paradas. Ubicaciones por confirmar."
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        paint.color = Color.rgb(231, 237, 222)
        canvas.drawRoundRect(0f, 0f, w, h, 16 * density, 16 * density, paint)
        paint.color = Color.rgb(251, 251, 244)
        paint.strokeWidth = 6 * density
        for (i in 0..10) canvas.drawLine(w * i / 8, 0f, w * i / 8 - w * .22f, h, paint)
        for (i in 0..9) canvas.drawLine(0f, h * i / 8, w, h * i / 8 + h * .11f, paint)
        paint.color = green
        paint.textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 12f, resources.displayMetrics)
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Esquema · Ubicaciones por confirmar", 12 * density, 24 * density, paint)

        val posiciones = List(puntos) { index ->
            val fraccion = if (puntos == 1) .5f else index.toFloat() / (puntos - 1)
            w * (.1f + .8f * fraccion) to h * (.72f - fraccion * .37f + .045f * (index % 2))
        }
        paint.strokeWidth = 3 * density
        posiciones.zipWithNext().forEach { (inicio, fin) ->
            canvas.drawLine(inicio.first, inicio.second, fin.first, inicio.second, paint)
            canvas.drawLine(fin.first, inicio.second, fin.first, fin.second, paint)
        }
        posiciones.forEachIndexed { index, (x, y) ->
            paint.color = green
            canvas.drawCircle(x, y, (if (numerado) 10 else 6) * density, paint)
            if (numerado) {
                paint.color = Color.WHITE
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText((index + 1).toString(), x, y - (paint.ascent() + paint.descent()) / 2, paint)
            }
        }
    }
}

internal fun LinearLayout.mostrarParadas(paradas: List<String>, numeradas: Boolean) {
    removeAllViews()
    val density = resources.displayMetrics.density
    val green = ContextCompat.getColor(context, R.color.x_green)
    val size = (28 * density).toInt()
    val entries = paradas.ifEmpty { listOf("Paradas por confirmar") }
    entries.forEachIndexed { index, parada ->
        val fila = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = (42 * density).toInt()
        }
        if (paradas.isNotEmpty()) {
            val marcador = TextView(context).apply {
                text = if (numeradas) (index + 1).toString() else "•"
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                textSize = 13f
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(green)
                }
            }
            fila.addView(marcador, LinearLayout.LayoutParams(size, size).apply { marginEnd = (10 * density).toInt() })
        }
        fila.addView(TextView(context, null, 0, R.style.Xicomby_Body).apply {
            text = parada
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 0)
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        addView(fila)
    }
}