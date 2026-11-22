package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_nueva_parada : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nueva_parada)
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

        findViewById<View>(R.id.btnGuardar).setOnClickListener {
            val nombreParada = campoParada.text.toString().trim()
            if (nombreParada.isBlank()) {
                error.setText(R.string.parada_nombre_requerido)
                return@setOnClickListener
            }
            val paradas = ruta.stops + nombreParada
            val guardada = DatabaseHelper(this).use { it.updateStops(administrador, ruta, paradas) }
            if (guardada) {
                Toast.makeText(this, "Paradas actualizadas.", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                error.setText(R.string.registro_cambio)
            }
        }
    }
}
