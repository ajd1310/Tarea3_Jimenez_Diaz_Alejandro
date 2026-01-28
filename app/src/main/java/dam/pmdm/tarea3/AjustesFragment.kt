package dam.pmdm.tarea3

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.firebase.auth.FirebaseAuth

/**
 * [AjustesFragment] gestiona las preferencias del usuario dentro de la aplicación.
 * * Sus responsabilidades principales incluyen:
 * 1. Controlar el cambio de idioma de la interfaz (Español/Inglés) mediante [AppCompatDelegate].
 * 2. Gestionar la finalización de la sesión del usuario mediante Firebase Authentication.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
class AjustesFragment : Fragment(R.layout.fragment_ajustes) {

    /** Instancia de Firebase para la gestión de la sesión actual */
    private val auth = FirebaseAuth.getInstance()

    /**
     * Inicializa los componentes de la interfaz y configura los listeners de eventos.
     * * @param view La vista inflada por el fragmento.
     * @param savedInstanceState Estado previo guardado, si existe.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- 1. Referencias de la interfaz de usuario ---
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)
        val switchIdioma = view.findViewById<SwitchMaterial>(R.id.switchIdioma)

        // --- 2. Gestión de Internacionalización (Apartado G) ---

        /**
         * Sincronización del estado del Switch con el idioma actual de la aplicación.
         * Se obtiene la lista de locales configurados para determinar si el inglés está activo.
         */
        val currentLang = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        switchIdioma.isChecked = currentLang.contains("en")

        /**
         * Listener para el cambio de idioma.
         * Al cambiar el estado del switch, se actualiza el Locale de la aplicación.
         * La API [AppCompatDelegate.setApplicationLocales] se encarga de persistir
         * la elección y recrear la actividad de forma automática.
         */
        switchIdioma.setOnCheckedChangeListener { _, isChecked ->
            val localeTag = if (isChecked) "en" else "es"

            // Creación de la lista de locales compatible para aplicar el cambio
            val appLocales: LocaleListCompat = LocaleListCompat.forLanguageTags(localeTag)
            AppCompatDelegate.setApplicationLocales(appLocales)
        }

        // --- 3. Lógica de Cierre de Sesión ---

        /**
         * Al pulsar el botón de cierre de sesión:
         * 1. Se invalida el token de sesión en Firebase.
         * 2. Se muestra confirmación al usuario mediante un recurso de texto localizado.
         * 3. Se redirige al usuario al Login limpiando la pila de actividades.
         */
        btnLogout.setOnClickListener {
            // Cierre de sesión en el proveedor de identidad
            auth.signOut()

            // Notificación al usuario usando recursos de strings (i18n)
            Toast.makeText(
                requireContext(),
                getString(R.string.ajustes_logout_confirmation),
                Toast.LENGTH_SHORT
            ).show()

            // Navegación segura hacia LoginActivity
            val intent = Intent(requireContext(), LoginActivity::class.java)

            /* * FLAG_ACTIVITY_NEW_TASK y FLAG_ACTIVITY_CLEAR_TASK aseguran que el usuario
             * no pueda volver atrás a las pantallas protegidas con el botón 'Back'.
             */
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}