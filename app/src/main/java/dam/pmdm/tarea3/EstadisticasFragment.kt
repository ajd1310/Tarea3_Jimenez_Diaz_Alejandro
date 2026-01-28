package dam.pmdm.tarea3

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

/**
 * [EstadisticasFragment] se encarga de procesar y visualizar el progreso del usuario.
 * * Utiliza la librería [MPAndroidChart] para renderizar un gráfico circular (PieChart)
 * que compara los episodios vistos frente a los pendientes.
 * Combina datos de la API de Rick & Morty (total de episodios) con datos de
 * Cloud Firestore (episodios marcados).
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
class EstadisticasFragment : Fragment(R.layout.fragment_estadisticas) {

    /** Punto de acceso a la base de datos Firestore */
    private val db = FirebaseFirestore.getInstance()

    /** Gestor de autenticación para identificar al usuario */
    private val auth = FirebaseAuth.getInstance()

    /** Componente visual para el gráfico circular */
    private lateinit var pieChart: PieChart

    /** Etiqueta de texto para mostrar el resumen numérico y porcentual */
    private lateinit var tvResumen: TextView

    /**
     * Inicializa las referencias de las vistas y dispara el proceso de obtención de datos.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pieChart = view.findViewById(R.id.pieChart)
        tvResumen = view.findViewById(R.id.tvResumen)

        obtenerDatosYGraficar()
    }

    /**
     * Coordina la obtención de datos de dos fuentes:
     * 1. API: Para conocer el volumen total de episodios existentes.
     * 2. Firestore: Para contar cuántos ha marcado el usuario actual.
     * * Al finalizar, calcula porcentajes y actualiza la interfaz de usuario.
     */
    private fun obtenerDatosYGraficar() {
        val userId = auth.currentUser?.uid ?: return

        // Ejecución en hilo secundario para no bloquear la interfaz
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Obtenemos el total de la API
                val response = RetrofitInstance.api.getAllEpisodes()
                val totalEpisodios = response.body()?.results?.size ?: 0

                // Obtenemos el recuento de vistos desde Firestore
                db.collection("usuarios").document(userId)
                    .collection("episodios_vistos")
                    .get()
                    .addOnSuccessListener { snapshot ->
                        val vistos = snapshot.size()
                        val noVistos = totalEpisodios - vistos

                        // Cálculo matemático del progreso (evitando división por cero)
                        val porcentajeFaltante = if (totalEpisodios > 0) (noVistos * 100) / totalEpisodios else 0

                        // Actualización de componentes visuales
                        configurarGrafica(vistos, noVistos)

                        /** * Construcción del resumen usando un recurso de texto con formato.
                         * Se pasan 3 parámetros: [vistos], [totalEpisodios], [porcentajeFaltante].
                         */
                        tvResumen.text = getString(R.string.stats_summary, vistos, totalEpisodios, porcentajeFaltante)
                    }
            } catch (e: Exception) {
                // Manejo de errores de red o parsing
                tvResumen.text = getString(R.string.error_api_response)
            }
        }
    }

    /**
     * Configura el aspecto estético y los datos del [PieChart].
     * * @param vistos Cantidad de episodios completados.
     * @param noVistos Cantidad de episodios restantes.
     */
    private fun configurarGrafica(vistos: Int, noVistos: Int) {
        val entradas = ArrayList<PieEntry>()

        // Definición de etiquetas y valores (Internacionalización aplicada)
        entradas.add(PieEntry(vistos.toFloat(), getString(R.string.stats_label_vistos)))
        entradas.add(PieEntry(noVistos.toFloat(), getString(R.string.stats_label_pendientes)))

        // Configuración del dataset (colores y tamaños)
        val dataSet = PieDataSet(entradas, "")
        dataSet.colors = listOf(
            Color.parseColor("#39FF14"), // Verde Neón temático (Portal de Rick)
            Color.LTGRAY                // Gris para lo pendiente
        )
        dataSet.valueTextSize = 16f
        dataSet.valueTextColor = Color.BLACK

        val data = PieData(dataSet)

        // Aplicación de estilos finales al gráfico
        pieChart.apply {
            this.data = data
            centerText = getString(R.string.stats_center_text)
            setCenterTextSize(20f)
            description.isEnabled = false // Ocultamos descripción por defecto
            animateY(1000)               // Animación de rotación inicial
            invalidate()                 // Refresco forzado
        }
    }
}