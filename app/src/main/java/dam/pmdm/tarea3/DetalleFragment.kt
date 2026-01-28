package dam.pmdm.tarea3

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.switchmaterial.SwitchMaterial
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * [DetalleFragment] se encarga de mostrar la información detallada de un episodio específico.
 * * Sus funciones principales son:
 * 1. Presentar datos técnicos del episodio (nombre, código y fecha).
 * 2. Gestionar el estado de "visto/pendiente" del usuario mediante Firebase Firestore.
 * 3. Consultar a la API de Rick & Morty la información de los personajes que aparecen en el episodio.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
class DetalleFragment : Fragment(R.layout.fragment_detalle) {

    /** Adaptador para la lista de personajes en formato cuadrícula */
    private lateinit var characterAdapter: CharacterAdapter

    /** Instancia de Firestore para persistir el estado de los episodios */
    private val db = FirebaseFirestore.getInstance()

    /** Instancia de Authentication para identificar al usuario actual */
    private val auth = FirebaseAuth.getInstance()

    /** ID único del episodio (código S01E01) utilizado como clave en la base de datos */
    private var episodioId: String? = null

    /**
     * Configura la interfaz de usuario y dispara las peticiones de datos iniciales.
     * * Se encarga de extraer los argumentos pasados por el [NavController] y
     * sincronizar el estado del Switch con la nube.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Referencias de vistas
        val tvNombre = view.findViewById<TextView>(R.id.tvDetalleNombre)
        val tvInfo = view.findViewById<TextView>(R.id.tvDetalleInfo)
        val rvPersonajes = view.findViewById<RecyclerView>(R.id.rvPersonajes)
        val switchVisto = view.findViewById<SwitchMaterial>(R.id.switchVisto)

        // 1. Recuperación de argumentos del Bundle con valores por defecto (Internacionalización)
        val nombre = arguments?.getString("nombre") ?: getString(R.string.detalle_desconocido)
        val codigo = arguments?.getString("codigo") ?: ""
        val fecha = arguments?.getString("fecha") ?: ""
        val personajesUrls = arguments?.getStringArrayList("personajes") ?: arrayListOf()

        episodioId = codigo

        // 2. Población de la UI
        tvNombre.text = nombre
        // Uso de string con formato para concatenar código y fecha
        tvInfo.text = getString(R.string.detalle_info_format, codigo, fecha)

        // Configuración de RecyclerView en cuadrícula de 3 columnas
        rvPersonajes.layoutManager = GridLayoutManager(context, 3)
        characterAdapter = CharacterAdapter(emptyList())
        rvPersonajes.adapter = characterAdapter

        // Carga de datos
        cargarPersonajes(personajesUrls)
        comprobarEstadoVisto(switchVisto)

        // 3. Listener para la gestión de estados y feedback al usuario
        switchVisto.setOnCheckedChangeListener { _, isChecked ->
            actualizarEstadoVisto(isChecked)

            // Feedback dinámico mediante Toasts traducibles
            val mensaje = if (isChecked) getString(R.string.detalle_toast_visto)
            else getString(R.string.detalle_toast_no_visto)
            Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Consulta en Firestore si el episodio actual ya ha sido marcado como visto por el usuario.
     * * @param switch El componente visual que debe reflejar el estado de la base de datos.
     */
    private fun comprobarEstadoVisto(switch: SwitchMaterial) {
        val userId = auth.currentUser?.uid ?: return
        val epId = episodioId ?: return

        db.collection("usuarios").document(userId)
            .collection("episodios_vistos").document(epId)
            .get()
            .addOnSuccessListener { document ->
                // Verificamos si el fragmento sigue activo para evitar colisiones de ciclo de vida
                if (isAdded) {
                    switch.isChecked = document.exists()
                }
            }
    }

    /**
     * Crea o elimina el registro del episodio en la colección personal del usuario en Firestore.
     * * @param visto Verdadero para guardar el episodio, Falso para eliminarlo.
     */
    private fun actualizarEstadoVisto(visto: Boolean) {
        val userId = auth.currentUser?.uid ?: return
        val epId = episodioId ?: return

        val docRef = db.collection("usuarios").document(userId)
            .collection("episodios_vistos").document(epId)

        if (visto) {
            val datos = mapOf(
                "visto" to true,
                "timestamp" to com.google.firebase.Timestamp.now()
            )
            docRef.set(datos)
        } else {
            docRef.delete()
        }
    }

    /**
     * Procesa la lista de URLs de la API para extraer los IDs de los personajes y
     * realizar una petición múltiple a Retrofit.
     * * @param urls Lista de enlaces directos a los recursos de personajes (ej: ".../character/1").
     */
    private fun cargarPersonajes(urls: ArrayList<String>) {
        if (urls.isEmpty()) return

        // Transformación: de URL completa a ID (el último segmento de la ruta)
        val ids = urls.map { it.split("/").last() }.joinToString(",")

        // Ejecución en Corrutina vinculada al ciclo de vida de la vista
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getMultipleCharacters(ids)
                if (response.isSuccessful && response.body() != null) {
                    characterAdapter.updateCharacters(response.body()!!)
                }
            } catch (e: Exception) {
                // Manejo silencioso de errores de red o parsing
                e.printStackTrace()
            }
        }
    }
}