package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.xicomby.activity_nuevo_horario.Companion.configurarSelectoresHorario
import java.util.Locale

class activity_nueva_ruta : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nueva_ruta)
        val contenido = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(contenido) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(barras.left, barras.top, barras.right, maxOf(barras.bottom, teclado.bottom))
            WindowInsetsCompat.CONSUMED
        }
        findViewById<View>(R.id.btnRegresar).setOnClickListener { finish() }

        val idCuenta = getSharedPreferences("xicomby", MODE_PRIVATE).getLong("session", -1)
        val administrador = DatabaseHelper(this).use { it.obtenerPersonal(idCuenta) }
        if (administrador?.rol != Personal.ADMINISTRADOR) {
            finish()
            return
        }

        val campoClave = findViewById<EditText>(R.id.txtClave)
        val campoNombre = findViewById<EditText>(R.id.txtRuta)
        val campoParadas = findViewById<EditText>(R.id.txtParadas)
        val campoFrecuencia = findViewById<EditText>(R.id.txtFrecuencia)
        val campoPrimera = findViewById<EditText>(R.id.txtSalida)
        val campoUltima = findViewById<EditText>(R.id.txtLlegada)
        val servicio = findViewById<CompoundButton>(R.id.switchServicio)
        val error = findViewById<TextView>(R.id.lblError)
        configurarSelectoresHorario(campoFrecuencia, campoPrimera, campoUltima)
        val formatoClave = Regex("[A-Z0-9][A-Z0-9-]{0,11}")
        val formatoHora = Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]")
        findViewById<View>(R.id.btnGuardar).setOnClickListener {
            val clave = campoClave.text.toString().trim().uppercase(Locale.ROOT)
            val nombre = campoNombre.text.toString().trim()
            val frecuencia = campoFrecuencia.text.toString().trim()
            val primera = campoPrimera.text.toString().trim()
            val ultima = campoUltima.text.toString().trim()
            val validacion = when {
                !formatoClave.matches(clave) -> "Escribe una clave válida de hasta 12 caracteres."
                nombre.isBlank() -> "Escribe el nombre de la ruta."
                frecuencia.isNotEmpty() && (frecuencia.toIntOrNull() ?: 0) <= 0 -> "Escribe una frecuencia mayor que cero."
                listOf(primera, ultima).any { it.isNotBlank() && !formatoHora.matches(it) } -> "Usa el formato HH:mm."
                else -> null
            }
            if (validacion != null) {
                error.text = validacion
                return@setOnClickListener
            }

            val paradas = campoParadas.text.lines().map(String::trim).filter(String::isNotBlank)
            val ruta = TransitRoute(clave, nombre, frecuencia, primera, ultima, paradas, servicio.isChecked)
            val guardada = DatabaseHelper(this).use { it.createRoute(administrador, ruta) }
            if (guardada) {
                Toast.makeText(this, "Ruta guardada.", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                error.setText(R.string.ruta_clave_duplicada)
            }
        }
    }
}
