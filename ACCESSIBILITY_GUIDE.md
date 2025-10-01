# Guía de Accesibilidad - ReparaFácil

## Introducción

Esta guía documenta las mejores prácticas de accesibilidad implementadas en ReparaFácil y proporciona directrices para mantener y mejorar la accesibilidad de la aplicación.

## Principios de Accesibilidad

### 1. Perceptible
- El contenido debe ser presentado de manera que los usuarios puedan percibirlo
- Alternativas textuales para contenido no textual
- Contraste de color adecuado

### 2. Operable
- Los componentes de la interfaz deben ser operables
- Navegación por teclado
- Tiempo suficiente para leer el contenido

### 3. Comprensible
- La información y operación de la interfaz debe ser comprensible
- Texto legible y predecible
- Ayuda para evitar y corregir errores

### 4. Robusto
- El contenido debe ser robusto para ser interpretado por diferentes tecnologías asistivas

## Implementaciones de Accesibilidad

### 1. Content Descriptions

#### Botones de Navegación
```xml
<com.google.android.material.card.MaterialCardView
    android:id="@+id/btnGuides"
    android:contentDescription="@string/guides_button_description"
    android:focusable="true"
    android:clickable="true">
    
    <TextView
        android:text="@string/guides"
        android:importantForAccessibility="no" />
</com.google.android.material.card.MaterialCardView>
```

#### Floating Action Button
```xml
<com.google.android.material.floatingactionbutton.FloatingActionButton
    android:id="@+id/fabHelp"
    android:contentDescription="@string/help_fab_description" />
```

### 2. Navegación por Teclado

#### Orden de Foco
- Todos los elementos interactivos son focusables
- Orden lógico de navegación
- Indicadores visuales de foco

#### Implementación
```kotlin
// Hacer vista focusable
view.isFocusable = true
view.isFocusableInTouchMode = true

// Establecer orden de foco
view.nextFocusDownId = R.id.nextView
view.nextFocusUpId = R.id.previousView
```

### 3. Tamaños de Toque Mínimos

#### Directrices
- Mínimo 48dp x 48dp para elementos táctiles
- Espaciado adecuado entre elementos
- Áreas de toque expandidas cuando sea necesario

#### Implementación en Dimensiones
```xml
<!-- dimens.xml -->
<dimen name="touch_target_min">48dp</dimen>
<dimen name="touch_target_recommended">56dp</dimen>
```

### 4. Contraste de Color

#### Ratios Mínimos
- Texto normal: 4.5:1
- Texto grande: 3:1
- Elementos gráficos: 3:1

#### Temas Implementados
```xml
<!-- colors.xml -->
<color name="primary_text">#000000</color>
<color name="secondary_text">#757575</color>
<color name="background">#FFFFFF</color>

<!-- colors-night.xml -->
<color name="primary_text">#FFFFFF</color>
<color name="secondary_text">#CCCCCC</color>
<color name="background">#121212</color>
```

## Utilidades de Accesibilidad

### AccessibilityHelper Class

#### Funciones Principales
```kotlin
object AccessibilityHelper {
    // Verificar si la accesibilidad está habilitada
    fun isAccessibilityEnabled(context: Context): Boolean
    
    // Verificar si TalkBack está activo
    fun isTalkBackEnabled(context: Context): Boolean
    
    // Establecer descripción de contenido
    fun setContentDescription(view: View, description: String)
    
    // Hacer vista focusable
    fun makeViewFocusable(view: View)
    
    // Configurar accesibilidad para tarjetas
    fun setupAccessibilityForCard(view: View, title: String, description: String)
    
    // Configurar accesibilidad para botones
    fun setupAccessibilityForButton(view: View, text: String, action: String)
    
    // Anunciar texto para lectores de pantalla
    fun announceForAccessibility(view: View, text: String)
    
    // Ocultar vista de la accesibilidad
    fun hideFromAccessibility(view: View)
}
```

#### Uso Práctico
```kotlin
// En Activity o Fragment
AccessibilityHelper.setupAccessibilityForButton(
    binding.btnGuides,
    "Guías",
    "Abre la sección de guías de reparación"
)

// Anunciar cambios importantes
AccessibilityHelper.announceForAccessibility(
    binding.root,
    "Contenido cargado correctamente"
)
```

### 5. Gestión de Foco

#### Restauración de Foco
```kotlin
// Guardar foco antes de navegación
private var lastFocusedView: View? = null

override fun onPause() {
    super.onPause()
    lastFocusedView = currentFocus
}

override fun onResume() {
    super.onResume()
    lastFocusedView?.requestFocus()
}
```

#### Foco Programático
```kotlin
// Mover foco a elemento específico
binding.importantButton.requestFocus()

// Limpiar foco
binding.root.clearFocus()
```

### 6. Feedback Háptico

#### Implementación
```kotlin
// Feedback para acciones importantes
view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

// Feedback para errores
view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
```

## Testing de Accesibilidad

### 1. Tests Automatizados

