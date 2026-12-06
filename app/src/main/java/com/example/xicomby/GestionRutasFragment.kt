package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GestionRutasFragment : Fragment(R.layout.fragment_rutas_admin) {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        menu.configurarEncabezado(view)
        view.findViewById<RecyclerView>(R.id.listaRutas).layoutManager = LinearLayoutManager(requireContext())
        view.findViewById<EditText>(R.id.txtBuscar).doAfterTextChanged { actualizar() }
        view.findViewById<View>(R.id.btnNuevaRuta).setOnClickListener {
            startActivity(Intent(requireContext(), activity_nueva_ruta::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        actualizar()
    }

    private fun actualizar() {
        val root = view ?: return
        if (menu.cuenta?.rol != Personal.ADMINISTRADOR) return
        val consulta = root.findViewById<EditText>(R.id.txtBuscar).text.toString()
        val rutas = menu.db.buscarRutas(consulta)
        root.findViewById<TextView>(R.id.lblVacio).apply {
            isVisible = rutas.isEmpty()
            setText(if (menu.db.contarRutas() == 0L) R.string.rutas_sin_registros else R.string.rutas_sin_resultados)
        }
        root.findViewById<RecyclerView>(R.id.listaRutas).adapter = RutasAdapter(
            rutas, emptySet(),
            detalle = { ruta ->
                startActivity(Intent(requireContext(), activity_editar_ruta::class.java).putExtra("ruta", ruta.code))
            },
            textoAccion = getString(R.string.gestion_abrir_ruta)
        )
    }
}
