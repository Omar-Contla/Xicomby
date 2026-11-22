package com.example.xicomby

import android.os.Bundle
import android.util.Patterns
import android.widget.EditText

class activity_login : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_login)
        mostrar(R.id.lblRol, etiquetaRol)
        accion(R.id.lblCrearCuenta) { ir(activity_registro::class.java) }
        accion(R.id.lblOlvideContrasena) { ir(activity_recuperar_contrasena::class.java) }
        accion(R.id.btnIngresar) {
            val correo = texto(R.id.txtUsuario).trim()
            val password = texto(R.id.txtContrasena)
            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                findViewById<EditText>(R.id.txtUsuario).error = "Escribe un correo válido."
                return@accion
            }
            if (password.isEmpty()) {
                findViewById<EditText>(R.id.txtContrasena).error = "Escribe la contraseña."
                return@accion
            }
            val usuario = db.login(correo, rol, password)
            if (usuario == null) mensaje("Correo o contraseña incorrectos para este perfil.")
            else iniciarSesion(usuario)
        }
    }
}
