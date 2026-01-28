package dam.pmdm.tarea3

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * [RetrofitInstance] es un objeto Singleton encargado de configurar y proporcionar
 * la instancia del cliente de red para toda la aplicación.
 * * Al definirse como un 'object' en Kotlin, garantizamos que solo exista una única
 * instancia de Retrofit en memoria, siguiendo el patrón de diseño Singleton.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
object RetrofitInstance {

    /** * URL base de la API de Rick & Morty.
     * Debe terminar siempre en barra inclinada (/) según los requisitos de Retrofit.
     */
    private const val BASE_URL = "https://rickandmortyapi.com/api/"

    /**
     * Instancia de [ApiService] inicializada de forma perezosa (Lazy initialization).
     * * La implementación se crea solo en el momento en que se accede a ella por primera vez,
     * optimizando el tiempo de arranque de la aplicación.
     * * Utiliza [GsonConverterFactory] para transformar automáticamente las respuestas
     * JSON de la API en objetos de datos de Kotlin (Data Classes).
     */
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Configuramos el conversor de JSON a objetos Kotlin
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            // Creamos la implementación de la interfaz definida en ApiService
            .create(ApiService::class.java)
    }
}