# AppBogados - Evaluación Parcial 2 (DSY1105)

## Descripción del Proyecto
**AppBogados** es una aplicación móvil Android desarrollada para facilitar la gestión de procesos legales y la lectura de documentos jurídicos, tales como contratos, demandas y poderes notariales. Los usuarios (abogados) se registran, inician sesión y acceden a una biblioteca de documentos que pueden buscar, filtrar por categoría, leer dentro de la app y descargar como PDF.

## Equipo de Trabajo
*   **Claudio Figueroa**
*   **Javiera Valdés**

## Funcionalidades Principales
Para construir esta aplicación, organizamos el código de manera que el diseño visual esté separado de las reglas de funcionamiento (usando la estructura MVVM). Esto hace que la app sea más estable y fácil de mejorar a futuro.

Nuestras características principales son:

*   **Navegación sencilla y diseño claro:** Las pantallas están ordenadas de forma lógica para que el usuario pueda moverse fácilmente entre el inicio de sesión, el registro, la carpeta de documentos, el perfil y el lector de archivos. La interfaz está construida con *Jetpack Compose* y *Material 3*.
*   **Registro e inicio de sesión:** Cada usuario se registra con su nombre de usuario, RUT y contraseña. Los datos se envían a un servidor en la nube (*Xano*), que valida las credenciales. La app distingue errores como "Usuario no registrado" o "Contraseña incorrecta" y los muestra de forma clara.
*   **Formularios y validaciones:** Contamos con formularios que revisan si los datos ingresados son correctos antes de enviarlos al servidor. Si hay un error, la aplicación avisa inmediatamente mostrando mensajes claros. Las reglas son:
    *   Todos los campos son obligatorios.
    *   El RUT debe tener el formato chileno `12345678-9` (8 dígitos, un guion y un dígito o K).
    *   La contraseña debe tener entre 7 y 30 caracteres.
*   **Biblioteca de documentos legales:** Los documentos se obtienen desde el servidor y se muestran como tarjetas. El usuario puede **buscar** por título o contenido y **filtrar por categoría** (Civil, Contratos y Notarial).
*   **Lector de PDF integrado:** Al tocar un documento, la app lo abre y muestra cada página directamente en pantalla, sin necesidad de instalar otra aplicación. Si un documento no tiene PDF disponible, se muestra un aviso y su contenido en texto.
*   **Descarga de documentos:** El usuario puede guardar cualquier PDF en la carpeta **Descargas** de su teléfono, tanto desde la lista como desde el lector. La app se adapta a las distintas versiones de Android para guardar el archivo de forma segura.
*   **Persistencia de datos del usuario:** Se utilizan las preferencias internas del teléfono (*SharedPreferences*) para guardar la sesión iniciada y la foto de perfil, de modo que estos datos no se pierdan al cerrar la app. La foto se asocia al RUT de cada usuario, así que si varias personas usan el mismo dispositivo, cada una conserva su propia imagen. Al cerrar sesión se borran los datos de la sesión, pero las fotos se mantienen guardadas.
*   **Uso de funciones del teléfono:** La aplicación usa la **cámara** del teléfono para tomar la foto de perfil (solicitando el permiso al usuario cuando es necesario) y se conecta con el almacenamiento del dispositivo para abrir, leer y descargar los documentos PDF.

## Arquitectura (MVVM)
El proyecto está dividido en capas para mantener el código ordenado:

| Capa | Carpeta | Qué hace |
|------|---------|----------|
| **Model** | `model/` | Define los datos de la app (`Usuario`, `Documento`, `LoginRequest`) y administra la sesión local (`SessionManager`). |
| **Remote** | `remote/` | Configura la conexión con el servidor usando *Retrofit* (`ApiService`, `RetrofitInstance`). |
| **Repository** | `repository/` | Punto de acceso a los datos del servidor (`XanoRepository`). |
| **ViewModel** | `viewmodel/` | Contiene la lógica de la app: `SesionViewModel` (sesión y documentos), `FormularioViewModel` (validaciones) y `LectorPdfViewModel` (lectura y descarga de PDF). |
| **UI** | `ui/` | Pantallas en Compose: `LoginScreen`, `RegisterScreen`, `CarpetasScreen`, `LectorPdfScreen` y `PerfilScreen`, además del tema visual en `ui/theme/`. |

## Tecnologías Utilizadas
*   **Lenguaje:** Kotlin 2.2.10
*   **Interfaz:** Jetpack Compose con Material 3
*   **Arquitectura:** MVVM con *StateFlow* y corrutinas
*   **Conexión a la API:** Retrofit 2.11.0 con convertidor Gson
*   **Backend:** Xano (usuarios, login y documentos)
*   **Lectura de PDF:** `PdfRenderer` nativo de Android
*   **Pruebas:** JUnit 5, MockK y `kotlinx-coroutines-test`
*   **Compatibilidad:** Android 7.0 (API 24) o superior

## Pruebas Unitarias
Incluimos pruebas automáticas para comprobar que las reglas principales funcionan correctamente:

*   **`FormularioViewModelTest`:** verifica que el registro falle con campos vacíos, RUT inválido, contraseña muy corta o muy larga, y que pase correctamente con datos válidos.
*   **`SesionViewModelTest`:** verifica el inicio de sesión exitoso, el caso de RUT no registrado (error 404) y el de contraseña incorrecta (error 401).

Para ejecutarlas desde Android Studio, haz clic derecho sobre la carpeta `app/src/test` y elige **Run Tests**, o desde la terminal:
```bash
./gradlew test
```

## Organización y Trabajo en Equipo
*   **Repositorio en GitHub:** https://github.com/ClaudioFigueroa15/Evaluacion2-AppBogados
*   **Planificación en Trello:** https://trello.com/b/oeNDjfTi/
    *(En nuestro tablero dejamos evidencia de cómo nos repartimos las tareas y avanzamos en la construcción de la app).*

## Ejecución de la aplicación
Para ejecutar este proyecto en tu propio computador, sigue estos pasos:

1.  Descarga o clona este repositorio en tu equipo:
    ```bash
    git clone https://github.com/ClaudioFigueroa15/Evaluacion2-AppBogados
    ```
2.  Abre la carpeta del proyecto usando el programa **Android Studio**.
3.  Espera a que el programa termine de cargar y descargar las configuraciones necesarias de *Gradle*.
4.  Asegúrate de tener **conexión a internet**, ya que la app necesita comunicarse con el servidor para registrar usuarios, iniciar sesión y cargar los documentos.
5.  Inicia un celular virtual (Emulador) en la pantalla de Android Studio o conecta tu celular Android por cable (con la depuración USB activada)
6.  Presiona el botón verde de **Play (Run)** en la parte superior para instalar y abrir la aplicación en el dispositivo.

## Documentos de Ejemplo
En la carpeta `app/assets/pdfs/` se incluyen tres PDF de muestra que representan los tipos de documentos que maneja la app: `contrato_servicios.pdf`, `demanda_civil.pdf` y `poder_notarial.pdf`.
