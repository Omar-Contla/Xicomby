package com.example.xicomby

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

internal class ParadasAdapter(private val paradas: List<String>, private val editar: (Int) -> Unit) :
    RecyclerView.Adapter<ParadasAdapter.ParadaViewHolder>() {

    class ParadaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.lblParada)
        val editar: View = view.findViewById(R.id.btnEditar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ParadaViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_parada, parent, false))

    override fun getItemCount() = paradas.size

    override fun onBindViewHolder(holder: ParadaViewHolder, position: Int) {
        holder.nombre.text = "${position + 1}. ${paradas[position]}"
        holder.editar.setOnClickListener {
            val index = holder.adapterPosition
            if (index != RecyclerView.NO_POSITION) editar(index)
        }
    }
}
