package dam.pmdm.tarea3

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth

/**
 * [MainActivity] actúa como el contenedor principal (Host) de la aplicación.
 * * Implementa un patrón de diseño basado en un único Activity (Single Activity Architecture)
 * con un menú de navegación lateral ([DrawerLayout]) y utiliza el componente
 * Jetpack Navigation para gestionar el flujo entre pantallas.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
class MainActivity : AppCompatActivity() {

    /** Configuración para gestionar el comportamiento de la barra superior y el Drawer */
    private lateinit var appBarConfiguration: AppBarConfiguration

    /** Referencia al contenedor del menú lateral */
    private lateinit var drawerLayout: DrawerLayout

    /**
     * Inicializa la estructura principal de la interfaz, la navegación y la cabecera de usuario.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- 1. Configuración de la Barra de Herramientas (Toolbar) ---
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // --- 2. Inicialización de Componentes de Navegación ---
        drawerLayout = findViewById(R.id.drawer_layout)
        val navView: NavigationView = findViewById(R.id.nav_view)

        // El NavController es el encargado de realizar los cambios de fragmentos
        val navController = findNavController(R.id.nav_host_fragment)

        // --- 3. Lógica de la Cabecera (Header) del NavigationView ---
        /** * Accedemos a la vista de cabecera para personalizarla con los datos
         * del usuario autenticado en Firebase.
         */
        val headerView = navView.getHeaderView(0)
        val tvEmail = headerView.findViewById<TextView>(R.id.tvUserEmailHeader)

        // Obtenemos el correo directamente de la sesión actual de Firebase
        val userEmail = FirebaseAuth.getInstance().currentUser?.email
        tvEmail.text = userEmail ?: getString(R.string.header_email_default)

        // --- 4. Configuración del Menú y la Jerarquía de Pantallas ---
        /** * Definimos qué fragmentos son considerados "destinos principales".
         * En estos destinos, la Toolbar mostrará el icono de hamburguesa en lugar de la flecha atrás.
         */
        appBarConfiguration = AppBarConfiguration(
            setOf(R.id.nav_episodios, R.id.nav_estadisticas, R.id.nav_ajustes),
            drawerLayout
        )

        // Vinculamos el NavController con la Action Bar para actualizar títulos automáticamente
        setupActionBarWithNavController(navController, appBarConfiguration)

        // --- 5. Gestión personalizada de eventos del Menú Lateral ---
        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                // El ítem "Acerca de" lanza un diálogo en lugar de navegar a un fragmento a pantalla completa
                R.id.nav_acerca_de -> {
                    AcercaDeFragment().show(supportFragmentManager, "AcercaDeDialog")
                }
                else -> {
                    // Para el resto de ítems, dejamos que el NavController use la ID del menú para navegar
                    navController.navigate(menuItem.itemId)
                }
            }
            // Cerramos el menú lateral tras la selección
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    /**
     * Gestiona el comportamiento del botón de navegación (arriba/atrás) en la Toolbar.
     * Permite que el menú lateral se abra al pulsar el icono de hamburguesa.
     */
    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    /**
     * Sobrescribe el comportamiento del botón físico 'Atrás'.
     * Si el menú lateral está abierto, lo cierra en lugar de salir de la aplicación.
     */
    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}