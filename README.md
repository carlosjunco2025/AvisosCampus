# AvisosCampus

**AvisosCampus** es una aplicación de Android desarrollada en **Kotlin**, **Jetpack Compose** y **Material 3**, estructurada bajo la arquitectura recomendada **MVVM + Repository**. 

La aplicación gestiona notificaciones locales, canales de notificación, permisos de tiempo de ejecución (Android 13+ `POST_NOTIFICATIONS`), cuenta regresiva de recordatorios con corrutinas (`Job`, `delay`), escucha de eventos del sistema mediante `BroadcastReceiver` dinámico (modo avión `ACTION_AIRPLANE_MODE_CHANGED`), e historial persistente en tiempo real de los avisos.

---

## 📁 Estructura del Proyecto

```
semana15/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml
├── app/
│   ├── build.gradle.kts
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/tecsup/avisoscampus/
│           │   ├── AvisosApp.kt
│           │   ├── MainActivity.kt
│           │   ├── model/
│           │   │   └── Modelos.kt
│           │   ├── notificacion/
│           │   │   └── Notificador.kt
│           │   ├── receiver/
│           │   │   └── ModoAvionReceiver.kt
│           │   ├── repository/
│           │   │   └── AvisosRepository.kt
│           │   ├── ui/
│           │   │   ├── HistorialAvisos.kt
│           │   │   ├── PantallaAvisos.kt
│           │   │   └── theme/
│           │   │       ├── Color.kt
│           │   │       ├── Theme.kt
│           │   │       └── Type.kt
│           │   └── viewmodel/
│           │       └── AvisosViewModel.kt
│           └── res/
│               └── drawable/
│                   └── ic_notificacion.xml
└── README.md
```

---

## 🏗️ Arquitectura MVVM + Repository

```
                     +--------------------------------------------------+
                     |                     UI LAYER                     |
                     |  - PantallaAvisos (Jetpack Compose)              |
                     |  - HistorialAvisos (Composable desacoplado)      |
                     |  - DisposableEffect (Registra/Unregistra Receiver)|
                     +------------------------+-------------------------+
                                              |
                                              | Observa UI State & Events
                                              v
                     +--------------------------------------------------+
                     |                 VIEWMODEL LAYER                  |
                     |  - AvisosViewModel                               |
                     |  - StateFlow (estadoPermiso, faltan, mensaje,    |
                     |    escuchandoAvion, avisos)                      |
                     |  - SharedFlow (eventos de notificaciones)        |
                     |  * NO CONOCE: Context, android.app, Composables  |
                     +------------------------+-------------------------+
                                              |
                       +----------------------+----------------------+
                       |                                             |
                       v                                             v
     +-----------------------------------+         +-----------------------------------+
     |         REPOSITORY LAYER          |         |         NOTIFICATION / UTILS      |
     |  - AvisosRepository               |         |  - Notificador (Object Helper)    |
     |  - Registra y mantiene avisos     |         |  - NotificationChannel            |
     |  - Modelos (Aviso, OrigenAviso)   |         |  - NotificationCompat.Builder     |
     +-----------------------------------+         |  - PendingIntent a MainActivity   |
                                                   +-----------------------------------+
```

### Reglas de Capas:
- **UI (Vista)**: Muestra el estado del permiso, cuenta regresiva, conmutador de modo avión e historial. Al recibir eventos del `SharedFlow`, invoca a `Notificador.mostrar(context, aviso)`. Utiliza `DisposableEffect` para la limpieza de recursos.
- **ViewModel**: Administra la lógica de negocio y los estados mediante `StateFlow` y eventos únicos con `SharedFlow`. **Estrictamente sin referencias a `Context` ni Composables**.
- **Repository**: Fuente única de verdad para la lista de avisos registrados.
- **Notificador**: Helper singleton que interactúa con la API de notificaciones del sistema Android usando el `Context` provisto por la capa UI.

---

## 📸 Evidencias de Funcionamiento

Agrega las capturas de pantalla de la aplicación en la carpeta `screenshots/`:

1. `screenshots/01_notificacion_panel.png` - Notificación recibida y desplegada en la barra del sistema.
2. `screenshots/02_recordatorio.png` - Cuenta regresiva activa ("Faltan N s") con botones habilitados/deshabilitados según corresponda.
3. `screenshots/03_modo_avion.png` - Switch de monitoreo de modo avión activo y aviso registrado al cambiar el estado del dispositivo.
4. `screenshots/04_historial.png` - Tarjeta de historial mostrando los avisos más recientes con origen, título, texto y hora.
5. `screenshots/05_permiso_denegado.png` - Mensaje de error en rojo y botón "Abrir ajustes" cuando el permiso es denegado.

---

## 💡 Para Pensar (Preguntas y Respuestas)

### 1. ¿Por qué una notificación necesita un canal y un permiso, y qué pasa si falta cada uno?
- **Canal (`NotificationChannel`)**: Requerido desde Android 8.0 (API 26). Permite categorizar visualmente las notificaciones y que el usuario ajuste importancia, sonido o vibración de forma individual por canal. Si falta la creación o configuración del canal en API 26+, el sistema bloquea e ignora la notificación sin mostrarla.
- **Permiso (`POST_NOTIFICATIONS`)**: Requerido desde Android 13 (API 33). Concede al usuario el control explícito de permitir o denegar notificaciones de la app. Si falta declarar el permiso en la app o si el usuario lo deniega, el sistema no mostrará las notificaciones emergentes ni en la barra de estado.

### 2. ¿Por qué el ViewModel emite un evento y no muestra la notificación él mismo?
Para mantener la arquitectura limpia (MVVM) y prevenir fugas de memoria (*memory leaks*). Construir notificaciones requiere una instancia de `Context`, la cual pertenece al ciclo de vida de la interfaz de usuario. Si el `ViewModel` manejara `Context` o notificaciones directamente, se rompería la capacidad de realizar pruebas unitarias aisladas y se correría el riesgo de filtrar contextos al rotar la pantalla. El `ViewModel` emite un evento puro (`SharedFlow`) y la Vista (`UI`) se encarga de llamar al `Notificador`.

### 3. ¿Qué pasa si usas el mismo `id` en dos notificaciones?
Si llamas a `NotificationManagerCompat.from(context).notify(id, notificacion)` con un `id` que ya pertenece a una notificación visible en la barra del sistema, Android **reemplazará y actualizará** el contenido de la notificación existente en lugar de crear una nueva tarjeta separada.

### 4. ¿Por qué `onReceive` debe ser corto y por qué hay que quitar el receptor al salir?
- **`onReceive` debe ser corto**: Se ejecuta en el hilo principal (UI Thread). Si realiza tareas largas o pesadas, congelará la interfaz y el sistema lanzará un error de aplicación no responde (**ANR**).
- **Quitar el receptor (`unregisterReceiver`)**: Si un `BroadcastReceiver` registrado dinámicamente no se remueve al destruir o salir de la pantalla (`onDispose`), continuará escuchando eventos en segundo plano, consumiendo batería y provocando **fugas de memoria (*memory leaks*)**.

### 5. ¿En qué casos usarías una notificación local y en cuáles una push de Firebase?
- **Notificación Local**: Cuando la condición o evento que dispara la notificación se genera dentro de la misma app o en el propio dispositivo (ej. temporizadores, alarmas, recordatorios agendados localmente o detección de modo avión).
- **Notificación Push (Firebase Cloud Messaging - FCM)**: Cuando el evento se desencadena externamente desde un servidor central (ej. nuevos mensajes de chat, publicaciones de notas/anuncios del campus, alertas de seguridad o promociones globales).
