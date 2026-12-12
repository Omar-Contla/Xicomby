package com.example.xicomby

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.tan

// Esquina superior izquierda del plano (x_mapa_xicotepec), en pixeles del mapa mundial a zoom 14.
private const val PLANO_X = 954884.0
private const val PLANO_Y = 1855528.0
private var planoXicotepec: Bitmap? = null

private fun enPlano(punto: Pair<Double, Double>): Pair<Float, Float> {
    val mundo = 256.0 * (1 shl 14)
    val (lat, lon) = punto
    val x = (lon + 180) / 360 * mundo - PLANO_X
    val y = (1 - asinh(tan(Math.toRadians(lat))) / PI) / 2 * mundo - PLANO_Y
    return x.toFloat() to y.toFloat()
}

class activity_mapa_ruta : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mapa_ruta)
        prepararVentana()
        val usuario = cuentaActual() ?: run { mostrarLogin(); return }
        val administrador = usuario.rol == Personal.ADMINISTRADOR
        val seccion = if (intent.hasExtra("ruta")) {
            if (administrador) R.id.nav_gestion else R.id.nav_rutas
        } else R.id.nav_home
        MenuPrincipal.configurarNavegacionFormulario(this, seccion, administrador)
        val rutas = DatabaseHelper(this).use { it.routes() }
        prepararMapa(findViewById(R.id.main), rutas, intent.getStringExtra("ruta").orEmpty(), savedInstanceState == null)
    }

    private class VistaMapa(
        context: Context,
        paradas: List<String>,
        private val numerado: Boolean,
        private val recorrido: Recorrido?
    ) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val density = resources.displayMetrics.density
        private val green = ContextCompat.getColor(context, R.color.x_green)
        private val red = ContextCompat.getColor(context, R.color.x_cereza)
        private val blue = ContextCompat.getColor(context, R.color.x_terracota)
        private val ink = ContextCompat.getColor(context, R.color.x_ink)
        // Plano real de Xicotepec de Juárez y sus alrededores (mosaicos de OpenStreetMap, como en la web).
        private val plano = planoXicotepec ?: BitmapFactory.decodeResource(resources, R.drawable.x_mapa_xicotepec)
            .also { planoXicotepec = it }
        // Color del letrero de la ruta, como en Xicomby web.
        private val colorRuta = recorrido?.let { Color.parseColor(it.color) } ?: blue
        private val total = paradas.size
        private val puntos = total.coerceAtMost(12)
        // Paradas con ubicación registrada: su número en la lista y su lugar en el plano.
        private val ubicadas = recorrido?.let { ruta ->
            paradas.withIndex().mapNotNull { (index, nombre) -> ruta.paradas[nombre]?.let { index to enPlano(it) } }
        }.orEmpty()
        private val trazo = recorrido?.trazo?.map(::enPlano).orEmpty()

        init {
            contentDescription = if (recorrido != null) {
                "Recorrido de la ruta ${recorrido.nombre} en el mapa de Xicotepec, con ${ubicadas.size} paradas."
            } else {
                "Esquema de la ruta con $puntos paradas. Ubicaciones por confirmar."
            }
        }

        override fun onDraw(canvas: Canvas) {
            val w = width.toFloat()
            val h = height.toFloat()
            val enRuta = trazo + ubicadas.map { it.second }
            val margen = 18 * density
            val libreArriba = 44 * density // espacio para la leyenda
            var escala: Float
            var cx: Float
            var cy: Float
            if (enRuta.size > 1) {
                val izquierda = enRuta.minOf { it.first }
                val derecha = enRuta.maxOf { it.first }
                val arriba = enRuta.minOf { it.second }
                val abajo = enRuta.maxOf { it.second }
                escala = minOf(
                    (w - 2 * margen) / (derecha - izquierda).coerceAtLeast(1f),
                    (h - libreArriba - margen) / (abajo - arriba).coerceAtLeast(1f)
                )
                cx = (izquierda + derecha) / 2
                cy = (arriba + abajo) / 2
            } else {
                escala = .9f * density
                val centro = enPlano(20.276059 to -97.958144)
                cx = centro.first
                cy = centro.second
            }
            val ox = w / 2
            val oy = if (enRuta.size > 1) (libreArriba + h - margen) / 2 else h / 2
            escala = maxOf(escala, w / plano.width, h / plano.height)
            cx = cx.coerceIn(ox / escala, plano.width - (w - ox) / escala)
            cy = cy.coerceIn(oy / escala, plano.height - (h - oy) / escala)
            fun x(punto: Pair<Float, Float>) = (punto.first - cx) * escala + ox
            fun y(punto: Pair<Float, Float>) = (punto.second - cy) * escala + oy

            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(0f, 0f, w, h, 9 * density, 9 * density, Path.Direction.CW) })
            canvas.translate(ox, oy)
            canvas.scale(escala, escala)
            canvas.translate(-cx, -cy)
            canvas.drawBitmap(plano, 0f, 0f, paint)
            canvas.restore()

            val marcas: List<Pair<Int, Pair<Float, Float>>>
            if (recorrido != null) {
                val linea = Path()
                trazo.forEachIndexed { index, punto ->
                    if (index == 0) linea.moveTo(x(punto), y(punto)) else linea.lineTo(x(punto), y(punto))
                }
                paint.style = Paint.Style.STROKE
                paint.strokeCap = Paint.Cap.ROUND
                paint.strokeJoin = Paint.Join.ROUND
                for ((color, grosor) in listOf(Color.WHITE to 6f, colorRuta to 3.5f)) {
                    paint.color = color
                    paint.strokeWidth = grosor * density
                    canvas.drawPath(linea, paint)
                }
                paint.style = Paint.Style.FILL
                marcas = ubicadas.map { (index, punto) -> index to (x(punto) to y(punto)) }
            } else {
                val posiciones = List(puntos) { index ->
                    val fraccion = if (puntos == 1) .5f else index.toFloat() / (puntos - 1)
                    w * (.1f + .8f * fraccion) to h * (.72f - fraccion * .37f + .045f * (index % 2))
                }
                paint.strokeCap = Paint.Cap.ROUND
                for ((color, grosor) in listOf(Color.WHITE to 8f, blue to 5f)) {
                    paint.color = color
                    paint.strokeWidth = grosor * density
                    posiciones.zipWithNext().forEach { (inicio, fin) ->
                        canvas.drawLine(inicio.first, inicio.second, fin.first, inicio.second, paint)
                        canvas.drawLine(fin.first, inicio.second, fin.first, fin.second, paint)
                    }
                }
                marcas = posiciones.withIndex().map { (index, punto) -> index to punto }
            }
            val ultima = if (recorrido != null) total - 1 else puntos - 1
            paint.textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11f, resources.displayMetrics)
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textAlign = Paint.Align.CENTER
            marcas.forEach { (index, punto) ->
                val (x, y) = punto
                val extremo = index == 0 || index == ultima
                val radio = (if (numerado) 9f else if (extremo) 7f else 5f) * density
                paint.color = Color.WHITE
                canvas.drawCircle(x, y, radio + 2 * density, paint)
                paint.color = when {
                    index == ultima && index > 0 -> red
                    index == 0 -> blue
                    else -> green
                }
                canvas.drawCircle(x, y, radio, paint)
                if (numerado) {
                    paint.color = Color.WHITE
                    canvas.drawText((index + 1).toString(), x, y - (paint.ascent() + paint.descent()) / 2, paint)
                }
            }

            paint.textAlign = Paint.Align.LEFT
            val leyenda = if (recorrido != null) "Recorrido · ${recorrido.nombre}" else "Esquema · Ubicaciones por confirmar"
            pastilla(canvas, leyenda, 12f, true, 8 * density, 8 * density, if (recorrido != null) colorRuta else green)
            paint.textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10f, resources.displayMetrics)
            paint.typeface = Typeface.DEFAULT
            val credito = "© OpenStreetMap"
            pastilla(canvas, credito, 10f, false, w - paint.measureText(credito) - 14 * density, h - 22 * density, ink)
        }

        private fun pastilla(canvas: Canvas, texto: String, sp: Float, negrita: Boolean, x: Float, y: Float, color: Int) {
            paint.textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, resources.displayMetrics)
            paint.typeface = if (negrita) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            val alto = paint.descent() - paint.ascent() + 6 * density
            paint.color = Color.argb(235, 255, 255, 255)
            canvas.drawRoundRect(x, y, x + paint.measureText(texto) + 12 * density, y + alto, alto / 2, alto / 2, paint)
            paint.color = color
            canvas.drawText(texto, x + 6 * density, y + 3 * density - paint.ascent(), paint)
        }
    }

    companion object {
        internal fun mostrarRecorrido(
            mapa: FrameLayout,
            lista: LinearLayout,
            paradas: List<String>,
            numerado: Boolean,
            clave: String? = null
        ) {
            mostrarMapa(mapa, paradas, numerado, clave)
            lista.mostrarParadas(paradas, numeradas = numerado)
        }

        internal fun mostrarMapa(mapa: FrameLayout, paradas: List<String>, numerado: Boolean, clave: String? = null) {
            mapa.removeAllViews()
            mapa.addView(
                VistaMapa(mapa.context, paradas, numerado, RecorridosXicotepec.de(clave)),
                FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            )
        }

        private fun LinearLayout.mostrarParadas(paradas: List<String>, numeradas: Boolean) {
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
    }
}

