package com.example.xicomby

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class activity_cerrar_sesion : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cerrar_sesion)
        prepararVentana()
        val usuario = cuentaActual() ?: run { mostrarLogin(); return }
        MenuPrincipal.configurarNavegacionFormulario(this, R.id.nav_ajustes, usuario.rol == Personal.ADMINISTRADOR)
        findViewById<View>(R.id.btnCancelar).setOnClickListener { finish() }
        findViewById<View>(R.id.btnCerrarSesion).setOnClickListener { mostrarLogin(cerrarSesion = true) }
    }
}
