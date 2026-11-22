package com.example.xicomby

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_editar_ruta : AppCompatActivity() {
    private val eliminar = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_ruta)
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
        val campoClave = findViewById<EditText>(R.id.txtClave)
        val campoNombre = findViewById<EditText>(R.id.txtRuta)
        val servicio = findViewById<CompoundButton>(R.id.switchServicio)
        val error = findViewById<TextView>(R.id.lblError)
        campoClave.isEnabled = false
        if (savedInstanceState == null) {
            campoClave.setText(ruta.code)
            campoNombre.setText(ruta.title)
            servicio.isChecked = ruta.active
        }

        findViewById<View>(R.id.btnGuardar).setOnClickListener {
            val nombre = campoNombre.text.toString().trim()
            if (nombre.isBlank()) {
                error.setText(R.string.ruta_nombre_requerido)
                return@setOnClickListener
            }
            val actualizada = DatabaseHelper(this).use {
                it.updateRoute(administrador, ruta, nombre, servicio.isChecked)
            }
            if (actualizada) {
                Toast.makeText(this, "Ruta guardada.", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                error.setText(R.string.registro_cambio)
            }
        }
        findViewById<View>(R.id.btnGestionParadas).setOnClickListener {
            startActivity(Intent(this, activity_paradas::class.java).putExtra("ruta", ruta.code))
        }
        findViewById<View>(R.id.btnGestionHorario).setOnClickListener {
            val actual = DatabaseHelper(this).use { db -> db.routes().firstOrNull { it.code == ruta.code } }
            if (actual == null) {
                Toast.makeText(this, "La ruta ya no está disponible.", Toast.LENGTH_SHORT).show()
                finish()
                return@setOnClickListener
            }
            val destino = if (actual.tieneHorario) activity_editar_horario::class.java else activity_nuevo_horario::class.java
            startActivity(Intent(this, destino).putExtra("ruta", actual.code))
        }
        findViewById<View>(R.id.btnEliminar).setOnClickListener {
            val confirmacion = Intent(this, activity_eliminar_registro::class.java)
                .putExtra(activity_eliminar_registro.EXTRA_TIPO, activity_eliminar_registro.TIPO_RUTA)
                .putExtra(activity_eliminar_registro.EXTRA_RUTA, ruta.code)
            eliminar.launch(confirmacion)
        }
    }
}
