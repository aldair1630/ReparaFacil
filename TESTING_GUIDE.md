# Guía de Testing - ReparaFácil

## Introducción

Esta guía documenta la estrategia de testing implementada en ReparaFácil, incluyendo tests unitarios, de integración y de UI. El objetivo es mantener una alta calidad de código y detectar errores tempranamente.

## Estrategia de Testing

### Pirámide de Testing

```
        /\
       /  \
      / UI \     <- Pocos tests, costosos, lentos
     /______\
    /        \
   /Integration\ <- Tests moderados, costo medio
  /__________\
 /            \
/  Unit Tests  \  <- Muchos tests, rápidos, baratos
/______________\
```

### Distribución Recomendada
- **70% Unit Tests**: Lógica de negocio, ViewModels, Utilities
- **20% Integration Tests**: Interacciones entre componentes
- **10% UI Tests**: Flujos críticos de usuario

## Unit Tests

### Configuración

#### Dependencias (build.gradle)
```gradle
testImplementation 'junit:junit:4.13.2'
testImplementation 'org.mockito:mockito-core:5.7.0'
testImplementation 'org.mockito:mockito-inline:5.2.0'
testImplementation 'androidx.arch.core:core-testing:2.2.0'
testImplementation 'org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3'
testImplementation 'androidx.test:core:1.5.0'
testImplementation 'androidx.test.ext:junit:1.1.5'
testImplementation 'org.robolectric:robolectric:4.11.1'
```

### Ejemplos de Unit Tests

#### 1. Testing AnimationHelper
```kotlin
@RunWith(MockitoJUnitRunner::class)
class AnimationHelperTest {

    @Mock
    private lateinit var mockView: View

    @Test
    fun testFadeIn() {
        // Given
        `when`(mockView.context).thenReturn(mock())
        
        // When
        AnimationHelper.fadeIn(mockView)
        
        // Then
        verify(mockView).startAnimation(any(Animation::class.java))
    }

    @Test
    fun testScaleButton() {
        // Given
        `when`(mockView.context).thenReturn(mock())
        
        // When
        AnimationHelper.scaleButton(mockView)
        
        // Then
        verify(mockView).startAnimation(any(Animation::class.java))
    }
}
```

#### 2. Testing AccessibilityHelper
```kotlin
@RunWith(MockitoJUnitRunner::class)
class AccessibilityHelperTest {

    @Mock
    private lateinit var mockContext: Context
    
    @Mock
    private lateinit var mockView: View
    
    @Mock
    private lateinit var mockAccessibilityManager: AccessibilityManager

    @Test
    fun testIsAccessibilityEnabled_whenEnabled_returnsTrue() {
        // Given
        `when`(mockContext.getSystemService(Context.ACCESSIBILITY_SERVICE))
            .thenReturn(mockAccessibilityManager)
        `when`(mockAccessibilityManager.isEnabled).thenReturn(true)
        
        // When
        val result = AccessibilityHelper.isAccessibilityEnabled(mockContext)
        
        // Then
        assertTrue(result)
    }

    @Test
    fun testSetContentDescription() {
        // Given
        val description = "Test description"
        
        // When
        AccessibilityHelper.setContentDescription(mockView, description)
        
        // Then
        verify(mockView).contentDescription = description
    }
}
```

#### 3. Testing NetworkManager
```kotlin
@RunWith(MockitoJUnitRunner::class)
class NetworkManagerTest {

    @Mock
    private lateinit var mockContext: Context
    
    @Mock
    private lateinit var mockConnectivityManager: ConnectivityManager
    
    @Mock
    private lateinit var mockNetworkInfo: NetworkInfo

    @Test
    fun testIsNetworkAvailable_whenConnected_returnsTrue() {
        // Given
        `when`(mockContext.getSystemService(Context.CONNECTIVITY_SERVICE))
            .thenReturn(mockConnectivityManager)
        `when`(mockConnectivityManager.activeNetworkInfo).thenReturn(mockNetworkInfo)
        `when`(mockNetworkInfo.isConnected).thenReturn(true)
        
        val networkManager = NetworkManager(mockContext)
        
        // When
        val result = networkManager.isNetworkAvailable()
        
        // Then
        assertTrue(result)
    }
}
```

