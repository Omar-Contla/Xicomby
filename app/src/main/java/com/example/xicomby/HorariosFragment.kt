package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

class HorariosFragment : Fragment(R.layout.fragment_horarios) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val menu = requireActivity() as MenuPrincipal
        menu.configurarEncabezado(view)
        mostrarHorarios(view, "", menu.db.routes(), savedInstanceState == null) { ruta ->
            startActivity(Intent(requireContext(), activity_detalle_ruta::class.java).putExtra("ruta", ruta.code))
        }
    }
}
