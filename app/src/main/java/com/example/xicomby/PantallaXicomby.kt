package com.example.xicomby

import android.content.Intent
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.max

open class PantallaXicomby : AppCompatActivity() {
    private val database = lazy { DatabaseHelper(applicationContext) }
    internal val db get() = database.value
    private val preferences by lazy { getSharedPreferences("xicomby", MODE_PRIVATE) }

    internal fun cargarPantalla(layout: Int) {
        enableEdgeToEdge()
        setContentView(layout)
        val root = findViewById<android.view.View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, max(bars.bottom, keyboard.bottom))
            WindowInsetsCompat.CONSUMED
        }
        findViewById<android.view.View>(R.id.btnRegresar)?.setOnClickListener { finish() }
    }

    internal val cuenta get() = db.obtenerPersonal(preferences.getLong("session", -1))
    internal val rol get() = if (intent.getStringExtra("rol") == Personal.ADMINISTRADOR) {
        Personal.ADMINISTRADOR
    } else {
        Personal.PASAJERO
    }
    internal val etiquetaRol get() = getString(
        if (rol == Personal.ADMINISTRADOR) R.string.rol_administrador else R.string.rol_pasajero
    )
    internal val clave get() = intent.getStringExtra("ruta").orEmpty()

    internal fun ir(destino: Class<*>, ruta: String? = null) {
        startActivity(Intent(this, destino).putExtra("rol", rol).putExtra("ruta", ruta))
    }

    internal fun iniciarSesion(account: Personal) {
        preferences.edit().putLong("session", account.id).apply()
        abrirMenu()
    }

    internal fun abrirMenu() = reiniciar(MenuPrincipal::class.java)

    internal fun volverAlInicio() {
        preferences.edit().remove("session").apply()
        reiniciar(activity_bienvenida::class.java)
    }

    private fun reiniciar(destino: Class<*>) {
        startActivity(Intent(this, destino).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }

    internal fun texto(id: Int) = findViewById<EditText>(id).text.toString()
    internal fun mostrar(id: Int, valor: CharSequence) { findViewById<TextView>(id).text = valor }
    internal fun accion(id: Int, ejecutar: () -> Unit) { findViewById<android.view.View>(id).setOnClickListener { ejecutar() } }
    internal fun mensaje(texto: String) { Toast.makeText(this, texto, Toast.LENGTH_SHORT).show() }

    internal fun rutaActual(): TransitRoute? {
        if (cuenta == null) {
            volverAlInicio()
            return null
        }
        return db.routes().firstOrNull { it.code == clave } ?: run {
            mensaje("La ruta ya no está disponible.")
            finish()
            null
        }
    }

    override fun onDestroy() {
        if (database.isInitialized()) database.value.close()
        super.onDestroy()
    }
}
