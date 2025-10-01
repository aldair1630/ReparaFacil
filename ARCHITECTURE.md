# ReparaFácil - Arquitectura Técnica

## Visión General

ReparaFácil es una aplicación Android nativa desarrollada en Kotlin que proporciona guías de reparación, scripts descargables, integración con GitHub y funcionalidades de comunidad. La aplicación sigue una arquitectura modular con separación clara de responsabilidades.

## Arquitectura de la Aplicación

### Patrón Arquitectónico
- **MVVM (Model-View-ViewModel)**: Separación clara entre la lógica de presentación y la lógica de negocio
- **Repository Pattern**: Abstracción de fuentes de datos
- **Dependency Injection**: Gestión de dependencias (manual)

### Estructura de Capas

```
┌─────────────────────────────────────┐
│           Presentation Layer        │
│  (Activities, Fragments, ViewModels)│
├─────────────────────────────────────┤
│            Domain Layer             │
│     (Use Cases, Repositories)       │
├─────────────────────────────────────┤
│             Data Layer              │
│  (Room DB, Firebase, Network APIs)  │
└─────────────────────────────────────┘
```

## Componentes Principales

### 1. Presentation Layer

#### Activities
- **MainActivity**: Pantalla principal con navegación a todas las funcionalidades
- **GuideActivity**: Visualización de guías de reparación
- **ScriptActivity**: Gestión y descarga de scripts
- **ForumActivity**: Interfaz del foro de comunidad
- **GitHubActivity**: Integración con repositorios GitHub
- **OfflineActivity**: Funcionalidades offline

#### ViewBinding
- Utilizado en todas las actividades para acceso type-safe a las vistas
- Elimina la necesidad de findViewById()

### 2. Services Layer

#### Firebase Services
- **FirebaseConfig**: Configuración y analytics
- **Authentication**: Gestión de usuarios
- **Firestore**: Base de datos en tiempo real para el foro
- **Storage**: Almacenamiento de archivos
- **Crashlytics**: Reporte de errores

#### Billing & Monetization
- **BillingManager**: Gestión de compras in-app y suscripciones
- **AdManager**: Integración con Google AdMob

#### Network & Connectivity
- **NetworkManager**: Gestión del estado de conectividad
- **OkHttp**: Cliente HTTP para descargas y APIs

### 3. Data Layer

#### Local Storage
- **Room Database**: Almacenamiento local para modo offline
- **SharedPreferences**: Configuraciones de usuario
- **Security Crypto**: Encriptación de datos sensibles

#### Remote Data Sources
- **Firebase Firestore**: Datos del foro y usuarios
- **GitHub API**: Integración con repositorios
- **Custom APIs**: Scripts y contenido adicional

## Funcionalidades Principales

### 1. Sistema de Guías
- Visualización de guías paso a paso
- Soporte para imágenes y videos
- Marcadores y favoritos
- Búsqueda y filtrado

### 2. Scripts Descargables
- Catálogo de scripts de reparación
- Descarga y gestión local
- Verificación de integridad
- Actualizaciones automáticas

### 3. Foro de Comunidad
- Publicación de preguntas y respuestas
- Sistema de votación
- Moderación automática
- Notificaciones push

### 4. Integración GitHub
- Navegación de repositorios
- Visualización de código
- Descarga de proyectos
- Sincronización de favoritos

### 5. Modo Offline
- Sincronización de contenido
- Almacenamiento local
- Gestión de caché
- Resolución de conflictos

### 6. Sistema Premium
- Suscripciones mensuales/anuales
- Contenido exclusivo
- Eliminación de anuncios
- Funcionalidades avanzadas

## Tecnologías y Librerías

### Core Android
- **Kotlin**: Lenguaje principal
- **Android SDK 34**: Target SDK
- **Material Design 3**: Sistema de diseño
- **ViewBinding**: Binding de vistas
- **Navigation Component**: Navegación entre pantallas

### Async & Reactive
- **Kotlin Coroutines**: Programación asíncrona
- **LiveData**: Observación de datos reactiva
- **ViewModel**: Gestión de estado de UI

### Network & Data
- **OkHttp**: Cliente HTTP
- **Gson**: Serialización JSON
- **Room**: Base de datos local
- **Firebase SDK**: Backend as a Service

### UI & UX
- **Material Components**: Componentes de UI
- **Glide**: Carga de imágenes
- **RecyclerView**: Listas eficientes
- **ConstraintLayout**: Layouts flexibles

### Testing
- **JUnit**: Tests unitarios
- **Mockito**: Mocking framework
- **Espresso**: Tests de UI
- **Robolectric**: Tests Android sin emulador

## Patrones de Diseño Implementados

### 1. Repository Pattern
```kotlin
interface GuideRepository {
    suspend fun getGuides(): List<Guide>
    suspend fun getGuide(id: String): Guide?
}
```

### 2. Observer Pattern
- LiveData para observación de cambios
- Callbacks para eventos de UI

### 3. Factory Pattern
- ViewModelFactory para creación de ViewModels
- DatabaseFactory para configuración de Room

### 4. Singleton Pattern
- NetworkManager
- FirebaseConfig
- BillingManager

## Gestión de Estado

### ViewModel + LiveData
```kotlin
class MainViewModel : ViewModel() {
    private val _guides = MutableLiveData<List<Guide>>()
    val guides: LiveData<List<Guide>> = _guides
    
    fun loadGuides() {
        viewModelScope.launch {
            _guides.value = repository.getGuides()
        }
    }
}
```

## Seguridad

### Datos Sensibles
- Encriptación con Android Security Crypto
- Ofuscación de claves API
- Validación de certificados SSL

### Autenticación
- Firebase Authentication
- Tokens JWT para APIs
- Biometric authentication (futuro)

## Performance

### Optimizaciones
- Lazy loading de contenido
- Image caching con Glide
- Database indexing
- ProGuard para release builds

### Monitoring
- Firebase Performance Monitoring
- Crashlytics para error tracking
- Analytics para métricas de uso

## Testing Strategy

### Unit Tests
- Lógica de negocio
- ViewModels
- Repositories
- Utilities

### Integration Tests
- Database operations
- Network calls
- UI interactions

### UI Tests
- User flows completos
- Accessibility testing
- Performance testing

## Deployment

### Build Variants
- **Debug**: Desarrollo local
- **Release**: Producción con ofuscación

### CI/CD
- GitHub Actions (futuro)
- Automated testing
- Play Store deployment

## Futuras Mejoras

### Arquitectura
- Migración a Clean Architecture
- Implementación de Use Cases
- Dependency Injection con Hilt

### Tecnologías
- Jetpack Compose para UI
- Kotlin Multiplatform
- GraphQL para APIs

### Funcionalidades
- Realidad Aumentada para guías
- Machine Learning para recomendaciones
- Offline-first architecture