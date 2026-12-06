package com.example.xicomby

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewStub
import android.widget.PopupMenu
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MenuPrincipal : AppCompatActivity() {
    internal lateinit var db: DatabaseHelper
        private set
    internal val cuenta get() = db.obtenerPersonal(idCuentaActual)
    private lateinit var barra: BottomNavigationView
    private var administrador = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_principal)
        prepararVentana()

        db = DatabaseHelper(this)
        val usuario = cuenta ?: run { mostrarLogin(); return }
        administrador = usuario.rol == Personal.ADMINISTRADOR
        barra = inflarBarraNavegacion(this, administrador)
        barra.setOnItemSelectedListener { item ->
            mostrarSeccion(item.itemId)
            true
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (barra.selectedItemId == R.id.nav_home) finish() else selectTab(R.id.nav_home)
            }
        })
        if (savedInstanceState == null) handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        actualizarPerfil()
    }

    override fun onDestroy() {
        if (::db.isInitialized) db.close()
        super.onDestroy()
    }

    internal fun configurarEncabezado(vista: View) {
        vista.findViewById<TextView>(R.id.marcaMenu).text =
            if (administrador) "Xicomby · Administración" else getString(R.string.app_name)
        vista.findViewById<TextView>(R.id.btnPerfilMenu).text = cuenta?.iniciales
        vista.findViewById<View>(R.id.marcaInicio).setOnClickListener { selectTab(R.id.nav_home) }
        vista.findViewById<View>(R.id.accesoAjustesMenu).setOnClickListener { selectTab(R.id.nav_ajustes) }
        configurarMenuOpciones(this, vista.findViewById(R.id.btnMenu), administrador, ::selectTab)
    }

    internal fun actualizarPerfil() {
        findViewById<TextView>(R.id.btnPerfilMenu)?.text = cuenta?.iniciales
    }

    private fun handleIntent(intent: Intent) {
        if (!::barra.isInitialized) return
        val seccion = intent.getIntExtra(EXTRA_SECCION, R.id.nav_home)
        selectTab(if (barra.menu.findItem(seccion) != null) seccion else R.id.nav_home)
    }

    internal fun selectTab(itemId: Int) {
        if (barra.selectedItemId != itemId) {
            barra.selectedItemId = itemId
        } else if (supportFragmentManager.findFragmentById(R.id.fragment_container) == null) {
            mostrarSeccion(itemId)
        }
    }

    private fun mostrarSeccion(itemId: Int) {
        val fragment = when (itemId) {
            R.id.nav_gestion -> GestionRutasFragment()
            R.id.nav_rutas -> RutasFragment()
            R.id.nav_paradas -> ParadasFragment()
            R.id.nav_horarios -> if (administrador) GestionHorariosFragment() else HorariosFragment()
            R.id.nav_favoritos -> FavoritosFragment()
            R.id.nav_ajustes -> AjustesFragment()
            else -> if (administrador) PanelFragment() else HomeFragment()
        }
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    companion object {
        private const val EXTRA_SECCION = "target_tab"

        internal fun intentSeccion(context: Context, seccion: Int): Intent =
            Intent(context, MenuPrincipal::class.java).putExtra(EXTRA_SECCION, seccion)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        internal fun volverASeccion(actividad: AppCompatActivity, seccion: Int) {
            actividad.startActivity(intentSeccion(actividad, seccion))
            actividad.finish()
        }

        internal fun configurarNavegacionFormulario(
            actividad: AppCompatActivity,
            seccion: Int,
            administrador: Boolean
        ) {
            val barra = inflarBarraNavegacion(actividad, administrador)
            barra.selectedItemId = seccion
            barra.setOnItemSelectedListener { item ->
                volverASeccion(actividad, item.itemId)
                true
            }
            barra.setOnItemReselectedListener { item -> volverASeccion(actividad, item.itemId) }
            actividad.findViewById<View>(R.id.marcaInicio)?.setOnClickListener {
                volverASeccion(actividad, R.id.nav_home)
            }
            configurarMenuOpciones(actividad, actividad.findViewById(R.id.btnMenu), administrador) {
                volverASeccion(actividad, it)
            }
        }

        private fun inflarBarraNavegacion(
            actividad: AppCompatActivity,
            administrador: Boolean
        ): BottomNavigationView {
            val barraId = if (administrador) R.id.barra_administrador else R.id.barra_pasajero
            return actividad.findViewById<ViewStub>(barraId).inflate() as BottomNavigationView
        }

        private fun configurarMenuOpciones(
            actividad: AppCompatActivity,
            boton: View,
            administrador: Boolean,
            abrirSeccion: (Int) -> Unit
        ) {
            boton.setOnClickListener {
                val opciones = PopupMenu(actividad, boton)
                if (administrador) {
                    opciones.menu.add(0, R.id.btnNuevaRuta, 0, "Registrar nueva ruta")
                    opciones.menu.add(0, R.id.nav_paradas, 1, "Paradas")
                } else {
                    opciones.menu.add(0, R.id.btnMapaInicio, 0, "Mapa y paradas")
                }
                opciones.menu.add(0, R.id.nav_horarios, 2, "Horarios")
                opciones.menu.add(0, R.id.nav_ajustes, 3, "Ajustes")
                opciones.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.btnNuevaRuta -> actividad.startActivity(Intent(actividad, activity_nueva_ruta::class.java))
                        R.id.btnMapaInicio -> actividad.startActivity(Intent(actividad, activity_mapa_ruta::class.java))
                        else -> abrirSeccion(item.itemId)
                    }
                    true
                }
                opciones.show()
            }
        }
    }
}
