package com.example.xicomby

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView

internal class RutasAdapter(
    private val rutas: List<TransitRoute>,
    private val favoritas: Set<String>,
    private val detalle: (TransitRoute) -> Unit,
    private val favorito: ((TransitRoute) -> Unit)? = null
) : RecyclerView.Adapter<RutasAdapter.RutaViewHolder>() {
    class RutaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val clave: TextView = view.findViewById(R.id.lblClave)
        val nombre: TextView = view.findViewById(R.id.lblRuta)
        val frecuencia: TextView = view.findViewById(R.id.lblFrecuencia)
        val detalles: TextView = view.findViewById(R.id.btnDetalles)
        val corazon: ImageButton = view.findViewById(R.id.btnFavorito)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        RutaViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_ruta, parent, false))

    override fun getItemCount() = rutas.size

    override fun onBindViewHolder(holder: RutaViewHolder, position: Int) {
        val ruta = rutas[position]
        holder.clave.text = ruta.code
        holder.nombre.text = ruta.title
        holder.frecuencia.text = if (ruta.active) "En servicio · ${ruta.headway}" else "Fuera de servicio"
        holder.detalles.text = if (favorito == null) "Gestionar ruta" else "Detalles de ruta"
        holder.detalles.setOnClickListener { detalle(ruta) }
        val guardada = ruta.code in favoritas
        holder.corazon.isVisible = favorito != null
        holder.corazon.setImageResource(if (guardada) R.drawable.x_saved else R.drawable.x_heart)
        holder.corazon.contentDescription = if (guardada)
            "Quitar ${ruta.code} de favoritos" else "Guardar ${ruta.code} en favoritos"
        holder.corazon.setOnClickListener { favorito?.invoke(ruta) }
    }
}
