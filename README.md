# ZinemaApp 

ZinemaApp es una aplicación full stack para Android que permite descubrir películas y series, consultar información detallada y organizar contenido en listas personalizadas.

El cliente está desarrollado con **Kotlin y Jetpack Compose**, mientras que el backend utiliza **Java y Spring Boot**. La información cinematográfica se obtiene mediante la API de **The Movie Database (TMDB)** y los usuarios y sus listas se almacenan en **MySQL**.

> Proyecto desarrollado como portfolio. Actualmente está preparado para ejecutarse en un entorno local.

## Estado del proyecto

La aplicación se encuentra en una versión funcional para demostración local.

Actualmente se han validado:

- Registro e inicio de sesión.
- Persistencia y expiración de sesión.
- Navegación entre destinos principales y secundarios.
- Consulta de películas y series.
- Filtrado por géneros.
- Paginación y actualización manual.
- Detalles de películas y series.
- Creación y eliminación de listas.
- Añadido y eliminación de contenido.
- Estados de carga, error y contenido vacío.
- Tests unitarios.
- Compilación del APK de debug.

---

## Funcionalidades

### Autenticación

- Registro de usuarios.
- Validación de formularios.
- Inicio de sesión mediante correo electrónico y contraseña.
- Autenticación stateless con JSON Web Tokens.
- Persistencia local de la sesión.
- Detección de sesión caducada.
- Cierre de sesión con confirmación.
- Eliminación de credenciales locales al cerrar sesión.

### Catálogo

- Exploración de películas y series.
- Cambio entre contenido de películas y series mediante pestañas.
- Filtrado por géneros.
- Consulta de contenido popular.
- Consulta de contenido mejor valorado.
- Paginación infinita con Paging 3.
- Actualización mediante pull-to-refresh.
- Reintento de peticiones fallidas.
- Indicador de carga al solicitar páginas adicionales.

### Detalles

- Título y póster.
- Géneros.
- Reparto.
- Fecha de lanzamiento o primera emisión.
- Valoración.
- Sinopsis.
- Tratamiento seguro de datos nulos, vacíos o inválidos.

### Listas personalizadas

- Creación de listas.
- Consulta de listas asociadas al usuario autenticado.
- Eliminación de listas.
- Añadido de películas y series mediante pulsación larga.
- Selección de la lista de destino.
- Consulta del contenido guardado.
- Eliminación de elementos.
- Comprobación de propiedad de listas en el backend.

### Experiencia de usuario

- Interfaz construida con Material 3.
- Navegación principal mediante barra inferior.
- Destinos principales sin botón Atrás.
- Pantallas secundarias con navegación de retorno.
- Estados reutilizables de carga, vacío y error.
- Snackbar para operaciones y errores recuperables.
- Conservación del contenido cuando falla una actualización.
- Mensajes de error orientados al usuario.
- Etiquetas accesibles para imágenes y pulsaciones largas.

---

## Capturas

### Autenticación y exploración

| Inicio de sesión | Registro | Explorar |
|:---:|:---:|:---:|
| <img src="app_kotlin/images/login.png" width="230" alt="Pantalla de inicio de sesión"> | <img src="app_kotlin/images/signup.png" width="230" alt="Pantalla de registro"> | <img src="app_kotlin/images/explore.png" width="230" alt="Pantalla de exploración"> |

### Catálogo y detalles

| Populares | Mejor valoradas | Detalles |
|:---:|:---:|:---:|
| <img src="app_kotlin/images/popular.png" width="230" alt="Películas populares"> | <img src="app_kotlin/images/top-rated.png" width="230" alt="Películas mejor valoradas"> | <img src="app_kotlin/images/details.png" width="230" alt="Detalles de una película"> |

### Listas

| Listas | Contenido | Listas vacías |
|:---:|:---:|:---:|
| <img src="app_kotlin/images/lists.png" width="230" alt="Listas del usuario"> | <img src="app_kotlin/images/list-details.png" width="230" alt="Contenido de una lista"> | <img src="app_kotlin/images/lists-empty.png" width="230" alt="Estado sin listas"> |

| Lista sin contenido |
|:---:|
| <img src="app_kotlin/images/list-details-empty.png" width="230" alt="Estado de lista vacía"> |

---

## Arquitectura

El repositorio contiene dos aplicaciones independientes que colaboran entre sí:

```text
ZinemaAppAndroid/
├── app_kotlin/          # Cliente Android
└── backend_springboot/  # API REST y persistencia
```

### Flujo general

