package dam.pmdm.tarea3

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

/**
 * [RegisterActivity] gestiona el proceso de creación de nuevas cuentas de usuario.
 * * Utiliza Firebase Authentication para dar de alta a los usuarios en el sistema.
 * Incluye validaciones básicas de formulario (campos vacíos y longitud de contraseña)
 * y proporciona feedback localizado mediante recursos de strings.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
class RegisterActivity : AppCompatActivity() {

    /** Instancia del SDK de Firebase para gestionar el registro */
    private lateinit var auth: FirebaseAuth

    /**
     * Inicializa la actividad, configura el diseño 'Edge-to-Edge' y los listeners
     * de los componentes de entrada.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilitamos la visualización inmersiva de borde a borde
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        // Inicialización del servicio de autenticación
        auth = FirebaseAuth.getInstance()

        /**
         * Ajuste dinámico de los márgenes (padding) para evitar solapamientos con las
         * barras del sistema (estado y navegación).
         */
        val mainLayout = findViewById<android.view.View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Referencias de los componentes de la interfaz
        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmailRegister)
        val etPassword = findViewById<TextInputEditText>(R.id.etPasswordRegister)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnBackToLogin = findViewById<Button>(R.id.btnBackToLogin)

        // --- Lógica de Registro ---
        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // 1. Verificación de campos obligatorios
            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {

                // 2. Validación de seguridad mínima de Firebase (contraseña >= 6 caracteres)
                if (password.length >= 6) {
                    registerUser(email, password)
                } else {
                    // Feedback mediante recurso localizado
                    Toast.makeText(this, getString(R.string.register_error_password_short), Toast.LENGTH_SHORT).show()
                }
            } else {
                // Notificación de error en el formulario
                Toast.makeText(this, getString(R.string.register_error_fields), Toast.LENGTH_SHORT).show()
            }
        }

        // Finaliza la actividad actual para volver a la pila de LoginActivity
        btnBackToLogin.setOnClickListener {
            finish()
        }
    }

    /**
     * Se comunica con Firebase para intentar crear una nueva credencial de usuario.
     * * @param email Correo electrónico proporcionado por el usuario.
     * @param password Contraseña elegida (debe cumplir los requisitos de Firebase).
     */
    private fun registerUser(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Notificamos éxito y cerramos la pantalla para volver al Login
                    Toast.makeText(this, getString(R.string.register_success), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    // En caso de fallo, mostramos el motivo técnico o un mensaje genérico
                    val errorMsg = task.exception?.message ?: getString(R.string.register_error_generic)
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
    }
}