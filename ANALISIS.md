## E1 — Sin internet desde el inicio

**a) Resultado esperado**

Al iniciar la aplicación sin conexión a internet y entrar en la sección Personajes, se esperaba que apareciera un mensaje indicando que no había conexión, junto con el botón Reintentar. Después de recuperar la conexión, la lista debía cargarse correctamente.

**b) Resultado obtenido**

Al activar el modo avión, la aplicación permaneció abierta y detectó correctamente la ausencia de conexión con el servidor SWAPI.

Inicialmente, el mensaje de error aparecía en inglés y mostraba información técnica de la excepción. Después de realizar una corrección en el código, se consiguió mostrar un mensaje amigable en español:

"Sin conexión. Revisa tu internet e inténtalo de nuevo."

También se comprobó que el botón Reintentar permite recuperar la información cuando se restablece la conexión.

**c) Errores encontrados y solución aplicada**

Se identificó que PersonajesViewModel.kt utilizaba directamente error.message para mostrar los errores. Esto provocaba que la aplicación presentara mensajes técnicos en inglés.

Para solucionarlo, se realizaron los siguientes cambios:

- Se agregó el import de la función aMensajeUsuario():

- import com.example.julian_bernalholocrongalactico.ui.components.aMensajeUsuario

- En cargarPersonajes(), se reemplazó el mensaje técnico por:

error.aMensajeUsuario()

- Se aplicó la misma corrección en buscarPersonajes() y cargarMasPersonajes(), para mantener un manejo uniforme de los errores.

De esta manera, el ViewModel delega la conversión de las excepciones a mensajes comprensibles en la función aMensajeUsuario(), ubicada en EstadosComunes.kt.

Resultado final: la aplicación permanece estable sin conexión, presenta un mensaje en español y conserva la funcionalidad de reintento.

Evidencias:

screenshots/E1_error_sin_internet.png

screenshots/E1_recuperacion_conexion.png

E1_error_sin_internet_MENSAJE_CORREGIDO.png

## E2 — Se cae la red al paginar

**a) Resultado esperado**

Al cargar la primera página de personajes, desactivar la conexión a internet y pulsar «Cargar más personajes», se esperaba que la aplicación conservara los registros existentes y mostrara un mensaje de error de conexión, sin cerrar la aplicación ni perder la información.

Después de recuperar internet y pulsar «Reintentar», se esperaba que la paginación continuara y agregara los siguientes personajes sin duplicar los anteriores.

**b) Resultado obtenido**

Al desactivar el modo avión y solicitar más personajes, la aplicación mostró el mensaje:

"Sin conexión. Revisa tu internet e inténtalo de nuevo."

Los personajes que ya estaban cargados permanecieron visibles y la aplicación conservó el botón de reintento.

Posteriormente, se restableció la conexión y se pulsó «Reintentar». La aplicación recuperó la comunicación con SWAPI y agregó nuevos personajes a la lista, entre ellos Anakin Skywalker y Wilhuff Tarkin.

En los registros visibles no se observaron personajes duplicados.

**c) Errores encontrados y solución aplicada**

Se comprobó que, ante un fallo durante la paginación, la aplicación conserva la lista existente y muestra el error mediante `errorPaginacion`, sin reemplazar el estado completo de la pantalla.

No fue necesario realizar modificaciones adicionales en el código para superar esta prueba.

**Evidencias:**
- `screenshots/E2_error_paginacion.png`
- `screenshots/E2_recuperacion_paginacion.png`


## E3 — Búsqueda sin resultados

**a) Resultado esperado**

Al realizar una búsqueda utilizando el término `xyz`, se esperaba que la API SWAPI devolviera una lista vacía. La aplicación debía mostrar el componente `EmptyView` con un mensaje indicando que no se encontraron personajes, sin provocar errores ni mostrar una pantalla en blanco.

**b) Resultado obtenido**

Se escribió `xyz` en la barra de búsqueda y se pulsó el botón Buscar.

La aplicación procesó la consulta y mostró correctamente el siguiente mensaje:

"No encontramos personajes con 'xyz'."

No se mostraron personajes ni errores técnicos. La aplicación permaneció abierta y funcional.

**c) Errores encontrados y solución aplicada**

No se encontraron errores durante esta prueba. El comportamiento coincidió con el resultado esperado.

El ViewModel identificó que la lista recibida estaba vacía y actualizó el estado a `PersonajesUiState.Empty`, permitiendo que la interfaz mostrara el componente `EmptyView`.

**Evidencia:**
- `screenshots/E3_busqueda_sin_resultados.png`

**Resultado final:** prueba superada. La búsqueda sin resultados se gestiona correctamente mediante el estado vacío de la interfaz.

## E4 — Recurso inexistente (error 404)

**a) Resultado esperado**

Al agregar temporalmente un botón en Home que navegue a `detalle/17`, se esperaba que SWAPI respondiera con un error HTTP 404 y que la aplicación mostrara un mensaje comprensible para el usuario, sin cerrarse.

**b) Resultado obtenido**

