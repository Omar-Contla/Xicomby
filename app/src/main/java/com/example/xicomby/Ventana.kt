package com.example.xicomby

import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

internal fun AppCompatActivity.prepararVentana(fondo: Int = R.color.x_cafetal) {
    val color = getColor(fondo)
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(color))
    window.decorView.setBackgroundColor(color)
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista: View, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
        vista.setPadding(barras.left, barras.top, barras.right, maxOf(barras.bottom, teclado.bottom))
        WindowInsetsCompat.CONSUMED
    }
    findViewById<View>(R.id.btnRegresar)?.setOnClickListener { finish() }
}
