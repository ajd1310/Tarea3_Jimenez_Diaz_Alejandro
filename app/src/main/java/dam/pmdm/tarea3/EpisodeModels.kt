package dam.pmdm.tarea3

/**
 * Representa la respuesta global de la API de Rick & Morty para el endpoint de episodios.
 * * @property info Metadatos sobre la paginación y el conteo total de resultados.
 * @property results Lista de objetos [Episode] obtenidos en la consulta actual.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
data class EpisodeResponse(
    val info: Info,
    val results: List<Episode>
)

/**
 * Contiene información de paginación proporcionada por la API.
 * * Útil para implementar scroll infinito o navegación entre páginas de resultados.
 *
 * @property count Número total de episodios existentes en la base de datos de la API.
 * @property pages Número total de páginas disponibles.
 * @property next URL de la siguiente página de resultados (nulo si es la última).
 * @property prev URL de la página anterior (nulo si es la primera).
 */
data class Info(
    val count: Int,
    val pages: Int,
    val next: String?,
    val prev: String?
)

/**
 * Clase de datos que representa un episodio individual de la serie.
 * * Esta clase se utiliza tanto para el mapeo de la API como para la gestión
 * del estado en el [EpisodeAdapter].
 *
 * @property id Identificador único del episodio.
 * @property name Título del episodio.
 * @property air_date Fecha original de emisión.
 * @property episode Código de producción del episodio (ej: "S01E01").
 * @property characters Lista de URLs de los personajes que aparecen en este episodio.
 * @property url Enlace directo al recurso del episodio.
 * @property created Fecha de creación del recurso en la base de datos de la API.
 * @property isViewed Atributo local (no persistido en la API externa) que indica si
 * el usuario ha marcado el episodio como visto. Se sincroniza con Firebase Firestore.
 */
data class Episode(
    val id: Int,
    val name: String,
    val air_date: String,
    val episode: String,
    val characters: List<String>,
    val url: String,
    val created: String,
    var isViewed: Boolean = false
)