package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class activity_login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (cuentaActual() != null) {
            abrirMenu()
            return
        }
        val rol = rolDeAcceso
        val administrador = rol == Personal.ADMINISTRADOR
        setContentView(if (administrador) R.layout.activity_login_admin else R.layout.activity_login)
        prepararVentana(if (administrador) R.color.x_cafetal else R.color.x_noche)

        val correo = findViewById<EditText>(R.id.txtUsuario)
        val contrasena = findViewById<EditText>(R.id.txtContrasena)
        findViewById<View>(R.id.btnAccesoAdmin)?.setOnClickListener {
            startActivity(Intent(this, activity_seleccion_rol::class.java))
        }
        findViewById<View>(R.id.lblCrearCuenta).setOnClickListener {
            startActivity(Intent(this, activity_registro::class.java).putExtra("rol", rol))
        }
        findViewById<View>(R.id.lblOlvideContrasena).setOnClickListener {
            startActivity(Intent(this, activity_recuperar_contrasena::class.java).putExtra("rol", rol))
        }
        findViewById<View>(R.id.btnIngresar).setOnClickListener {
            val email = correo.text.toString().trim()
            val clave = contrasena.text.toString()
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                correo.error = "Escribe un correo válido."
                return@setOnClickListener
            }
            if (clave.isEmpty()) {
                contrasena.error = "Escribe la contraseña."
                return@setOnClickListener
            }
            val usuario = DatabaseHelper(this).use { it.login(email, rol, clave) }
            if (usuario == null) {
                Toast.makeText(this, "Correo o contraseña incorrectos para este perfil.", Toast.LENGTH_SHORT).show()
            } else {
                abrirMenu(usuario)
            }
        }
    }
}
