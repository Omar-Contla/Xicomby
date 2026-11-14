package com.example.xicomby

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MenuPrincipal : PantallaXicomby() {
    private lateinit var navigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_menu_principal)
        val usuario = cuenta ?: run { volverAlInicio(); return }
        navigation = findViewById(R.id.bottom_navigation)
        val admin = usuario.role == Role.Admin
        navigation.inflateMenu(if (admin) R.menu.bottom_nav_admin else R.menu.bottom_nav_menu)
        navigation.setOnItemSelectedListener { item ->
            mostrarSeccion(item.itemId)
            true
        }
        if (savedInstanceState == null) mostrarSeccion(if (admin) R.id.nav_gestion else R.id.nav_home)
    }

    fun selectTab(itemId: Int) {
        if (::navigation.isInitialized) navigation.selectedItemId = itemId
    }

    fun buscarRuta(query: String) {
        navigation.menu.findItem(R.id.nav_rutas).isChecked = true
        mostrar(RutasFragment.conBusqueda(query))
    }

    private fun mostrarSeccion(itemId: Int) {
        val fragment = when (itemId) {
            R.id.nav_rutas -> RutasFragment()
            R.id.nav_favoritos -> FavoritosFragment()
            R.id.nav_ajustes -> AjustesFragment()
            R.id.nav_gestion -> GestionFragment()
            else -> HomeFragment()
        }
        mostrar(fragment)
    }

    private fun mostrar(fragment: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).commit()
    }
}