```mermaid
flowchart LR
    UI[Jetpack Compose] --> VM[ViewModels]
    VM --> UC1[Use Cases Android]
    UC1 --> RP1[Repositories Android]
    RP1 --> RT[Retrofit]
    RT --> API[API REST Spring Boot]
    API --> CT[Controllers]
    CT --> UC2[Use Cases Backend]
    UC2 --> RP2[Repositories Backend]
    RP2 --> DB[(MySQL)]
    RP2 --> TMDB[TMDB API]
```

### Arquitectura Android

El cliente Android sigue una separación por capas:

```text
UI
↓
ViewModel y estado de interfaz
↓
Casos de uso
↓
Contratos de repositorio
↓
Implementaciones de datos
↓
API REST y DataStore
```

#### UI

Contiene:

- Pantallas creadas con Jetpack Compose.
- Componentes reutilizables.
- Barras superiores e inferiores.
- Navegación.
- Modelos de estado visual.
- Gestión de eventos del usuario.

#### ViewModels

Se encargan de:

- Exponer el estado necesario para la interfaz.
- Ejecutar casos de uso.
- Coordinar Paging.
- Gestionar eventos de sesión y navegación.
- Evitar que la interfaz dependa directamente de la capa de datos.

#### Dominio

Contiene:

- Modelos de negocio.
- Casos de uso.
- Interfaces de repositorio.

Esta capa evita dependencias directas de Android y concentra las reglas de negocio.

#### Datos

Contiene:

- Implementaciones de repositorio.
- Servicios Retrofit.
- DTOs y mapeadores.
- Paging Sources.
- Persistencia de sesión con DataStore.
- Conversión de errores técnicos en errores de aplicación.

### Arquitectura backend

El backend mantiene una separación entre:

```text
presentation
application
domain
infrastructure
```
#### Presentación

Incluye:

- Controladores REST.
- DTOs.
- Validación de entradas.
- Mapeadores.
- Gestión global de excepciones.

#### Aplicación

Contiene los casos de uso de:

- Autenticación.
- Películas.
- Series.
- Géneros.
- Listas.
- Contenido de listas.

#### Dominio

Define:

- Modelos.
- Excepciones.
- Contratos de repositorio.
- Reglas de negocio independientes de Spring.

#### Infraestructura

Implementa:

- Acceso a MySQL mediante JPA.
- Comunicación con TMDB.
- Seguridad JWT.
- Codificación de contraseñas.
- Repositorios concretos.
- Entidades de persistencia.

---

## Decisiones técnicas

### Paging para listados extensos

Las pantallas de Explorar, Populares y Mejor valoradas utilizan Paging 3.

`LoadState` representa:

- Carga inicial.
- Actualización.
- Error inicial.
- Error conservando contenido.
- Carga de nuevas páginas.
- Error al añadir una página.
- Resultado vacío.

Los flujos de Paging se crean una sola vez por pestaña para evitar reconstruir el `Pager` al cambiar entre películas y series.

### Estado explícito para peticiones normales

Las operaciones no paginadas utilizan estados de interfaz diferenciados:

- Cargando.
- Contenido disponible.
- Sin contenido.
- Error.

Esto se aplica, por ejemplo, a géneros, listas, detalles y autenticación.

### Gestión de errores

Los errores técnicos se convierten en mensajes comprensibles antes de llegar al usuario.

La aplicación diferencia entre:

- Error sin contenido: se muestra una pantalla con opción de reintento.
- Error durante una actualización: se conserva el contenido y se ofrece reintentar mediante Snackbar.
- Error durante paginación: se mantiene la lista y se muestra una acción al final.
- Sesión caducada: se elimina la sesión y se vuelve al inicio de sesión.

### Navegación

Los destinos principales reemplazan el back stack entre sí para evitar acumular copias de las mismas pantallas.

Las pantallas de detalles y contenido de listas se consideran destinos secundarios y permiten regresar al destino anterior.

### Añadido mediante pulsación larga

La pulsación normal abre los detalles del contenido. La pulsación larga permite añadirlo a una lista.

El gesto conserva una etiqueta accesible:

```text
Añadir a lista
```

### Datos externos opcionales

Los datos procedentes de una API pueden ser nulos, estar vacíos o contener valores inesperados.

La interfaz proporciona alternativas para:

- Títulos.
- Fechas.
- Pósteres.
- Valoraciones.
- Sinopsis.

---

## Tecnologías

### Android

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje principal |
| Jetpack Compose | Construcción de interfaz |
| Material 3 | Componentes y diseño visual |
| Navigation 3 | Navegación entre pantallas |
| ViewModel | Gestión de estado |
| Hilt | Inyección de dependencias |
| Retrofit | Cliente HTTP |
| OkHttp | Configuración y ejecución de peticiones |
| Kotlin Serialization | Serialización de datos |
| Paging 3 | Paginación de contenido |
| Coil | Carga de imágenes |
| DataStore | Persistencia local de sesión |
| Coroutines y Flow | Programación asíncrona y reactiva |
| JUnit | Tests unitarios |
| Compose UI Test | Tests instrumentados de interfaz |

