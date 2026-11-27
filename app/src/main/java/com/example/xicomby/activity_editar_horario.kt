package com.example.xicomby

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.xicomby.activity_nuevo_horario.Companion.configurarSelectoresHorario

class activity_editar_horario : AppCompatActivity() {
    private val eliminar = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_horario)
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
        if (savedInstanceState == null) {
            frecuencia.setText(ruta.frequency)
            primera.setText(ruta.first)
            ultima.setText(ruta.last)
        }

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
        findViewById<View>(R.id.btnEliminar).setOnClickListener {
            val confirmacion = Intent(this, activity_eliminar_registro::class.java)
                .putExtra(activity_eliminar_registro.EXTRA_TIPO, activity_eliminar_registro.TIPO_HORARIO)
                .putExtra(activity_eliminar_registro.EXTRA_RUTA, ruta.code)
            eliminar.launch(confirmacion)
        }
    }
}
