package com.example.xicomby

import android.app.TimePickerDialog
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar
import java.util.Locale

class activity_nuevo_horario : AppCompatActivity() {
    companion object {
        // Selectores tomados de ClinicaVeterinaria (configurarLista y selector de hora).
        internal fun AppCompatActivity.configurarSelectoresHorario(frecuencia: EditText, salida: EditText, llegada: EditText) {
            configurarLista(
                frecuencia,
                R.string.horario_elegir_frecuencia,
                R.array.frecuencias_horario,
                R.string.horario_otra_frecuencia to R.string.horario_escribir_frecuencia
            )
            configurarHora(salida, R.string.horario_elegir_salida)
            configurarHora(llegada, R.string.horario_elegir_llegada)
        }

        internal fun EditText.prepararSelector() {
            keyListener = null
            showSoftInputOnFocus = false
            isFocusableInTouchMode = false
            isFocusable = true
        }

        internal fun EditText.asignarSeleccion(valor: String) {
            setText(valor)
            error = null
        }

        internal fun AppCompatActivity.configurarLista(
            campo: EditText,
            titulo: Int,
            lista: Int,
            otraOpcion: Pair<Int, Int>? = null
        ) {
            campo.prepararSelector()
            campo.setOnClickListener {
                val actual = campo.text.toString()
                val opciones = resources.getStringArray(lista).toMutableList()
                if (actual.isNotBlank() && actual !in opciones) opciones.add(actual)
                val indiceOtra = opciones.size
                if (otraOpcion != null) opciones.add(getString(otraOpcion.first))

                AlertDialog.Builder(this)
                    .setTitle(titulo)
                    .setSingleChoiceItems(opciones.toTypedArray(), opciones.indexOf(actual)) { dialogo, indice ->
                        dialogo.dismiss()
                        if (otraOpcion != null && indice == indiceOtra) {
                            mostrarOtraOpcion(campo, otraOpcion.first, otraOpcion.second)
                        } else {
                            campo.asignarSeleccion(opciones[indice])
                        }
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        }

        internal fun AppCompatActivity.configurarHora(campo: EditText, titulo: Int) {
            campo.prepararSelector()
            campo.setOnClickListener {
                val ahora = Calendar.getInstance()
                val guardada = Regex("([01]?[0-9]|2[0-3]):([0-5][0-9])").matchEntire(campo.text.toString().trim())
                val horas = guardada?.groupValues?.get(1)?.toInt() ?: ahora.get(Calendar.HOUR_OF_DAY)
                val minutos = guardada?.groupValues?.get(2)?.toInt() ?: ahora.get(Calendar.MINUTE)
                TimePickerDialog(this, { _, horaElegida, minutoElegido ->
                    campo.asignarSeleccion(String.format(Locale.ROOT, "%02d:%02d", horaElegida, minutoElegido))
                }, horas, minutos, true).apply { setTitle(titulo) }.show()
            }
        }

        private fun AppCompatActivity.mostrarOtraOpcion(destino: EditText, titulo: Int, indicacion: Int) {
            val campo = EditText(this).apply {
                setSingleLine()
                inputType = InputType.TYPE_CLASS_NUMBER
                setHint(indicacion)
            }
            val margen = (24 * resources.displayMetrics.density).toInt()
            val contenedor = FrameLayout(this).apply {
                setPadding(margen, 0, margen, 0)
                addView(campo)
            }
            val dialogo = AlertDialog.Builder(this)
                .setTitle(titulo)
                .setView(contenedor)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val texto = campo.text.toString().trim()
                if ((texto.toIntOrNull() ?: 0) <= 0) {
                    campo.error = getString(R.string.horario_frecuencia_invalida)
                } else {
                    destino.asignarSeleccion(texto)
                    dialogo.dismiss()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nuevo_horario)
        val contenido = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(contenido) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(barras.left, barras.top, barras.right, maxOf(barras.bottom, teclado.bottom))
            WindowInsetsCompat.CONSUMED
        }
        findViewById<View>(R.id.btnRegresar).setOnClickListener { finish() }

        val idCuenta = getSharedPreferences("xicomby", MODE_PRIVATE).getLong("session", -1)
        val codigoRuta = intent.getStringExtra("ruta").orEmpty()
        val (administrador, ruta) = DatabaseHelper(this).use { db ->
            val usuario = db.obtenerPersonal(idCuenta)?.takeIf { it.rol == Personal.ADMINISTRADOR }
            if (usuario == null) {
                finish()
                return
            }
            val registro = db.routes().firstOrNull { it.code == codigoRuta }
            if (registro == null) {
                Toast.makeText(this, "La ruta ya no está disponible.", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            usuario to registro
        }
        val frecuencia = findViewById<EditText>(R.id.txtFrecuencia)
        val primera = findViewById<EditText>(R.id.txtSalida)
        val ultima = findViewById<EditText>(R.id.txtLlegada)
        val error = findViewById<TextView>(R.id.lblError)
        findViewById<TextView>(R.id.lblRuta).text = ruta.title
        configurarSelectoresHorario(frecuencia, primera, ultima)

        val formato = Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]")
        findViewById<View>(R.id.btnGuardar).setOnClickListener {
            val minutos = frecuencia.text.toString().trim()
            val salida = primera.text.toString().trim()
            val llegada = ultima.text.toString().trim()
            if ((minutos.toIntOrNull() ?: 0) <= 0) {
                error.setText(R.string.horario_frecuencia_invalida)
                return@setOnClickListener
            }
            if (!formato.matches(salida) || !formato.matches(llegada)) {
                error.setText(R.string.horario_formato_invalido)
                return@setOnClickListener
            }
            val horario = ruta.copy(frequency = minutos, first = salida, last = llegada)
            val guardado = DatabaseHelper(this).use { it.updateSchedule(administrador, ruta, horario) }
            if (guardado) {
                Toast.makeText(this, "Horario actualizado.", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                error.setText(R.string.registro_cambio)
            }
        }
    }
}
