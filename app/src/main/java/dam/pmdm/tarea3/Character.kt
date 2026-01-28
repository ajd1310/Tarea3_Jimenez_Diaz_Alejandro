package dam.pmdm.tarea3

/**
 * Clase de datos que representa a un personaje del universo de Rick & Morty.
 * * Esta clase actúa como un DTO (Data Transfer Object) para mapear la respuesta JSON
 * de la API mediante Retrofit. Se utiliza principalmente en la pantalla de detalles
 * para mostrar el elenco de cada episodio.
 *
 * @property id Identificador único del personaje proporcionado por la API.
 * @property name Nombre completo del personaje.
 * @property image URL de la imagen (avatar) del personaje en formato string.
 * * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
data class Character(
    val id: Int,
    val name: String,
    val image: String
)