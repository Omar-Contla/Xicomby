package com.example.xicomby

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts

class activity_editar_ruta : FormularioRuta() {
    private val eliminar = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_editar_ruta)
        val ruta = rutaActual() ?: return
        preparar(ruta, savedInstanceState == null)
        accion(R.id.btnGestionParadas) { ir(activity_paradas::class.java, ruta.code) }
        accion(R.id.btnGestionHorario) {
            val actual = rutaActual() ?: return@accion
            val editar = listOf(actual.frequency, actual.first, actual.last).any(String::isNotBlank)
            ir(if (editar) activity_editar_horario::class.java else activity_nuevo_horario::class.java, actual.code)
        }
        accion(R.id.btnEliminar) {
            eliminar.launch(Intent(this, activity_eliminar_registro::class.java).putExtra("ruta", ruta.code))
        }
    }
}
