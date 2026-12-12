package com.example.xicomby

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView

internal class RutasAdapter(
    private val rutas: List<TransitRoute>,
    private val favoritas: Set<String>,
    private val detalle: (TransitRoute) -> Unit,
    private val textoAccion: String,
    private val favorito: ((TransitRoute) -> Unit)? = null
) : RecyclerView.Adapter<RutasAdapter.RutaViewHolder>() {
    class RutaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val franja: View = view.findViewById(R.id.franjaRuta)
        val origen: TextView = view.findViewById(R.id.lblOrigen)
        val destino: TextView = view.findViewById(R.id.lblDestino)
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
        holder.clave.aplicarLetrero(ruta)
        holder.franja.backgroundTintList = ColorStateList.valueOf(ruta.colorLetrero(holder.itemView.context))
        val origen = ruta.stops.firstOrNull()
        val destino = ruta.stops.lastOrNull()?.takeIf { it != origen }
        holder.origen.isVisible = origen != null
        holder.destino.isVisible = destino != null
        holder.origen.text = origen
        holder.destino.text = destino
        holder.nombre.text = ruta.title
        val paradas = holder.itemView.resources.getQuantityString(
            R.plurals.ruta_total_paradas, ruta.stops.size, ruta.stops.size
        )
        holder.frecuencia.text = if (ruta.active) "${ruta.service}  ·  $paradas  ·  ${ruta.headway}"
        else "Fuera de servicio  ·  $paradas"
        holder.detalles.text = textoAccion
        holder.detalles.setOnClickListener { detalle(ruta) }
        val guardada = ruta.code in favoritas
        holder.corazon.isVisible = favorito != null
        holder.corazon.mostrarFavorito(ruta, guardada)
        holder.corazon.setOnClickListener { favorito?.invoke(ruta) }
    }
}

internal fun TransitRoute.colorLetrero(context: Context): Int {
    // Las rutas de Xicomby web usan el color de su letrero; las demás conservan su estilo aunque cambie la búsqueda o el orden.
    RecorridosXicotepec.de(code)?.let { return Color.parseColor(it.color) }
    val indice = code.hashCode().ushr(2).mod(3)
    val color = when (indice) {
        1 -> R.color.x_green
        2 -> R.color.x_terracota
        else -> R.color.x_maiz
    }
    return ContextCompat.getColor(context, color)
}

// Letra blanca o tinta, la que contraste más con el color de la ruta.
internal fun TransitRoute.colorTextoLetrero(context: Context): Int {
    val color = colorLetrero(context)
    val blanco = ContextCompat.getColor(context, R.color.x_white)
    val tinta = ContextCompat.getColor(context, R.color.x_ink)
    val usaBlanco = ColorUtils.calculateContrast(blanco, color) >= ColorUtils.calculateContrast(tinta, color)
    return if (usaBlanco) blanco else tinta
}

internal fun TextView.aplicarLetrero(ruta: TransitRoute) {
    val color = ruta.colorLetrero(context)
    setBackgroundResource(R.drawable.x_route_sign)
    backgroundTintList = ColorStateList.valueOf(color)
    val colorContenido = ruta.colorTextoLetrero(context)
    setTextColor(colorContenido)
    val icono = ContextCompat.getDrawable(context, R.drawable.x_combi_letrero)?.mutate()
    icono?.setTint(colorContenido)
    setCompoundDrawablesRelativeWithIntrinsicBounds(icono, null, null, null)
    text = ruta.code
}

internal fun ImageButton.mostrarFavorito(ruta: TransitRoute, guardada: Boolean) {
    setImageResource(if (guardada) R.drawable.x_saved else R.drawable.x_heart)
    contentDescription = if (guardada) "Quitar ${ruta.code} de favoritas" else "Guardar ${ruta.code} en favoritas"
}


internal fun MenuPrincipal.adaptadorPasajero(
    rutas: List<TransitRoute>,
    pasajero: Personal,
    favoritas: Set<String>,
    actualizar: () -> Unit
): RutasAdapter = RutasAdapter(
    rutas, favoritas,
    detalle = { ruta ->
        startActivity(Intent(this, activity_detalle_ruta::class.java).putExtra("ruta", ruta.code))
    },
    textoAccion = getString(R.string.ruta_detalles),
    favorito = { ruta ->
        db.setFavorite(pasajero, ruta.code, ruta.code !in favoritas)
        actualizar()
    }
)
