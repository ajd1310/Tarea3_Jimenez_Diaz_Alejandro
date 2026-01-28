package dam.pmdm.tarea3

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Interfaz de definición para el cliente de red Retrofit.
 * Define los endpoints de la API de Rick & Morty que la aplicación consumirá.
 * * Implementa el patrón de repositorio para centralizar las peticiones HTTP
 * utilizando funciones de suspensión para la programación asíncrona.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
interface ApiService {

    /**
     * Obtiene la lista completa de episodios desde el endpoint "/episode".
     * * @return [Response] que envuelve un objeto [EpisodeResponse] con los datos
     * de la API y metadatos de la respuesta (cabeceras, código de estado, etc.).
     */
    @GET("episode")
    suspend fun getAllEpisodes(): Response<EpisodeResponse>

    /**
     * Obtiene una lista de personajes específicos mediante sus identificadores únicos.
     * * Este método utiliza una ruta dinámica ({ids}) para realizar una petición múltiple,
     * permitiendo optimizar el tráfico de red al solicitar varios recursos en una sola llamada.
     *
     * @param ids Una cadena de texto con los IDs separados por comas (ej. "1,2,3,4").
     * @return [Response] que contiene una lista de objetos [Character].
     */
    @GET("character/{ids}")
    suspend fun getMultipleCharacters(@Path("ids") ids: String): Response<List<Character>>
}