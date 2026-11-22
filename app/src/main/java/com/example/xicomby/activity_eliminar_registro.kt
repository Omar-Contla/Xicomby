package com.example.xicomby

import android.database.SQLException
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_eliminar_registro : AppCompatActivity() {
    companion object {
        const val EXTRA_TIPO = "tipo"
        const val EXTRA_RUTA = "ruta"
        const val EXTRA_INDICE = "indice"
        const val EXTRA_PARADA = "parada"
        const val TIPO_RUTA = "RUTA"
        const val TIPO_PARADA = "PARADA"
        const val TIPO_HORARIO = "HORARIO"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_eliminar_registro)

        val contenido = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(contenido) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
            vista.setPadding(barras.left, barras.top, barras.right, maxOf(barras.bottom, teclado.bottom))
            WindowInsetsCompat.CONSUMED
        }
        findViewById<View>(R.id.btnRegresar).setOnClickListener { finish() }
        findViewById<View>(R.id.btnCancelar).setOnClickListener { finish() }

        val idCuenta = getSharedPreferences("xicomby", MODE_PRIVATE).getLong("session", -1)
        val codigo = intent.getStringExtra(EXTRA_RUTA).orEmpty()
        val (administrador, ruta) = DatabaseHelper(this).use { db ->
            val usuario = db.obtenerPersonal(idCuenta)?.takeIf { it.rol == Personal.ADMINISTRADOR }
            if (usuario == null) {
                finish()
                return
            }
            val registro = db.routes().firstOrNull { it.code == codigo }
            if (registro == null) {
                Toast.makeText(this, "La ruta ya no está disponible.", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            usuario to registro
        }

        val tipo = intent.getStringExtra(EXTRA_TIPO)
        val indice = intent.getIntExtra(EXTRA_INDICE, -1)
        val lugar = "${ruta.code} · ${ruta.title}"
        val titulo: Int
        val mensaje: String
        when (tipo) {
            TIPO_RUTA -> {
                titulo = R.string.registro_eliminar_ruta
                mensaje = getString(R.string.registro_confirmar_ruta, lugar)
            }
            TIPO_PARADA -> {
                val parada = ruta.stops.getOrNull(indice)
                if (parada == null || parada != intent.getStringExtra(EXTRA_PARADA)) {
                    Toast.makeText(this, R.string.registro_cambio, Toast.LENGTH_SHORT).show()
                    finish()
                    return
                }
                titulo = R.string.registro_eliminar_parada
                mensaje = getString(R.string.registro_confirmar_parada, parada, lugar)
            }
            TIPO_HORARIO -> {
                titulo = R.string.registro_eliminar_horario
                mensaje = getString(R.string.registro_confirmar_horario, lugar)
            }
            else -> {
                finish()
                return
            }
        }

        findViewById<TextView>(R.id.lblTituloEliminar).setText(titulo)
        findViewById<TextView>(R.id.lblConfirmar).text = mensaje
        val confirmar = findViewById<Button>(R.id.btnEliminar)
        confirmar.setText(titulo)
        confirmar.setOnClickListener {
            confirmar.isEnabled = false
            val eliminado = try {
                DatabaseHelper(this).use { db ->
                    when (tipo) {
                        TIPO_RUTA -> db.deleteRoute(administrador, ruta.code)
                        TIPO_PARADA -> {
                            val paradas = ruta.stops.toMutableList()
                            paradas.removeAt(indice)
                            db.updateStops(administrador, ruta, paradas)
                        }
                        TIPO_HORARIO -> {
                            val horario = ruta.copy(frequency = "", first = "", last = "")
                            db.updateSchedule(administrador, ruta, horario)
                        }
                        else -> false
                    }
                }
            } catch (_: SQLException) {
                false
            }
            if (eliminado) {
                Toast.makeText(this, R.string.registro_eliminado, Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            } else {
                confirmar.isEnabled = true
                Toast.makeText(this, R.string.registro_cambio, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
