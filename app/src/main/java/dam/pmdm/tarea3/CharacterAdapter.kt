package dam.pmdm.tarea3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

/**
 * Adaptador para la gestión y visualización de una lista de objetos [Character]
 * en un [RecyclerView].
 *
 * Este adaptador se encarga de inflar el layout de los ítems de personajes y
 * vincular los datos (nombre e imagen) a las vistas correspondientes, utilizando
 * la librería Glide para el procesamiento de imágenes.
 *
 * @property characters Lista interna de personajes a mostrar.
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
class CharacterAdapter(private var characters: List<Character>) :
    RecyclerView.Adapter<CharacterAdapter.CharacterViewHolder>() {

    /**
     * Actualiza la colección de datos del adaptador y notifica los cambios.
     *
     * @param newList Nueva lista de personajes recuperada de la API.
     */
    fun updateCharacters(newList: List<Character>) {
        characters = newList
        // Notificamos que el dataset ha cambiado para refrescar la UI
        notifyDataSetChanged()
    }

    /**
     * ViewHolder que contiene y gestiona las referencias a las vistas de cada ítem
     * de personaje.
     */
    inner class CharacterViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val ivPersonaje: ImageView = view.findViewById(R.id.ivPersonaje)
        private val tvNombre: TextView = view.findViewById(R.id.tvNombrePersonaje)

        /**
         * Vincula los datos del objeto [Character] con las vistas del ítem.
         *
         * Utiliza la librería [Glide] para cargar la imagen desde una URL de forma
         * eficiente, aplicando una máscara de recorte circular.
         *
         * @param character El objeto personaje con la información a mostrar.
         */
        fun bind(character: Character) {
            // Asignación del nombre del personaje
            tvNombre.text = character.name

            // Carga asíncrona de la imagen con Glide
            Glide.with(itemView.context)
                .load(character.image)
                .circleCrop() // Aplica recorte circular para mejorar la estética
                .placeholder(android.R.drawable.progress_indeterminate_horizontal) // Opcional: placeholder de carga
                .error(android.R.drawable.stat_notify_error) // Opcional: imagen de error
                .into(ivPersonaje)
        }
    }

    /**
     * Crea nuevas instancias de [CharacterViewHolder] inflando el layout XML.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_personaje, parent, false)
        return CharacterViewHolder(view)
    }

    /**
     * Vincula los datos de un personaje en una posición específica con el ViewHolder.
     */
    override fun onBindViewHolder(holder: CharacterViewHolder, position: Int) {
        holder.bind(characters[position])
    }

    /**
     * @return El número total de elementos en la lista de personajes.
     */
    override fun getItemCount() = characters.size
}