package dam.pmdm.tarea3

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment

/**
 * [AcercaDeFragment] es un [DialogFragment] encargado de mostrar la información
 * corporativa y de autoría de la aplicación.
 * * Se presenta como una ventana emergente superpuesta a la pantalla actual,
 * siguiendo las guías de diseño de Material Design para diálogos informativos.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
class AcercaDeFragment : DialogFragment() {

    /**
     * Infla la jerarquía de vistas asociada al fragmento.
     * * @param inflater El objeto [LayoutInflater] que se puede utilizar para inflar las vistas.
     * @param container Si no es nulo, este es el grupo de vista padre al que se adjuntará la interfaz.
     * @param savedInstanceState Si no es nulo, el fragmento se está reconstruyendo a partir de un estado guardado previo.
     * @return Retorna la [View] raíz del layout `fragment_acerca_de`.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_acerca_de, container, false)
    }

    /**
     * Se ejecuta cuando el fragmento es visible para el usuario.
     * * Se utiliza este método para ajustar las dimensiones físicas del diálogo una vez que
     * la ventana ha sido creada, asegurando que el diseño sea responsivo en diferentes
     * tamaños de pantalla.
     */
    override fun onStart() {
        super.onStart()

        // Configuramos los parámetros de la ventana del diálogo
        dialog?.window?.apply {
            // Establecemos el ancho al 90% del ancho total de la pantalla del dispositivo
            val width = (resources.displayMetrics.widthPixels * 0.9).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

            // Eliminamos el fondo por defecto del sistema para respetar el diseño
            // del XML (bordes redondeados y fondos personalizados).
            setBackgroundDrawableResource(android.R.color.transparent)
        }
    }
}