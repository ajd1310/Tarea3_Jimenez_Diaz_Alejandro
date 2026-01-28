# 🛸 Rick & Morty: Multiverse Tracker

![Android](https://img.shields.io/badge/Platform-Android-brightgreen.svg)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)
![Firebase](https://img.shields.io/badge/Backend-Firebase-orange.svg)

## 📝 Introducción
**Multiverse Tracker** es una aplicación Android nativa diseñada para los fans de la serie *Rick & Morty*. El propósito principal es permitir a los usuarios explorar todos los episodios de la serie, consultar información detallada sobre los personajes que aparecen en cada uno y llevar un control personalizado de los episodios que ya han visto, sincronizando esta información en la nube en tiempo real mediante Firebase.

---

## ✨ Características Principales

* **Autenticación Segura:** Sistema de registro e inicio de sesión gestionado por **Firebase Auth**. Incluye persistencia de sesión (Auto-login) para mejorar la experiencia de usuario.
* **Listado de Episodios:** Consumo de datos en tiempo real desde la API oficial de *Rick & Morty* utilizando **Retrofit**.
* **Selección Múltiple (Apartado H):** Funcionalidad avanzada que permite seleccionar varios episodios mediante una pulsación larga para marcarlos como "vistos" de forma masiva utilizando **Firestore WriteBatch**.
* **Filtros Inteligentes:** Posibilidad de filtrar la lista entre "Todos" los episodios o solo los "Vistos" mediante un componente Material Toggle.
* **Detalle Dinámico:** Pantalla con información técnica del episodio y una cuadrícula (Grid) con los personajes, cuyas imágenes se cargan de forma asíncrona.
* **Estadísticas Visuales:** Gráfico circular interactivo creado con **MPAndroidChart** para visualizar el progreso de visionado del usuario.
* **Internacionalización (Apartado G):** Soporte completo para **Español e Inglés**, con un selector de idioma dinámico (Switch) que permite el cambio de idioma "en caliente" sin cerrar la app.
* **UI/UX Moderna:** Diseño basado en **Material Design 3**, menús laterales (Navigation Drawer) y animaciones de entrada (Slide & Fade) en el listado de episodios.

---

## 🛠️ Tecnologías Utilizadas

* **Lenguaje:** Kotlin.
* **Backend:** * **Firebase Authentication:** Gestión de cuentas de usuario.
    * **Firebase Firestore:** Base de datos NoSQL para el seguimiento de episodios vistos.
* **Networking:**
    * **Retrofit 2:** Cliente HTTP para el consumo de la API REST.
    * **GSON:** Conversor para mapear JSON a Data Classes de Kotlin.
    * **Corrutinas de Kotlin:** Gestión de tareas asíncronas para no bloquear el hilo principal.
* **Interfaz de Usuario:**
    * **Navigation Component:** Gestión profesional del flujo de pantallas.
    * **Glide:** Procesamiento y optimización de imágenes (avatares de personajes).
    * **MPAndroidChart:** Generación de gráficos estadísticos.
    * **Material Components:** Uso de CardViews, FABs, SwitchMaterial y ToggleGroups.

---

## 🚀 Instrucciones de Uso

### Requisitos Previos
* Android Studio Ladybug (2024.2.1) o superior.
* Java JDK 17 o superior.
* Una cuenta en [Firebase Console](https://console.firebase.google.com/).

### Instalación y Configuración
1.  **Clonar el repositorio:**
    ```bash
    git clone [https://github.com/tu-usuario/nombre-del-repo.git](https://github.com/tu-usuario/nombre-del-repo.git)
    ```
2.  **Configurar Firebase:**
    * Crea un nuevo proyecto en Firebase Console.
    * Añade una aplicación Android con el nombre de paquete `dam.pmdm.tarea3`.
    * Descarga el archivo `google-services.json` y colócalo en la carpeta `/app/` de tu proyecto.
    * Habilita **Email/Password Auth** en la sección Authentication de Firebase.
    * Crea una base de datos **Cloud Firestore**.
3.  **Ejecutar:**
    * Sincroniza el proyecto con Gradle en Android Studio.
    * Pulsa 'Run' para instalar en un emulador o dispositivo físico.

---

## 🧠 Conclusiones del Desarrollador

### Aprendizajes
* Implementación de **selección múltiple** en un RecyclerView mediante lambdas y callbacks entre Adaptador y Fragmento.
* Uso de **Batch Writes** en Firestore para asegurar la atomicidad de los datos al actualizar múltiples documentos simultáneamente.
* Configuración de una arquitectura **Single Activity** utilizando el componente de navegación de Jetpack.

### Dificultades
* **Cambio de idioma dinámico:** El reto fue implementar el cambio de idioma dentro de la propia app independientemente de los ajustes del sistema, lo cual se resolvió con la API `AppCompatDelegate.setApplicationLocales`.
* **Persistencia visual:** Asegurar que los elementos seleccionados mantuvieran su estilo visual (color y borde) durante el scroll del RecyclerView, evitando fallos de reciclaje de vistas.



---

© 2026 - Alejandro Jiménez Díaz
