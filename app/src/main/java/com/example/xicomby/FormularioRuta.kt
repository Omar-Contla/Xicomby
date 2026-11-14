package com.example.xicomby

import android.widget.EditText
import android.widget.CompoundButton
import java.util.Locale

abstract class FormularioRuta : PantallaXicomby() {
    internal fun preparar(ruta: TransitRoute?, inicial: Boolean) {
        val administrador = cuenta?.takeIf { it.role == Role.Admin } ?: run { finish(); return }
        findViewById<EditText>(R.id.txtClave).isEnabled = ruta == null
        if (ruta != null && inicial) {
            mostrar(R.id.txtClave, ruta.code)
            mostrar(R.id.txtRuta, ruta.title)
            findViewById<CompoundButton>(R.id.switchServicio).isChecked = ruta.active
        }
        accion(R.id.btnGuardar) {
            val actual = if (ruta != null) (rutaActual() ?: return@accion) else null
            val clave = ruta?.code ?: texto(R.id.txtClave).trim().uppercase(Locale.ROOT)
            val nombre = texto(R.id.txtRuta).trim()
            val frecuencia = actual?.frequency ?: texto(R.id.txtFrecuencia).trim()
            val primera = actual?.first ?: texto(R.id.txtSalida).trim()
            val ultima = actual?.last ?: texto(R.id.txtLlegada).trim()
            val formato = Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]")
            val paradas = actual?.stops ?: texto(R.id.txtParadas).lines().map(String::trim).filter(String::isNotBlank)
            val activa = findViewById<CompoundButton>(R.id.switchServicio).isChecked
            val error = when {
                !clave.matches(Regex("[A-Z0-9][A-Z0-9-]{0,11}")) -> "Escribe una clave válida de hasta 12 caracteres."
                nombre.isBlank() -> "Escribe el nombre de la ruta."
                frecuencia.isNotEmpty() && (frecuencia.toIntOrNull() ?: 0) <= 0 -> "Escribe una frecuencia mayor que cero."
                listOf(primera, ultima).any { it.isNotBlank() && !formato.matches(it) } -> "Usa el formato HH:mm."
                else -> null
            }
            if (error != null) {
                mostrar(R.id.lblError, error)
                return@accion
            }
            val cambios = TransitRoute(clave, nombre, frecuencia, primera, ultima, paradas, activa)
            if (db.saveRoute(administrador, cambios, ruta?.code)) {
                mensaje("Ruta guardada.")
                finish()
            } else mostrar(R.id.lblError, "La clave ya existe o la ruta dejó de estar disponible.")
        }
    }
}