#### Espresso Accessibility
```kotlin
@Test
fun testAccessibilityCompliance() {
    onView(withId(R.id.btnGuides))
        .check(matches(hasContentDescription()))
        .check(matches(isFocusable()))
        .check(matches(isClickable()))
}
```

#### Verificación de Tamaños
```kotlin
@Test
fun testMinimumTouchTargetSize() {
    onView(withId(R.id.btnGuides))
        .check(matches(hasMinimumSize(48, 48)))
}
```

### 2. Tests Manuales

#### Con TalkBack
1. Activar TalkBack en configuración
2. Navegar por la aplicación usando gestos
3. Verificar que todo el contenido sea leído correctamente
4. Probar navegación por exploración táctil

#### Con Switch Access
1. Conectar switch externo
2. Configurar Switch Access
3. Navegar usando solo el switch
4. Verificar acceso a todas las funcionalidades

#### Con Teclado Externo
1. Conectar teclado Bluetooth
2. Navegar usando Tab y Enter
3. Verificar orden lógico de foco
4. Probar atajos de teclado

## Directrices para Desarrolladores

### 1. Nuevos Componentes

#### Checklist de Accesibilidad
- [ ] Content description apropiada
- [ ] Tamaño mínimo de toque (48dp)
- [ ] Contraste de color adecuado
- [ ] Focusable si es interactivo
- [ ] Feedback visual y auditivo
- [ ] Soporte para lectores de pantalla

#### Ejemplo de Implementación
```kotlin
// Al crear un nuevo botón
private fun setupNewButton(button: View, text: String, action: String) {
    AccessibilityHelper.setupAccessibilityForButton(button, text, action)
    
    button.setOnClickListener {
        // Feedback háptico
        it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        
        // Anunciar acción
        AccessibilityHelper.announceForAccessibility(it, "Navegando a $text")
        
        // Lógica del botón
        performAction()
    }
}
```

### 2. Formularios Accesibles

#### Labels y Hints
```xml
<com.google.android.material.textfield.TextInputLayout
    android:hint="@string/email_hint">
    
    <com.google.android.material.textfield.TextInputEditText
        android:contentDescription="@string/email_description"
        android:inputType="textEmailAddress" />
</com.google.android.material.textfield.TextInputLayout>
```

#### Validación de Errores
```kotlin
private fun showError(inputLayout: TextInputLayout, error: String) {
    inputLayout.error = error
    inputLayout.requestFocus()
    
    // Anunciar error para lectores de pantalla
    AccessibilityHelper.announceForAccessibility(
        inputLayout,
        "Error: $error"
    )
}
```

### 3. Listas y RecyclerViews

#### ViewHolder Accesible
```kotlin
class AccessibleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    fun bind(item: GuideItem) {
        // Configurar accesibilidad
        AccessibilityHelper.setupAccessibilityForCard(
            itemView,
            item.title,
            item.description
        )
        
        // Configurar acción personalizada
        ViewCompat.setAccessibilityDelegate(itemView, object : AccessibilityDelegateCompat() {
            override fun onInitializeAccessibilityNodeInfo(
                host: View,
                info: AccessibilityNodeInfoCompat
            ) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.addAction(
                    AccessibilityNodeInfoCompat.AccessibilityActionCompat(
                        AccessibilityNodeInfoCompat.ACTION_CLICK,
                        "Abrir guía ${item.title}"
                    )
                )
            }
        })
    }
}
```

## Herramientas de Desarrollo

### 1. Accessibility Scanner
- Aplicación de Google para detectar problemas
- Análisis automático de la UI
- Sugerencias de mejora

### 2. Layout Inspector
- Verificar jerarquía de vistas
- Inspeccionar propiedades de accesibilidad
- Debugging de problemas de foco

### 3. Espresso Testing
- Tests automatizados de accesibilidad
- Verificación de compliance
- Integración en CI/CD

## Recursos Adicionales

### Documentación Oficial
- [Android Accessibility Guide](https://developer.android.com/guide/topics/ui/accessibility)
- [Material Design Accessibility](https://material.io/design/usability/accessibility.html)
- [WCAG 2.1 Guidelines](https://www.w3.org/WAI/WCAG21/quickref/)

### Herramientas de Testing
- Google Accessibility Scanner
- Accessibility Test Framework
- Switch Access
- TalkBack

### Comunidad
- Android Accessibility Community
- Material Design Guidelines
- Stack Overflow Accessibility Tags

## Mantenimiento Continuo

### 1. Auditorías Regulares
- Testing mensual con TalkBack
- Verificación de nuevas funcionalidades
- Actualización de documentación

### 2. Feedback de Usuarios
- Canal dedicado para reportes de accesibilidad
- Encuestas a usuarios con discapacidades
- Mejoras basadas en feedback real

### 3. Actualizaciones de Plataforma
- Seguimiento de nuevas APIs de accesibilidad
- Adopción de mejores prácticas emergentes
- Compatibilidad con nuevas tecnologías asistivas