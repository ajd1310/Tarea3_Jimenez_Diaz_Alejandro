package dam.pmdm.tarea3

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

/**
 * [LoginActivity] es el punto de entrada principal a la aplicación.
 * * Se encarga de la autenticación de usuarios mediante Firebase Auth.
 * Implementa la lógica de:
 * 1. Comprobación de sesión activa (Auto-login).
 * 2. Validación de credenciales.
 * 3. Navegación hacia la pantalla de registro o hacia la interfaz principal.
 *
 * @author Alejandro Jiménez Díaz
 * @version 1.0
 */
class LoginActivity : AppCompatActivity() {

    /** Instancia del SDK de Firebase para gestionar la autenticación */
    private lateinit var auth: FirebaseAuth

    /**
     * Configura el entorno de la actividad al iniciarse.
     * * Implementa 'Edge-to-Edge' para una experiencia visual inmersiva y
     * verifica si existe una sesión previa para evitar que el usuario
     * tenga que loguearse repetidamente.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Activamos el diseño de borde a borde (barras de estado/navegación transparentes)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Inicializamos Firebase Auth
        auth = FirebaseAuth.getInstance()

        // --- LÓGICA DE AUTO-LOGIN ---
        // Si el usuario ya está autenticado, saltamos directamente a la MainActivity
        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish() // Cerramos esta actividad para que no puedan volver atrás
        }

        /**
         * Ajuste de Insets del sistema.
         * Asegura que el contenido no quede oculto bajo la barra de estado o la de navegación.
         */
        val mainLayout = findViewById<android.view.View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Referencias de la interfaz de usuario
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegisterLink = findViewById<TextView>(R.id.tvRegisterLink)

        // Listener para procesar el intento de login
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                loginUser(email, password)
            } else {
                // Notificación de campos vacíos usando recursos de texto (I18n)
                Toast.makeText(this, getString(R.string.login_error_empty_fields), Toast.LENGTH_SHORT).show()
            }
        }

        // Listener para navegar a la pantalla de registro
        tvRegisterLink.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Realiza la petición de autenticación a los servidores de Firebase.
     * * @param email Correo electrónico del usuario.
     * @param password Contraseña del usuario.
     */
    private fun loginUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Login exitoso: Notificamos y navegamos
                    Toast.makeText(this, getString(R.string.login_success_welcome), Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish() // Importante: impide que el usuario regrese al login con el botón 'atrás'
                } else {
                    // Login fallido: Obtenemos el mensaje de error de la excepción o uno por defecto
                    val errorMsg = task.exception?.message ?: getString(R.string.login_error_failed)
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
    }
}