Configuración Android:

- Compile SDK: 36.
- Target SDK: 36.
- Minimum SDK: 26.
- Compatibilidad de compilación Java: 11.

### Backend

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje del backend |
| Spring Boot | Framework principal |
| Spring Web MVC | API REST |
| Spring Security | Autorización y filtros |
| Spring Data JPA | Persistencia |
| Bean Validation | Validación de DTOs |
| JJWT | Creación y validación de JWT |
| BCrypt | Hash de contraseñas |
| MySQL | Base de datos |
| Gradle | Construcción y dependencias |
| JUnit | Tests |

---

## API REST

Todos los endpoints, excepto `/auth/**`, requieren:

```http
Authorization: Bearer <token>
```

### Autenticación

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/auth/register` | Registrar un usuario |
| `POST` | `/auth/login` | Iniciar sesión y obtener JWT |

### Películas

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/movies/popular?page={page}` | Obtener películas populares |
| `GET` | `/movies/top-rated?page={page}` | Obtener películas mejor valoradas |
| `GET` | `/movies/explore?genre_id={id}&page={page}` | Explorar por género |
| `GET` | `/movies/{id}` | Obtener detalles |

### Series

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/tv/most-popular?page={page}` | Obtener series populares |
| `GET` | `/tv/top-rated?page={page}` | Obtener series mejor valoradas |
| `GET` | `/tv/explore?idGenre={id}&page={page}` | Explorar por género |
| `GET` | `/tv/{id}` | Obtener detalles |

### Géneros

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/genres/films` | Obtener géneros de películas |
| `GET` | `/genres/tv` | Obtener géneros de series |

### Listas

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/lists` | Obtener las listas del usuario |
| `POST` | `/lists` | Crear una lista |
| `DELETE` | `/lists/{listId}` | Eliminar una lista |
| `GET` | `/lists/{listId}/items` | Obtener contenido |
| `POST` | `/lists/{listId}/items` | Añadir contenido |
| `DELETE` | `/lists/{listId}/items/{itemId}` | Eliminar contenido |

El usuario se obtiene del JWT. El cliente no envía un identificador de usuario para realizar operaciones sobre listas.

---

## Ejecución local

### Requisitos

- Android Studio y Android SDK 36.
- JDK 21.
- MySQL.
- API key de TMDB.

### Backend

Crea la configuración local a partir del ejemplo:

```bash
cp backend_springboot/.env.example backend_springboot/.env
```

Completa el nuevo `.env` con tus propias credenciales y ejecuta:

```bash
cd backend_springboot
./gradlew bootRun
```

La API estará disponible en `http://localhost:8080`.

### Android

La aplicación utiliza `http://10.0.2.2:8080` para comunicarse con el backend desde el emulador Android.

```bash
cd app_kotlin
./gradlew assembleDebug
```

El APK se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Pruebas

Android:

```bash
cd app_kotlin
./gradlew test
```

Backend:

```bash
cd backend_springboot
./gradlew test
```

---

## Seguridad

- Contraseñas almacenadas con BCrypt.
- Autenticación stateless mediante JWT.
- Expiración configurable de tokens.
- Endpoints protegidos mediante Spring Security.
- Validación de datos de entrada.
- Comprobación de propiedad de listas.
- Gestión centralizada de errores.
- Persistencia local de sesión con DataStore.

La configuración actual utiliza HTTP para desarrollo local. Una publicación real requeriría HTTPS y gestión segura de secretos.

---

## Alcance actual

Estas opciones son exclusivamente visuales:

- Recuperación de contraseña.
- Número de teléfono durante el registro.
- Inicio de sesión con Google, Apple y X.

El proyecto está preparado para demostración local y portfolio, no para distribución en producción.

---

## Mejoras futuras

- Despliegue público del backend.
- Configuración de HTTPS.
- Recuperación real de contraseña.
- Autenticación con proveedores externos.
- Ampliación de tests de integración.
- Automatización mediante CI/CD.
- Generación de una versión release firmada.

---

## Atribución a TMDB

Los datos y las imágenes de películas y series son proporcionados por [The Movie Database (TMDB)](https://www.themoviedb.org/).

> This product uses the TMDB API but is not endorsed or certified by TMDB.

Las imágenes se utilizan únicamente para mostrar el funcionamiento de este proyecto educativo y de portfolio.