## E1 — Sin internet desde el inicio

**a) Resultado esperado**

Al iniciar la aplicación sin conexión a internet y entrar en la sección Personajes, se esperaba que apareciera un mensaje indicando que no había conexión, junto con el botón Reintentar. Después de recuperar la conexión, la lista debía cargarse correctamente.

**b) Resultado obtenido**

Al activar el modo avión, la aplicación permaneció abierta y mostró un mensaje de error indicando que no podía conectarse con el servidor SWAPI. También apareció el botón Reintentar.

Después de desactivar el modo avión y pulsar Reintentar, la aplicación recuperó la conexión y cargó correctamente la lista de personajes.

**c) Errores y observaciones**

La prueba de conexión y recuperación fue exitosa. Sin embargo, se identificó que el mensaje de error aparece en inglés y muestra información técnica. Se debe ajustar para presentar un mensaje amigable en español.

**Evidencias:**
- `screenshots/E1_error_sin_internet.png`
- `screenshots/E1_recuperacion_conexion.png`

**Estado:** Prueba funcional, pendiente de ajustar el mensaje de error.