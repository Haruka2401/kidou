# Kidou（起動）— Versión 2

## 31 de diciembre de 2026 — Varias apps, Windows y packs precargados

La versión 1 funcionaba en Mac, pero tenía tres limitaciones claras: una sola aplicación por pack, no abría aplicaciones en Windows (donde juego de verdad) y arrancaba vacía. La versión 2 ataca justo eso, en ese orden.

### 1. Varias aplicaciones por pack

El modelo de datos cambia: el `record Pack` pasa de guardar una `String app` a una `List<String> apps`. En el formulario, el campo de una línea se convierte en un cuadro de texto con una aplicación por línea, igual que las webs. Al abrir el pack, se recorren todas las aplicaciones.

Detalle aprendido: para separar las líneas se usa `split("\\R")`, que entiende cualquier salto de línea, y no se separa por espacios, porque los nombres de aplicaciones pueden llevar espacios.

### 2. Soporte para Windows

En macOS las aplicaciones se abren por nombre con `open -a`. En Windows eso no existe: hay que dar la ruta del ejecutable. La solución: si lo escrito es una ruta absoluta que existe, se abre con `Desktop.getDesktop().open()`, como un doble clic; si no, en Mac se sigue usando `open -a` por nombre, y en Windows se avisa de que la ruta no se encuentra.

Error típico previsto: al copiar una ruta en Windows con «Copiar como ruta de acceso», viene entre comillas. El código las quita antes de comprobar si el archivo existe.

### 3. Los 5 packs precargados

Si no existe el archivo de packs, es la primera vez: se crean los cinco packs de ejemplo (LoL, Overwatch, Silver Palace, Ocio y Desarrollo) con sus webs y se guardan. Van sin aplicaciones a propósito: cada PC las tiene en un sitio distinto, así que las añade cada uno en su equipo.

Para crearlos se usa `String... webs`, que permite pasar las webs que quieras sin montar listas a mano.

### El archivo de datos cambia de formato

Con varias apps, el formato antiguo (nombre, app, imagen, webs separados por tabuladores) se queda corto. Ahora cada dato lleva su prefijo: `app:` para aplicaciones e `img:` para la imagen; el resto son webs.

Lo importante: el lector nuevo sigue entendiendo el formato antiguo de la versión 1 (si el segundo dato no lleva prefijo, es la aplicación de antes), así que los packs ya guardados no se pierden al actualizar.

### Errores y cosas a vigilar

- **Compatibilidad del archivo:** si el lector solo entendiera el formato nuevo, al abrir la v2 los packs de la v1 se leerían mal. Por eso el formato antiguo se trata como caso especial en la carga.
- **Rutas con comillas en Windows:** sin quitarlas, `File.exists()` devuelve falso y la app «no se encuentra» aunque la ruta sea correcta.
- **Fuente en la tarjeta:** `Tarjeta.java` usaba una fuente fija de Mac; ahora usa la constante `App.FUENTE`, para que el aspecto sea el mismo en los dos sistemas.
- **Pendiente de probar en Windows:** esta versión se sube sin probar en el PC de Windows; la prueba real es abrir un pack con varias aplicaciones allí.

### Estado

Kidou v2: varias aplicaciones por pack, apertura por ruta en Windows y por nombre en Mac, 5 packs precargados en el primer arranque y compatibilidad con los datos de la v1. Sigue sin reordenar ni buscar, y la imagen se guarda como ruta, sin copiar el archivo.
