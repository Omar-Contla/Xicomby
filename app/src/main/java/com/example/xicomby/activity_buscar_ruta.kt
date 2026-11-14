package com.example.xicomby

import android.os.Bundle
import android.widget.EditText
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class activity_buscar_ruta : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_buscar_ruta)
        val usuario = cuenta ?: run { volverAlInicio(); return }
        val lista = findViewById<RecyclerView>(R.id.listaRutas)
        val campo = findViewById<EditText>(R.id.txtBuscar)
        lista.layoutManager = LinearLayoutManager(this)
        val admin = usuario.role == Role.Admin
        fun cargar() {
            val favoritas = db.favorites(usuario)
            val rutas = db.routes().filter { it.coincide(campo.text.toString()) }
            mostrar(R.id.lblVacio, if (rutas.isEmpty()) "No encontramos rutas." else "")
            lista.adapter = RutasAdapter(rutas, favoritas,
                { ir(if (admin) activity_editar_ruta::class.java else activity_detalle_ruta::class.java, it.code) },
                if (admin) null else { ruta ->
                    db.setFavorite(usuario, ruta.code, ruta.code !in favoritas)
                    cargar()
                })
        }
        campo.doAfterTextChanged { cargar() }
        cargar()
    }

    override fun onRestart() {
        super.onRestart()
        val campo = findViewById<EditText>(R.id.txtBuscar)
        campo.setText(campo.text.toString())
    }
}
