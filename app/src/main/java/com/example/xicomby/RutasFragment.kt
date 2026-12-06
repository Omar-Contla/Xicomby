package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class RutasFragment : Fragment(R.layout.fragment_rutas) {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        menu.configurarEncabezado(view)
        view.findViewById<RecyclerView>(R.id.listaRutas).layoutManager = LinearLayoutManager(requireContext())
        view.findViewById<EditText>(R.id.txtBuscar).doAfterTextChanged { actualizar() }
        view.findViewById<Spinner>(R.id.filtroRutas).apply {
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
        val consulta = root.findViewById<EditText>(R.id.txtBuscar).text.toString()
        val filtro = root.findViewById<Spinner>(R.id.filtroRutas).selectedItemPosition
        val favoritas = menu.db.favorites(usuario)
        val rutas = menu.db.buscarRutas(consulta).filter { ruta ->
            when (filtro) {
                1 -> ruta.active
                2 -> ruta.code in favoritas
                else -> true
            }
        }
        root.findViewById<TextView>(R.id.lblCantidadRutas).text =
            resources.getQuantityString(R.plurals.rutas_disponibles, rutas.size, rutas.size)
        root.findViewById<TextView>(R.id.lblVacio).apply {
            isVisible = rutas.isEmpty()
            setText(if (menu.db.contarRutas() == 0L) R.string.rutas_sin_registros else R.string.rutas_sin_resultados)
        }
        root.findViewById<RecyclerView>(R.id.listaRutas).adapter = menu.adaptadorPasajero(rutas, usuario, favoritas, ::actualizar)
    }
}
