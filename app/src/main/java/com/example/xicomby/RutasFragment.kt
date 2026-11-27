package com.example.xicomby

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class RutasFragment : Fragment() {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val layout = if (menu.cuenta?.rol == Personal.ADMINISTRADOR) {
            R.layout.fragment_rutas_admin
        } else {
            R.layout.fragment_rutas
        }
        return inflater.inflate(layout, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<RecyclerView>(R.id.listaRutas).layoutManager = LinearLayoutManager(requireContext())
        view.findViewById<EditText>(R.id.txtBuscar).doAfterTextChanged { actualizar() }
        view.findViewById<View>(R.id.btnNuevaRuta)?.setOnClickListener { menu.ir(activity_nueva_ruta::class.java) }
        view.findViewById<View>(R.id.cardContadorParadas)?.setOnClickListener { menu.selectTab(R.id.nav_paradas) }
        view.findViewById<Spinner>(R.id.filtroRutas)?.apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item,
                listOf("Todas las rutas", "En servicio", "Favoritas"))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, item: View?, position: Int, id: Long) = actualizar()
                override fun onNothingSelected(parent: AdapterView<*>) = actualizar()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        actualizar()
    }

    private fun actualizar() {
        val root = view ?: return
        val usuario = menu.cuenta ?: return
        val admin = usuario.rol == Personal.ADMINISTRADOR
        val consulta = root.findViewById<EditText>(R.id.txtBuscar).text.toString()
        val favoritas = if (admin) emptySet() else menu.db.favorites(usuario)
        val rutas = if (admin) {
            val registradas = menu.db.routes()
            root.findViewById<TextView>(R.id.lblEstado).text =
                "${registradas.count(TransitRoute::active)} en servicio · ${registradas.size} registradas"
            root.findViewById<TextView>(R.id.lblTotalActivas).text = menu.db.contarRutasActivas().toString()
            root.findViewById<TextView>(R.id.lblTotalParadas).text = menu.db.contarParadas().toString()
            root.findViewById<TextView>(R.id.lblTotalRutas).text = menu.db.contarRutas().toString()
            menu.db.buscarRutas(consulta, registradas)
        } else {
            val filtro = root.findViewById<Spinner>(R.id.filtroRutas).selectedItemPosition
            menu.db.buscarRutas(consulta).filter { ruta ->
                when (filtro) {
                    1 -> ruta.active
                    2 -> ruta.code in favoritas
                    else -> true
                }
            }
        }

        root.findViewById<TextView>(R.id.lblVacio).text =
            when {
                rutas.isNotEmpty() -> ""
                menu.db.contarRutas() == 0L -> getString(R.string.rutas_sin_registros)
                else -> getString(R.string.rutas_sin_resultados)
            }
        val destino = if (admin) activity_editar_ruta::class.java else activity_detalle_ruta::class.java
        root.findViewById<RecyclerView>(R.id.listaRutas).adapter = RutasAdapter(
            rutas, favoritas,
            detalle = { ruta -> menu.ir(destino, ruta.code) },
            textoAccion = getString(if (admin) R.string.gestion_abrir_ruta else R.string.ruta_detalles),
            favorito = if (admin) null else { ruta ->
                menu.db.setFavorite(usuario, ruta.code, ruta.code !in favoritas)
                actualizar()
            }
        )
    }
}
