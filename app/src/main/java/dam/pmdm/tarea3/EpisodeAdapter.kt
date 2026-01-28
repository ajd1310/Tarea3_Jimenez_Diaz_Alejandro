package dam.pmdm.tarea3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

/**
 * Adaptador para el [RecyclerView] que gestiona la visualización de episodios.
 * * Implementa funcionalidades avanzadas como:
 * 1. Sincronización visual con estados de Firestore (vistos/pendientes).
 * 2. Modo de selección múltiple (Apartado H).
 * 3. Filtrado dinámico de búsqueda.
 * 4. Animaciones de entrada de ítems.
 *
 * @property episodes Lista de episodios filtrada o actual a mostrar.
 * @property watchedIds Conjunto de códigos de episodios marcados como vistos en Firestore.
 * @property onItemClick Callback para manejar la navegación al detalle.
 * @property onSelectionChanged Callback para notificar cambios en el contador de selección masiva.
 * * @author Alejandro Jiménez Díaz
 * @version 1.1
 */
class EpisodeAdapter(
    private var episodes: List<Episode>,
    private var watchedIds: Set<String> = emptySet(),
    private val onItemClick: (Episode) -> Unit,
    private val onSelectionChanged: (Int) -> Unit
) : RecyclerView.Adapter<EpisodeAdapter.EpisodeViewHolder>() {

    /** Copia de respaldo de la lista completa para restaurar tras filtrar búsquedas. */
    private var allEpisodes: List<Episode> = episodes

    /** Estado que indica si el usuario ha activado la selección múltiple (Long Click). */
    var isSelectionMode = false

    /** Colección de episodios seleccionados actualmente. */
    val selectedEpisodes = mutableSetOf<Episode>()

    /**
     * Actualiza el conjunto de datos y refresca la interfaz.
     * @param newEpisodes Nueva lista de episodios proveniente de la API.
     * @param newWatchedIds Listado actualizado de episodios vistos desde Firestore.
     */
    fun updateData(newEpisodes: List<Episode>, newWatchedIds: Set<String>) {
        this.episodes = newEpisodes
        this.allEpisodes = newEpisodes
        this.watchedIds = newWatchedIds
        notifyDataSetChanged()
    }

    /**
     * Finaliza el modo de selección, limpia los elementos marcados y actualiza la UI.
     */
    fun clearSelection() {
        isSelectionMode = false
        selectedEpisodes.clear()
        onSelectionChanged(0)
        notifyDataSetChanged()
    }

    /**
     * ViewHolder que contiene las referencias a los componentes visuales del layout `item_episodio`.
     */
    inner class EpisodeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCode: TextView = view.findViewById(R.id.tvEpisodeCode)
        val tvName: TextView = view.findViewById(R.id.tvEpisodeName)
        val tvDate: TextView = view.findViewById(R.id.tvAirDate)
        val ivIndicator: ImageView = view.findViewById(R.id.ivViewedIndicator)
        val card: MaterialCardView = view as MaterialCardView

        /**
         * Vincula los datos del episodio con la vista y aplica estilos según el estado.
         * @param episode Objeto de datos del episodio actual.
         */
        fun bind(episode: Episode) {
            tvCode.text = episode.episode
            tvName.text = episode.name
            tvDate.text = episode.air_date

            // --- 1. Lógica Visual: Estado de "Visto" ---
            val isWatched = watchedIds.contains(episode.episode)
            ivIndicator.setColorFilter(ContextCompat.getColor(itemView.context,
                if (isWatched) R.color.neon_green else R.color.gray_text))
            ivIndicator.alpha = if (isWatched) 1.0f else 0.3f

            // --- 2. Lógica Visual: Selección Múltiple (Apartado H) ---
            if (selectedEpisodes.contains(episode)) {
                // Aplicamos color de fondo translúcido y borde para resaltar selección
                card.setCardBackgroundColor(ContextCompat.getColor(itemView.context, R.color.neon_green_alpha))
                card.strokeWidth = 4
            } else {
                card.setCardBackgroundColor(ContextCompat.getColor(itemView.context, R.color.white))
                card.strokeWidth = 0
            }

            // --- 3. Gestión de Interacciones ---
            itemView.setOnClickListener {
                if (isSelectionMode) {
                    toggleSelection(episode)
                } else {
                    onItemClick(episode)
                }
            }

            itemView.setOnLongClickListener {
                if (!isSelectionMode) {
                    isSelectionMode = true
                    toggleSelection(episode)
                    true // Consumimos el evento para evitar disparar el click normal
                } else false
            }
        }

        /**
         * Añade o elimina un episodio del conjunto de selección y refresca el ítem.
         */
        private fun toggleSelection(episode: Episode) {
            if (selectedEpisodes.contains(episode)) {
                selectedEpisodes.remove(episode)
            } else {
                selectedEpisodes.add(episode)
            }

            // Si se deseleccionan todos, desactivamos el modo selección automáticamente
            if (selectedEpisodes.isEmpty()) isSelectionMode = false

            onSelectionChanged(selectedEpisodes.size)
            notifyItemChanged(adapterPosition)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EpisodeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_episodio, parent, false)
        return EpisodeViewHolder(view)
    }

    override fun onBindViewHolder(holder: EpisodeViewHolder, position: Int) {
        holder.bind(episodes[position])

        // Aplicación de animación de entrada cada vez que se vincula un ítem
        val animation = AnimationUtils.loadAnimation(holder.itemView.context, R.anim.item_animation)
        holder.itemView.startAnimation(animation)
    }

    override fun getItemCount(): Int = episodes.size

    /**
     * Filtra la lista de episodios basándose en una cadena de búsqueda.
     * @param query Texto a buscar en el nombre o código del episodio.
     */
    fun filter(query: String) {
        episodes = if (query.isEmpty()) allEpisodes
        else allEpisodes.filter {
            it.name.contains(query, ignoreCase = true) || it.episode.contains(query, ignoreCase = true)
        }
        notifyDataSetChanged()
    }
}