### Mejores Prácticas para Unit Tests

#### 1. Naming Convention
```kotlin
// Patrón: methodName_stateUnderTest_expectedBehavior
@Test
fun calculateTotal_withValidItems_returnsCorrectSum() { }

@Test
fun validateEmail_withInvalidFormat_returnsFalse() { }

@Test
fun loadData_whenNetworkUnavailable_throwsNetworkException() { }
```

#### 2. AAA Pattern (Arrange, Act, Assert)
```kotlin
@Test
fun testExample() {
    // Arrange (Given)
    val input = "test input"
    val expected = "expected output"
    
    // Act (When)
    val result = methodUnderTest(input)
    
    // Assert (Then)
    assertEquals(expected, result)
}
```

#### 3. Testing Coroutines
```kotlin
@ExperimentalCoroutinesApi
class CoroutineTest {
    
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    
    @Test
    fun testSuspendFunction() = runTest {
        // Given
        val repository = mockk<Repository>()
        coEvery { repository.getData() } returns testData
        
        // When
        val result = useCase.execute()
        
        // Then
        assertEquals(testData, result)
        coVerify { repository.getData() }
    }
}
```

## Integration Tests

### Configuración

#### Dependencias
```gradle
androidTestImplementation 'androidx.test.ext:junit:1.1.5'
androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
androidTestImplementation 'androidx.test.espresso:espresso-contrib:3.5.1'
androidTestImplementation 'androidx.test.espresso:espresso-intents:3.5.1'
androidTestImplementation 'androidx.test:runner:1.5.2'
androidTestImplementation 'androidx.test:rules:1.5.0'
androidTestImplementation 'org.mockito:mockito-android:5.7.0'
```

### Ejemplos de Integration Tests

#### 1. Testing MainActivity
```kotlin
@RunWith(AndroidJUnit4::class)
@LargeTest
class MainActivityTest {

    @Test
    fun testMainActivityLaunch() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then
        onView(withId(R.id.welcomeCard))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.btnGuides))
            .check(matches(isDisplayed()))
            .check(matches(isClickable()))
    }

    @Test
    fun testButtonsHaveContentDescription() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then
        onView(withId(R.id.btnGuides))
            .check(matches(hasContentDescription()))
        
        onView(withId(R.id.btnScripts))
            .check(matches(hasContentDescription()))
    }
}
```

#### 2. Testing Accessibility
```kotlin
@RunWith(AndroidJUnit4::class)
@LargeTest
class AccessibilityTest {

    @Test
    fun testAllButtonsHaveContentDescriptions() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then
        onView(withId(R.id.btnGuides))
            .check(matches(hasContentDescription()))
        
        onView(withId(R.id.btnScripts))
            .check(matches(hasContentDescription()))
    }

    @Test
    fun testButtonsFocusable() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then
        onView(withId(R.id.btnGuides))
            .check(matches(isFocusable()))
    }
}
```

### Custom Matchers

#### Accessibility Matchers
```kotlin
object AccessibilityMatchers {
    
    fun hasMinimumSize(minWidth: Int, minHeight: Int): Matcher<View> {
        return object : BoundedMatcher<View, View>(View::class.java) {
            override fun describeTo(description: Description) {
                description.appendText("has minimum size ${minWidth}x${minHeight}")
            }
            
            override fun matchesSafely(view: View): Boolean {
                return view.width >= minWidth && view.height >= minHeight
            }
        }
    }
    
    fun hasContentDescription(): Matcher<View> {
        return object : BoundedMatcher<View, View>(View::class.java) {
            override fun describeTo(description: Description) {
                description.appendText("has content description")
            }
            
            override fun matchesSafely(view: View): Boolean {
                return !view.contentDescription.isNullOrEmpty()
            }
        }
    }
}
```

## UI Tests (End-to-End)

### Page Object Pattern

