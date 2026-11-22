package com.example.xicomby

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class activity_buscar_ruta : PantallaXicomby() {
    private lateinit var lista: RecyclerView
    private lateinit var campo: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_buscar_ruta)
        if (cuenta == null) {
            volverAlInicio()
            return
        }
        lista = findViewById(R.id.listaRutas)
        campo = findViewById(R.id.txtBuscar)
        lista.layoutManager = LinearLayoutManager(this)
        if (savedInstanceState == null) {
            campo.setText(intent.getStringExtra(EXTRA_BUSQUEDA).orEmpty())
            campo.setSelection(campo.length())
        }
        campo.doAfterTextChanged { cargarResultados() }
        campo.setOnEditorActionListener { _, actionId, _ ->
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return@setOnEditorActionListener false
            WindowCompat.getInsetsController(window, campo).hide(WindowInsetsCompat.Type.ime())
            campo.clearFocus()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        if (::campo.isInitialized) cargarResultados()
    }

    private fun cargarResultados() {
        val rutas = db.buscarRutas(campo.text.toString())
        val vacio = findViewById<View>(R.id.lblVacio)
        vacio.isVisible = rutas.isEmpty()
        lista.adapter = RutasAdapter(
            rutas,
            emptySet(),
            detalle = { ir(activity_detalle_ruta::class.java, it.code) },
            textoAccion = getString(R.string.ruta_detalles)
        )
    }

    companion object {
        private const val EXTRA_BUSQUEDA = "busqueda"

        internal fun intent(context: Context, consulta: String): Intent =
            Intent(context, activity_buscar_ruta::class.java).putExtra(EXTRA_BUSQUEDA, consulta)
    }
}
