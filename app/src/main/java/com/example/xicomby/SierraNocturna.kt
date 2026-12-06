package com.example.xicomby

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PathMeasure
import android.graphics.RectF
import android.os.Build
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.graphics.PathParser
import kotlin.math.atan2

/** Escena del acceso. La combi sigue la carretera de la ilustración original. */
class SierraNocturna(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val paisaje = BitmapFactory.decodeResource(resources, R.drawable.sierra_noche)
    private val combi = BitmapFactory.decodeResource(resources, R.drawable.sierra_combi)
    private val pincel = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val fondo = RectF(410f, 0f, 1130f, 280f)
    private val vehiculo = RectF(-36f, -49f, 119f, 41f)
    private val carretera = PathMeasure(
        PathParser.createPathFromPathData(
            "M-120 238C-20 226 90 206 200 206C310 206 390 224 490 228C590 232 690 214 790 202C890 190 970 198 1070 212C1170 226 1270 220 1370 206C1450 196 1510 196 1560 200"
        ), false
    )
    private val posicion = FloatArray(2)
    private val tangente = FloatArray(2)
    private var avance = .42f

    private val recorrido = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 18_000
        interpolator = LinearInterpolator()
        repeatCount = ValueAnimator.INFINITE
        addUpdateListener {
            avance = it.animatedValue as Float
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val escala = maxOf(width / fondo.width(), height / fondo.height())
        val estado = canvas.save()
        canvas.translate((width - fondo.width() * escala) / 2, (height - fondo.height() * escala) / 2)
        canvas.scale(escala, escala)
        canvas.translate(-fondo.left, -fondo.top)
        canvas.drawBitmap(paisaje, null, fondo, pincel)
        if (carretera.getPosTan(carretera.length * avance, posicion, tangente)) {
            canvas.translate(posicion[0], posicion[1])
            canvas.rotate(Math.toDegrees(atan2(tangente[1], tangente[0]).toDouble()).toFloat())
            canvas.drawBitmap(combi, null, vehiculo, pincel)
        }
        canvas.restoreToCount(estado)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        sincronizarMovimiento()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        sincronizarMovimiento()
    }

    override fun onDetachedFromWindow() {
        recorrido.cancel()
        super.onDetachedFromWindow()
    }

    private fun sincronizarMovimiento() {
        val animaciones = Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled()
        if (isAttachedToWindow && windowVisibility == VISIBLE && animaciones) {
            if (!recorrido.isStarted) recorrido.start()
        } else {
            recorrido.cancel()
            avance = .42f
            invalidate()
        }
    }
}
