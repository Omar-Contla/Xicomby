package com.example.xicomby

import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.fragment.app.Fragment

abstract class CatalogoFragment(layout: Int) : Fragment(layout) {
    internal val menu get() = requireActivity() as MenuPrincipal

    internal fun mostrarRutas(root: View, rutas: List<TransitRoute>, gestion: Boolean = false, actualizar: () -> Unit) {
        val cuenta = menu.cuenta ?: return
        val favoritos = menu.db.favorites(cuenta)
        val adapter = RutasAdapter(
            rutas, favoritos,
            detalle = { ruta ->
                menu.ir(if (gestion) activity_editar_ruta::class.java else activity_detalle_ruta::class.java, ruta.code)
            },
            favorito = if (gestion) null else { ruta ->
                menu.db.setFavorite(cuenta, ruta.code, ruta.code !in favoritos)
                actualizar()
            }
        )
        val lista = root.findViewById<RecyclerView>(R.id.listaRutas)
        if (lista.layoutManager == null) lista.layoutManager = LinearLayoutManager(root.context)
        lista.adapter = adapter
    }

}