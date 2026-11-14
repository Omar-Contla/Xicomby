package com.example.xicomby

import android.os.Bundle
import android.util.Patterns

class activity_recuperar_contrasena : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_recuperar_contrasena)
        mostrar(R.id.lblRol, rol.label)
        accion(R.id.lblRegresarInicio) { finish() }
        accion(R.id.btnRecuperar) {
            val correo = texto(R.id.txtUsuario).trim()
            val password = texto(R.id.txtContrasena)
            val codigo = texto(R.id.txtRecuperacion)
            when {
                !Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> mensaje("Escribe un correo válido.")
                password.length < 8 || codigo.length < 8 || password == codigo ->
                    mensaje("Usa una contraseña de al menos 8 caracteres, distinta del código.")
                db.resetPassword(correo, rol, codigo, password) -> {
                    mensaje("Contraseña actualizada.")
                    finish()
                }
                else -> mensaje("Verifica tu correo y código de recuperación.")
            }
        }
    }
}
