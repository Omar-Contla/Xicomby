package com.example.xicomby

import android.content.Intent
import android.content.res.ColorStateList
import android.database.SQLException
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import androidx.core.view.isVisible
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment(R.layout.fragment_home) {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        menu.configurarEncabezado(view)
        view.findViewById<RecyclerView>(R.id.listaRutas).layoutManager = LinearLayoutManager(requireContext())
        view.findViewById<RecyclerView>(R.id.listaRutasInicio).layoutManager = LinearLayoutManager(requireContext())
        val buscador = view.findViewById<EditText>(R.id.txtBuscar)
        fun buscar() {
            menu.startActivity(activity_buscar_ruta.intent(menu, buscador.text.toString().trim()))
        }
        view.findViewById<View>(R.id.btnBuscar).setOnClickListener { buscar() }
        buscador.setOnEditorActionListener { _, actionId, _ ->
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return@setOnEditorActionListener false
            buscar()
            true
        }
        view.findViewById<View>(R.id.btnVerTodas).setOnClickListener { menu.selectTab(R.id.nav_favoritos) }
        view.findViewById<View>(R.id.btnHorarios).setOnClickListener { menu.selectTab(R.id.nav_horarios) }
        view.findViewById<View>(R.id.btnMapaInicio).setOnClickListener { startActivity(Intent(requireContext(), activity_mapa_ruta::class.java)) }
        view.findViewById<View>(R.id.btnRecorridos).setOnClickListener { startActivity(Intent(requireContext(), activity_mapa_ruta::class.java)) }

        // Contadores y accesos como en el inicio de ClinicaVeterinaria.
        view.findViewById<View>(R.id.cardContadorRutas).setOnClickListener { menu.selectTab(R.id.nav_rutas) }
        view.findViewById<View>(R.id.cardContadorActivas).setOnClickListener { menu.selectTab(R.id.nav_rutas) }
        view.findViewById<View>(R.id.cardContadorFavoritas).setOnClickListener { menu.selectTab(R.id.nav_favoritos) }
        view.findViewById<View>(R.id.lblVerTodosInicio).setOnClickListener { menu.selectTab(R.id.nav_rutas) }

        val consejos = resources.getStringArray(R.array.inicio_consejos)
        val dia = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        view.findViewById<TextView>(R.id.lblConsejoInicio).text = consejos[dia % consejos.size]

        val espanol = Locale.forLanguageTag("es-MX")
        val fecha = SimpleDateFormat("EEEE d 'de' MMMM", espanol).format(Date())
        view.findViewById<TextView>(R.id.lblFechaInicio).text = fecha.replaceFirstChar { it.titlecase(espanol) }
    }

    override fun onResume() {
        super.onResume()
        actualizar()
    }

    private fun actualizar() {
        val root = view ?: return
        val usuario = menu.cuenta ?: return
        try {
            root.findViewById<TextView>(R.id.lblSaludoInicio).text = if (usuario.nombre.isNotBlank()) {
                getString(R.string.inicio_saludo, usuario.nombre)
            } else {
                getString(R.string.inicio_saludo_generico)
            }

            val rutas = menu.db.routes()
            val activas = rutas.filter(TransitRoute::active)
            val favoritas = menu.db.favorites(usuario)
            root.findViewById<TextView>(R.id.lblTotalRutas).text = menu.db.contarRutas().toString()
            root.findViewById<TextView>(R.id.lblTotalActivas).text = menu.db.contarRutasActivas().toString()
            root.findViewById<TextView>(R.id.lblTotalFavoritas).text = menu.db.contarFavoritas(usuario).toString()
            root.findViewById<TextView>(R.id.lblEstado).text =
                resources.getQuantityString(R.plurals.inicio_activas_total, activas.size, activas.size, rutas.size)

            val guardadas = rutas.filter { it.code in favoritas }.take(3)
            val disponibles = activas.take(3)
            root.findViewById<View>(R.id.lblFavoritasVacias).isVisible = guardadas.isEmpty()
            root.findViewById<View>(R.id.lblSinRutasInicio).isVisible = disponibles.isEmpty()
            root.findViewById<RecyclerView>(R.id.listaRutas).adapter =
                menu.adaptadorPasajero(guardadas, usuario, favoritas, ::actualizar)
            root.findViewById<RecyclerView>(R.id.listaRutasInicio).adapter =
                menu.adaptadorPasajero(disponibles, usuario, favoritas, ::actualizar)
            val destacada = activas.firstOrNull() ?: rutas.firstOrNull()
            activity_mapa_ruta.mostrarMapa(
                root.findViewById<FrameLayout>(R.id.mapaInicio), destacada?.stops.orEmpty(), numerado = false
            )
            mostrarRecientes(root, rutas)
        } catch (_: SQLException) {
            root.findViewById<TextView>(R.id.lblEstado).setText(R.string.inicio_error)
        }
    }

    private fun mostrarRecientes(root: View, rutas: List<TransitRoute>) {
        val contenedor = root.findViewById<LinearLayout>(R.id.contenedorRecientes)
        val vacio = root.findViewById<TextView>(R.id.lblSinRecientes)
        val recientes = rutas.sortedByDescending(TransitRoute::active).take(3)
        val colores = intArrayOf(R.color.x_green, R.color.x_terracota, R.color.x_green_soft, R.color.x_muted)

        contenedor.removeAllViews()
        vacio.visibility = if (recientes.isEmpty()) View.VISIBLE else View.GONE

        recientes.forEachIndexed { indice, ruta ->
            val item = layoutInflater.inflate(R.layout.item_inicio_reciente, contenedor, false)
            item.findViewById<TextView>(R.id.lblInicialRuta).apply {
                text = ruta.code
                backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, colores[indice % colores.size]))
            }
            item.findViewById<TextView>(R.id.lblNombreReciente).text = ruta.title
            item.findViewById<TextView>(R.id.lblDetalleReciente).text = "${ruta.headway} · ${ruta.service}"
            item.findViewById<TextView>(R.id.lblEstadoReciente).apply {
                text = if (ruta.active) "En servicio" else "Fuera de servicio"
                backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, if (ruta.active) R.color.x_green else R.color.x_error)
                )
            }
            item.setOnClickListener {
                startActivity(Intent(requireContext(), activity_detalle_ruta::class.java).putExtra("ruta", ruta.code))
            }
            contenedor.addView(item)
        }
    }
}