private fun prepararMapa(root: View, rutas: List<TransitRoute>, clave: String, seleccionarRuta: Boolean) {
    val selector = root.findViewById<Spinner>(R.id.selectorRutas)
    selector.adapter = ArrayAdapter(root.context, android.R.layout.simple_spinner_dropdown_item,
        rutas.map { "${it.code} · ${it.title}" })
    val titulo = root.findViewById<TextView>(R.id.lblRuta)
    val mapa = root.findViewById<FrameLayout>(R.id.mapa)
    val paradas = root.findViewById<LinearLayout>(R.id.listaParadas)
    val scroll = root.findViewById<ScrollView>(R.id.mapaScroll)
    val panel = root.findViewById<View>(R.id.paradasPanel)
    root.findViewById<View>(R.id.btnVerParadas).setOnClickListener { scroll.smoothScrollTo(0, panel.top) }

    if (rutas.isEmpty()) {
        titulo.text = "No hay rutas registradas."
        activity_mapa_ruta.mostrarRecorrido(mapa, paradas, emptyList(), numerado = true)
        return
    }
    if (seleccionarRuta) {
        val indice = rutas.indexOfFirst { it.code == clave }
        selector.setSelection(if (indice >= 0) indice else rutas.indexOfFirst(TransitRoute::active).coerceAtLeast(0))
    }
    selector.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onNothingSelected(parent: AdapterView<*>) = Unit
        override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
            val ruta = rutas[position]
            titulo.text = ruta.title
            activity_mapa_ruta.mostrarRecorrido(mapa, paradas, ruta.stops, numerado = true, clave = ruta.code)
        }
    }
}
