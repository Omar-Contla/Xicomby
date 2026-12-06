package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GestionHorariosFragment : Fragment(R.layout.fragment_gestion_horarios) {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        menu.configurarEncabezado(view)
        view.findViewById<RecyclerView>(R.id.listaRutas).layoutManager = LinearLayoutManager(requireContext())
        view.findViewById<EditText>(R.id.txtBuscar).doAfterTextChanged { actualizar() }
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
        root.findViewById<TextView>(R.id.lblVacio).text =
            if (rutas.isEmpty()) getString(R.string.rutas_sin_resultados) else ""
        root.findViewById<RecyclerView>(R.id.listaRutas).adapter = RutasAdapter(
            rutas, emptySet(),
            detalle = { ruta ->
                val destino = if (ruta.tieneHorario) activity_editar_horario::class.java else activity_nuevo_horario::class.java
                startActivity(Intent(requireContext(), destino).putExtra("ruta", ruta.code))
            },
            textoAccion = getString(R.string.gestion_abrir_horario)
        )
    }
}