Se agregó un botón temporal en la pantalla principal con el texto «Probar personaje inexistente (ID 17)».

Al pulsarlo, la aplicación navegó correctamente hacia `detalle/17` y recibió el error HTTP 404 de SWAPI.

Inicialmente, la pantalla mostraba el mensaje técnico «HTTP 404». Después de corregir el manejo de excepciones, la aplicación presentó correctamente el mensaje:

«No encontramos ese registro en el Holocrón».

La aplicación permaneció abierta y mostró el botón Reintentar.

**c) Errores encontrados y solución aplicada**

Se identificó que `DetalleViewModel.kt` utilizaba directamente `error.message`, provocando que se mostrara el mensaje técnico de Retrofit.

Para solucionarlo:

1. Se importó la función `aMensajeUsuario()` desde `ui.components`.
2. Se modificó el bloque `onFailure` de `DetalleViewModel`.
3. Se reemplazó `error.message` por `error.aMensajeUsuario()`.

Con este cambio, los errores HTTP 404 se convierten en mensajes comprensibles para el usuario.

**Evidencias:**
- `screenshots/E4_error_404_inicial.png`
- `screenshots/E4_recurso_inexistente_MENSAJE_CORREGIDO.png`

**Resultado final:** prueba superada. La aplicación identifica correctamente los recursos inexistentes y muestra un mensaje amigable sin provocar cierres inesperados.

## E5 — Rotación durante la carga

**a) Resultado esperado**

Al abrir el detalle de Luke Skywalker y rotar el dispositivo mientras aparece el indicador de carga, se esperaba que la aplicación conservara la información del personaje y evitara realizar una segunda petición innecesaria al servidor.

**b) Resultado obtenido**

Se abrió el detalle de Luke Skywalker (ID 1) y se rotó el emulador mientras la petición estaba en curso.

La aplicación completó la carga y mostró correctamente la información del personaje en orientación horizontal. Se conservaron su nombre, altura, peso, año de nacimiento, género y planeta natal.

En Logcat se registró:

`Detalle 1 en 276 ms`

Se observó una sola medición para la carga realizada durante esta prueba, sin evidencia de una petición duplicada provocada por la rotación.

**c) Errores encontrados y solución aplicada**

No se encontraron errores durante la prueba. El comportamiento coincidió con el resultado esperado.

El `DetalleViewModel` conserva el estado de la pantalla durante los cambios de configuración y evita repetir la carga cuando recibe nuevamente el mismo identificador.

**Evidencias:**
- `screenshots/E5_detalle_despues_rotacion.png`
- `screenshots/E5_logcat_sin_peticion_duplicada.png`

### E6 — Comparación secuencial vs. paralelo

**a) Objetivo**

Comparar el tiempo de respuesta de dos estrategias de ejecución de peticiones HTTP para obtener los datos relacionados con Luke Skywalker (ID 1): ejecución secuencial y ejecución paralela mediante Kotlin Coroutines.

**b) Resultados obtenidos**

Se realizaron tres mediciones con cada estrategia utilizando el mismo personaje.

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---:|---:|
| 1 | 717 | 296 |
| 2 | 714 | 212 |
| 3 | 667 | 331 |
| **Promedio** | **699,33** | **279,67** |

**c) Análisis de resultados**

El promedio de ejecución secuencial fue de 699,33 ms, mientras que la ejecución paralela presentó un promedio de 279,67 ms.

La diferencia fue de 419,66 ms, lo que representa una reducción aproximada del 60,02 % en el tiempo de carga.

Estos resultados demuestran que utilizar `async` y `awaitAll()` permite ejecutar las peticiones concurrentemente, reduciendo significativamente el tiempo total de espera frente a una ejecución secuencial.

**d) Comparación con la estimación del Tema 5**

Los resultados experimentales permiten comprobar la ventaja de las corrutinas cuando existen varias peticiones independientes.

Los tiempos pueden variar entre intentos debido a factores como la latencia de internet, la respuesta del servidor y las condiciones de ejecución del dispositivo.

**e) Conclusión**

La estrategia paralela obtuvo mejores resultados en las tres mediciones realizadas. Por tanto, se mantiene como la implementación seleccionada para Holocrón Galáctico.

**Evidencias:**
- `screenshots/E6_mediciones_secuenciales.png`
- `screenshots/E6_mediciones_paralelas.png`

## Parte 7 — Reto avanzado: búsqueda en vivo con debounce

Se implementó una búsqueda automática de personajes mediante
MutableStateFlow, debounce(500), distinctUntilChanged y
flatMapLatest.

La búsqueda se ejecuta 500 ms después de que el usuario deja
de escribir. Además, flatMapLatest permite cancelar búsquedas
anteriores cuando se introduce una consulta nueva.

### Comparación de peticiones

- Sin debounce: al escribir "luke" letra por letra se pueden
  generar 4 peticiones: l, lu, luk y luke.
- Con debounce: si se escribe sin pausas superiores a 500 ms,
  se genera 1 petición para la consulta final: luke.

### Resultado

Se eliminó el botón Buscar y se implementó la búsqueda
automática desde el campo de texto.