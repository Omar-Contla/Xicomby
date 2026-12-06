package com.example.xicomby

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import android.util.Patterns
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged

class activity_recuperar_contrasena : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar_contrasena)
        prepararVentana()
        val rol = rolDeAcceso
        findViewById<TextView>(R.id.lblRol).setText(
            if (rol == Personal.ADMINISTRADOR) R.string.rol_administrador else R.string.rol_pasajero
        )
        val confirmar = findViewById<EditText>(R.id.txtConfirmarContrasena)
        confirmar.doAfterTextChanged { confirmar.error = null }
        findViewById<View>(R.id.lblRegresarInicio).setOnClickListener { finish() }
        findViewById<View>(R.id.btnRecuperar).setOnClickListener {
            val correo = findViewById<EditText>(R.id.txtUsuario).text.toString().trim()
            val password = findViewById<EditText>(R.id.txtContrasena).text.toString()
            val codigo = findViewById<EditText>(R.id.txtRecuperacion).text.toString()
            when {
                !Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> Toast.makeText(this, "Escribe un correo válido.", Toast.LENGTH_SHORT).show()
                password.length < 8 || codigo.length < 8 || password == codigo ->
                    Toast.makeText(this, "Usa una contraseña de al menos 8 caracteres, distinta del código.", Toast.LENGTH_SHORT).show()
                password != confirmar.text.toString() -> {
                    confirmar.error = getString(R.string.contrasenas_no_coinciden)
                    confirmar.requestFocus()
                }
                DatabaseHelper(this).use { it.resetPassword(correo, rol, codigo, password) } -> {
                    Toast.makeText(this, "Contraseña actualizada.", Toast.LENGTH_SHORT).show()
                    finish()
                }
                else -> Toast.makeText(this, "Verifica tu correo y código de recuperación.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
