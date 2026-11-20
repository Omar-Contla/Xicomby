package com.example.xicomby

import android.os.Bundle
import android.widget.EditText

class activity_registro : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_registro)
        mostrar(R.id.lblRol, rol.label)
        val campos = CamposPerfil(findViewById(R.id.camposPerfil))
        accion(R.id.lblRegresarInicio) { finish() }
        accion(R.id.btnRegistrar) {
            val perfil = campos.leer() ?: return@accion
            val password = texto(R.id.txtContrasena)
            val codigo = texto(R.id.txtRecuperacion)
            when {
                password.length < 8 -> findViewById<EditText>(R.id.txtContrasena).error = "Usa al menos 8 caracteres."
                codigo.length < 8 || codigo == password ->
                    findViewById<EditText>(R.id.txtRecuperacion).error = "Usa al menos 8 caracteres y un código distinto."
                db.register(perfil, rol, password, codigo) -> {
                    mensaje("Cuenta creada. Ya puedes iniciar sesión.")
                    finish()
                }
                else -> campos.indicarCorreoOcupado()
            }
        }
    }
}
