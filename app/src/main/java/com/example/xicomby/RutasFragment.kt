package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.widget.doAfterTextChanged

class RutasFragment : CatalogoFragment(R.layout.fragment_rutas) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val buscador = view.findViewById<EditText>(R.id.txtBuscar)
        if (savedInstanceState == null) buscador.setText(arguments?.getString("busqueda").orEmpty())
        buscador.doAfterTextChanged { actualizar() }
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
        val favorites = menu.db.favorites(usuario)
        val query = root.findViewById<EditText>(R.id.txtBuscar).text.toString()
        val filtro = root.findViewById<Spinner>(R.id.filtroRutas).selectedItemPosition
        val rutas = menu.db.routes().filter { ruta ->
            ruta.coincide(query) && when (filtro) {
                1 -> ruta.active
                2 -> ruta.code in favorites
                else -> true
            }
        }
        root.findViewById<TextView>(R.id.lblVacio).text = if (rutas.isEmpty()) "No encontramos rutas." else ""
        mostrarRutas(root, rutas, actualizar = ::actualizar)
    }

    companion object {
        internal fun conBusqueda(query: String) = RutasFragment().apply { arguments = Bundle().apply { putString("busqueda", query) } }
    }
}