#### MainActivity Page Object
```kotlin
class MainActivityPage {
    
    fun clickGuidesButton(): GuideActivityPage {
        onView(withId(R.id.btnGuides)).perform(click())
        return GuideActivityPage()
    }
    
    fun clickScriptsButton(): ScriptActivityPage {
        onView(withId(R.id.btnScripts)).perform(click())
        return ScriptActivityPage()
    }
    
    fun verifyWelcomeCardDisplayed(): MainActivityPage {
        onView(withId(R.id.welcomeCard))
            .check(matches(isDisplayed()))
        return this
    }
    
    fun verifyAllButtonsDisplayed(): MainActivityPage {
        onView(withId(R.id.btnGuides))
            .check(matches(isDisplayed()))
        onView(withId(R.id.btnScripts))
            .check(matches(isDisplayed()))
        // ... otros botones
        return this
    }
}
```

#### Test usando Page Objects
```kotlin
@RunWith(AndroidJUnit4::class)
@LargeTest
class UserFlowTest {
    
    @Test
    fun testCompleteUserFlow() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // When & Then
        MainActivityPage()
            .verifyWelcomeCardDisplayed()
            .verifyAllButtonsDisplayed()
            .clickGuidesButton()
            .verifyGuidesLoaded()
            .navigateBack()
            .clickScriptsButton()
            .verifyScriptsLoaded()
    }
}
```

## Test Data Management

### Test Fixtures
```kotlin
object TestData {
    
    val sampleGuide = Guide(
        id = "test-guide-1",
        title = "Test Guide",
        description = "Test Description",
        steps = listOf(
            Step("Step 1", "Description 1"),
            Step("Step 2", "Description 2")
        )
    )
    
    val sampleGuides = listOf(
        sampleGuide,
        Guide("test-guide-2", "Guide 2", "Description 2", emptyList())
    )
    
    fun createMockNetworkManager(isConnected: Boolean = true): NetworkManager {
        return mockk<NetworkManager> {
            every { isNetworkAvailable() } returns isConnected
            every { getNetworkType() } returns if (isConnected) "WiFi" else "None"
        }
    }
}
```

### Database Testing
```kotlin
@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    
    private lateinit var database: AppDatabase
    private lateinit var guideDao: GuideDao
    
    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        
        guideDao = database.guideDao()
    }
    
    @After
    fun teardown() {
        database.close()
    }
    
    @Test
    fun testInsertAndRetrieveGuide() = runTest {
        // Given
        val guide = TestData.sampleGuide
        
        // When
        guideDao.insert(guide)
        val retrieved = guideDao.getById(guide.id)
        
        // Then
        assertEquals(guide, retrieved)
    }
}
```

## Mocking Strategies

### Mockito con Kotlin
```kotlin
class ServiceTest {
    
    @Mock
    private lateinit var mockRepository: Repository
    
    @Mock
    private lateinit var mockNetworkManager: NetworkManager
    
    private lateinit var service: Service
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        service = Service(mockRepository, mockNetworkManager)
    }
    
    @Test
    fun testServiceMethod() {
        // Given
        `when`(mockRepository.getData()).thenReturn(testData)
        `when`(mockNetworkManager.isNetworkAvailable()).thenReturn(true)
        
        // When
        val result = service.processData()
        
        // Then
        verify(mockRepository).getData()
        verify(mockNetworkManager).isNetworkAvailable()
        assertEquals(expectedResult, result)
    }
}
```

### MockK (alternativa moderna)
```kotlin
class ServiceTestWithMockK {
    
    private val mockRepository = mockk<Repository>()
    private val mockNetworkManager = mockk<NetworkManager>()
    private val service = Service(mockRepository, mockNetworkManager)
    
    @Test
    fun testServiceMethod() {
        // Given
        every { mockRepository.getData() } returns testData
        every { mockNetworkManager.isNetworkAvailable() } returns true
        
        // When
        val result = service.processData()
        
        // Then
        verify { mockRepository.getData() }
        verify { mockNetworkManager.isNetworkAvailable() }
        assertEquals(expectedResult, result)
    }
}
```

## Continuous Integration

