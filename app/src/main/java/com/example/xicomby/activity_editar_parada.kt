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

class activity_editar_parada : AppCompatActivity() {
    private val eliminar = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_parada)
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
        val campoParada = findViewById<EditText>(R.id.txtParada)
        val error = findViewById<TextView>(R.id.lblError)
        findViewById<TextView>(R.id.lblRuta).text = ruta.title

        val indice = intent.getIntExtra("parada", -1)
        val parada = ruta.stops.getOrNull(indice)
        if (parada == null) {
            finish()
            return
        }
        if (savedInstanceState == null) campoParada.setText(parada)

        findViewById<View>(R.id.btnGuardar).setOnClickListener {
            val nombreParada = campoParada.text.toString().trim()
            if (nombreParada.isBlank()) {
                error.setText(R.string.parada_nombre_requerido)
                return@setOnClickListener
            }
            val paradas = ruta.stops.toMutableList().apply { set(indice, nombreParada) }
            val guardada = DatabaseHelper(this).use { it.updateStops(administrador, ruta, paradas) }
            if (guardada) {
                Toast.makeText(this, "Paradas actualizadas.", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                error.setText(R.string.registro_cambio)
            }
        }
        findViewById<View>(R.id.btnEliminar).setOnClickListener {
            val confirmacion = Intent(this, activity_eliminar_registro::class.java)
                .putExtra(activity_eliminar_registro.EXTRA_TIPO, activity_eliminar_registro.TIPO_PARADA)
                .putExtra(activity_eliminar_registro.EXTRA_RUTA, ruta.code)
                .putExtra(activity_eliminar_registro.EXTRA_INDICE, indice)
                .putExtra(activity_eliminar_registro.EXTRA_PARADA, parada)
            eliminar.launch(confirmacion)
        }
    }
}
