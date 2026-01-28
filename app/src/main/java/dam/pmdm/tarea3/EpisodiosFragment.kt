package dam.pmdm.tarea3

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

/**
 * [EpisodiosFragment] es el núcleo operativo de la aplicación.
 * * Gestiona la lista principal de episodios, integrando datos de una API externa (Retrofit)
 * con la persistencia de usuario en la nube (Firestore). Implementa filtros dinámicos,
 * navegación hacia detalles y un sistema de selección múltiple para acciones masivas.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.2
 */
class EpisodiosFragment : Fragment(R.layout.fragment_episodios) {

    /** Adaptador personalizado para la gestión de la lista de episodios */
    private lateinit var adapter: EpisodeAdapter

    /** Caché local de la lista completa de episodios descargada de la API */
    private var allEpisodes = listOf<Episode>()

    /** Conjunto de identificadores de episodios marcados como "vistos" por el usuario */
    private var watchedIds = setOf<String>()

    /** Punto de acceso a la base de datos Firestore */
    private val db = FirebaseFirestore.getInstance()

    /** Gestor de autenticación para obtener el UID del usuario actual */
    private val auth = FirebaseAuth.getInstance()

    /**
     * Inicializa los componentes visuales y dispara la carga de datos.
     * Configura el botón de acción masiva (FAB) y su comportamiento dinámico.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val fabBulk = view.findViewById<ExtendedFloatingActionButton>(R.id.fabBulkWatched)

        // 1. Configurar RecyclerView y definir el comportamiento ante cambios de selección
        setupRecyclerView(view) { count ->
            // Control de visibilidad animada del botón de acción masiva
            if (count > 0) {
                fabBulk.show()
                fabBulk.text = "${getString(R.string.action_bulk_watched)} ($count)"
            } else {
                fabBulk.hide()
            }
        }

        // 2. Configuración del evento de click para el guardado masivo (Apartado H)
        fabBulk.setOnClickListener {
            marcarSeleccionadosComoVistos()
        }

        setupFilters(view)
        fetchData()
    }

    /**
     * Configura el [RecyclerView] y define las acciones de click y selección.
     * * @param view La vista raíz del fragmento.
     * @param onSelectionChanged Lambda que se ejecuta cuando cambia el número de ítems seleccionados.
     */
    private fun setupRecyclerView(view: View, onSelectionChanged: (Int) -> Unit) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvEpisodes)

        adapter = EpisodeAdapter(
            emptyList(),
            emptySet(),
            { episode -> // Acción de Click Normal: Navegación con paso de argumentos
                val bundle = Bundle().apply {
                    putString("nombre", episode.name)
                    putString("codigo", episode.episode)
                    putString("fecha", episode.air_date)
                    putStringArrayList("personajes", ArrayList(episode.characters))
                }
                findNavController().navigate(R.id.action_episodios_to_detalle, bundle)
            },
            onSelectionChanged // Acción de Click Largo: Cambio en el estado de selección
        )

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
    }

    /**
     * Implementación del Apartado H: Ejecuta una actualización masiva en Firestore.
     * * Utiliza un [WriteBatch] para garantizar que todos los episodios seleccionados
     * se marquen como vistos en una única operación atómica.
     */
    private fun marcarSeleccionadosComoVistos() {
        val userId = auth.currentUser?.uid ?: return
        val seleccionados = adapter.selectedEpisodes.toList()

        // Creamos un lote de escritura para optimizar las peticiones a red
        val batch = db.batch()

        seleccionados.forEach { episode ->
            val docRef = db.collection("usuarios").document(userId)
                .collection("episodios_vistos").document(episode.episode)

            val datos = mapOf(
                "visto" to true,
                "timestamp" to com.google.firebase.Timestamp.now()
            )
            batch.set(docRef, datos)
        }

        // Ejecución del lote
        batch.commit().addOnSuccessListener {
            Toast.makeText(requireContext(),
                getString(R.string.toast_bulk_success, seleccionados.size),
                Toast.LENGTH_SHORT).show()

            adapter.clearSelection() // Reinicia la UI del adaptador
            fetchData() // Sincroniza de nuevo los datos locales con la nube
        }.addOnFailureListener {
            showError(getString(R.string.register_error_generic))
        }
    }

    /**
     * Configura el grupo de botones de filtrado (Todos / Vistos).
     */
    private fun setupFilters(view: View) {
        val toggleGroup = view.findViewById<MaterialButtonToggleGroup>(R.id.toggleGroup)
        toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) aplicarFiltro(checkedId == R.id.btnVistos)
        }
    }

    /**
     * Orquestador de datos: Primero recupera los estados de Firestore y,
     * tras el éxito, inicia la descarga desde la API de Rick & Morty.
     */
    private fun fetchData() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("usuarios").document(userId)
            .collection("episodios_vistos").get()
            .addOnSuccessListener { snapshot ->
                // Mapeamos los documentos encontrados a un set de IDs para búsqueda rápida
                watchedIds = snapshot.documents.map { it.id }.toSet()
                fetchEpisodesFromApi()
            }
            .addOnFailureListener {
                showError(getString(R.string.error_firebase_load))
                fetchEpisodesFromApi()
            }
    }

    /**
     * Realiza la llamada asíncrona a la API externa mediante Retrofit y Corrutinas.
     */
    private fun fetchEpisodesFromApi() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getAllEpisodes()
                if (response.isSuccessful && response.body() != null) {
                    allEpisodes = response.body()!!.results

                    // Aseguramos que el filtro actual se respete tras la recarga
                    val toggleGroup = view?.findViewById<MaterialButtonToggleGroup>(R.id.toggleGroup)
                    aplicarFiltro(toggleGroup?.checkedButtonId == R.id.btnVistos)
                } else {
                    showError(getString(R.string.error_api_response))
                }
            } catch (e: Exception) {
                showError(getString(R.string.error_connection_prefix, e.message))
            }
        }
    }

    /**
     * Filtra la lista en memoria y actualiza el adaptador.
     * @param soloVistos Indica si se deben mostrar solo los episodios presentes en [watchedIds].
     */
    private fun aplicarFiltro(soloVistos: Boolean) {
        val listaParaMostrar = if (soloVistos) {
            allEpisodes.filter { watchedIds.contains(it.episode) }
        } else {
            allEpisodes
        }
        adapter.updateData(listaParaMostrar, watchedIds)
    }

    /**
     * Muestra un mensaje de error al usuario de forma segura.
     * Verifica que el fragmento esté adjunto a la actividad para evitar excepciones.
     */
    private fun showError(message: String) {
        if (isAdded) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        }
    }
}