### GitHub Actions Configuration
```yaml
name: Android CI

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 11
      uses: actions/setup-java@v3
      with:
        java-version: '11'
        distribution: 'temurin'
        
    - name: Cache Gradle packages
      uses: actions/cache@v3
      with:
        path: |
          ~/.gradle/caches
          ~/.gradle/wrapper
        key: ${{ runner.os }}-gradle-${{ hashFiles('**/*.gradle*', '**/gradle-wrapper.properties') }}
        restore-keys: |
          ${{ runner.os }}-gradle-
          
    - name: Run unit tests
      run: ./gradlew test
      
    - name: Run instrumented tests
      uses: reactivecircus/android-emulator-runner@v2
      with:
        api-level: 29
        script: ./gradlew connectedAndroidTest
        
    - name: Generate test report
      run: ./gradlew jacocoTestReport
      
    - name: Upload coverage to Codecov
      uses: codecov/codecov-action@v3
```

## Test Coverage

### JaCoCo Configuration
```gradle
apply plugin: 'jacoco'

jacoco {
    toolVersion = "0.8.8"
}

tasks.withType(Test) {
    jacoco.includeNoLocationClasses = true
    jacoco.excludes = ['jdk.internal.*']
}

task jacocoTestReport(type: JacocoReport, dependsOn: ['testDebugUnitTest']) {
    reports {
        xml.enabled = true
        html.enabled = true
    }

    def fileFilter = [
        '**/R.class',
        '**/R$*.class',
        '**/BuildConfig.*',
        '**/Manifest*.*',
        '**/*Test*.*',
        'android/**/*.*'
    ]
    
    def debugTree = fileTree(dir: "$project.buildDir/intermediates/javac/debug", excludes: fileFilter)
    def mainSrc = "$project.projectDir/src/main/java"

    sourceDirectories.setFrom(files([mainSrc]))
    classDirectories.setFrom(files([debugTree]))
    executionData.setFrom(fileTree(dir: project.buildDir, includes: [
        'jacoco/testDebugUnitTest.exec',
        'outputs/code_coverage/debugAndroidTest/connected/**/*.ec'
    ]))
}
```

## Mejores Prácticas

### 1. Test Naming
- Usar nombres descriptivos
- Incluir el escenario y resultado esperado
- Mantener consistencia en el proyecto

### 2. Test Organization
- Agrupar tests relacionados en clases
- Usar @Before y @After para setup/cleanup
- Mantener tests independientes

### 3. Test Data
- Usar builders para objetos complejos
- Centralizar datos de prueba
- Evitar hardcoding de valores

### 4. Assertions
- Una assertion por test (cuando sea posible)
- Usar assertions específicas
- Incluir mensajes descriptivos

### 5. Performance
- Mantener tests rápidos
- Usar mocks para dependencias externas
- Paralelizar cuando sea posible

## Herramientas Adicionales

### 1. Test Runners
- JUnit 4/5
- AndroidJUnit4
- Robolectric

### 2. Assertion Libraries
- AssertJ
- Truth (Google)
- Hamcrest

### 3. Mock Frameworks
- Mockito
- MockK
- PowerMock

### 4. UI Testing
- Espresso
- UI Automator
- Appium

## Debugging Tests

### 1. Test Failures
```kotlin
@Test
fun debuggingExample() {
    try {
        // Test logic
        val result = methodUnderTest()
        assertEquals(expected, result)
    } catch (AssertionError e) {
        println("Expected: $expected")
        println("Actual: $result")
        println("Difference: ${expected - result}")
        throw e
    }
}
```

### 2. Logging en Tests
```kotlin
@Test
fun testWithLogging() {
    Log.d("TEST", "Starting test")
    
    // Test logic
    
    Log.d("TEST", "Test completed")
}
```

### 3. Screenshots en UI Tests
```kotlin
@Test
fun testWithScreenshot() {
    // Test logic
    
    // Capturar screenshot en caso de fallo
    if (testFailed) {
        takeScreenshot("test_failure_${System.currentTimeMillis()}")
    }
}
```

## Mantenimiento de Tests

### 1. Refactoring
- Mantener tests actualizados con cambios de código
- Eliminar tests obsoletos
- Mejorar tests frágiles

### 2. Performance Monitoring
- Monitorear tiempo de ejecución
- Identificar tests lentos
- Optimizar cuando sea necesario

### 3. Coverage Goals
- Mantener >80% coverage para lógica crítica
- >60% coverage general
- 100% coverage para utilities y helpers