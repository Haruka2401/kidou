# Diario de proceso — Kidou（起動）

Registro de cómo construí Kidou, mi primera app propia publicada en GitHub. Lo escribo para acordarme de las decisiones, los errores y lo que aprendí en el camino.

## 30 de diciembre de 2026 — Nace Kidou

### La idea

Quería una app de escritorio de «packs»: grupos predefinidos que, al pulsarlos, abrieran de golpe todo lo que uso en cada contexto — el juego, su playlist y las webs que siempre miro. Packs pensados: LoL, Overwatch, Silver Palace, Ocio y Desarrollo. La idea forma parte de una lista de apps propias que quiero hacer una a una, publicarlas en GitHub ya operativas y que me sirvan también para el CV.

Pedí ayuda a Claude para construirla paso a paso, de forma sencilla para un estudiante de primero de DAM, sin que me la generara entera sin entenderla.

### Primer error: la tecnología

La primera propuesta fue C# con Windows Forms y Visual Studio. Problema: yo trabajo desde un Mac y Visual Studio para Mac está discontinuado, así que esa vía no era viable. Cambiamos a **Java con Swing en VS Code**: funciona en mi Mac y se puede adaptar después a Windows, que es donde juego.

También hubo que instalar el **JDK 25** (instalador aarch64 de Apple Silicon, no el x64) y más tarde añadir la librería **FlatLaf** para modernizar el aspecto de Swing.

Lección: antes de elegir tecnología, comprobar dónde la voy a desarrollar y dónde la voy a usar.

### Construcción paso a paso

Empezamos con pasos pequeños: crear una ventana, añadir un botón, abrir una aplicación, abrir una web. Cuando la base funcionaba, completamos el modelo:

- Un `record Pack` con nombre, aplicación, imagen y lista de webs.
- Formulario para crear y editar packs; borrado con confirmación.
- Guardado en un archivo de texto (`~/.kidou-packs.txt`) en lugar de JSON: más simple para empezar.
- La playlist se trata como un enlace web más.
- El campo de aplicación puede quedar vacío para packs solo de webs, y el nombre va tal cual aparece en Aplicaciones, sin `.app`.

Al final pedí el `App.java` completo y la app quedó funcional: crear, editar, borrar y lanzar packs.

### Diseño: tarjetas como cartas

Con la app funcionando, quise que dejara de parecer una aplicación por defecto. Pedí tarjetas verticales parecidas a las cartas de campeones de mi web, EGG LOL, con el nombre abajo a la derecha.

Decisiones de diseño:

- Clase separada `Tarjeta.java` que extiende `JButton` y se dibuja con `paintComponent`.
- Rejilla de 3 columnas con `GridLayout(0, 3)`.
- Menú de clic derecho (`JPopupMenu`) para editar y borrar.
- Imágenes personalizadas por pack (JPG, PNG y GIF) con selector de archivos; se guarda la ruta de la imagen, no se copia el archivo.
- Tema oscuro con FlatLaf sobre fondo negro, violeta y turquesa como colores principales y azul para bordes y hover.
- Botones planos y transparentes con borde azul redondeado que se rellena al pasar el ratón, también en el formulario y en el menú contextual.
- Cabecera centrada: **KIDOU** / «Selecciona tu pack».
- Fuente elegida entre seis candidatas de Mac: **DIN Alternate**.

Nota que me llevo: si algún día vendo la app, cuidado con usar imágenes o arte de videojuegos de terceros en las tarjetas.

### Errores que salieron (y cómo se resolvieron)

1. **`Tarjeta.java` fuera de `src`.** Dos errores en `App.java` y la clase no se encontraba. Con una captura se vio: el archivo no estaba dentro de `src`. Moverlo y listo. Aprendí a hacer capturas en Mac con Cmd + Shift + 4 por el camino.
2. **Contenido pegado en el archivo equivocado.** `Tarjeta.java` contenía código de `App.java`. Los errores de las líneas 59–72 no encajaban con una clase que debía tener menos de 45 líneas. Solución: sustituir todo el contenido por la clase correcta.
3. **«Se ve igual».** El estilo plano no se aplicaba y los botones seguían con relieve. Hubo que forzar el aspecto con un método manual, `estiloPlano`.
4. **Texto negro sobre fondo negro.** Al aplicar el tema oscuro al formulario, los títulos y lo que escribía no se veían. Se corrigió poniendo color claro en títulos, texto y cursor.
5. **Selector de imágenes roto.** Los colores personalizados estropearon el selector de archivos anterior. Se rehízo para abrir la ventana de archivos de Mac y se comprobó el flujo Editar → Elegir imagen → Guardar.

Lección general: cuando algo falla, mirar primero lo básico — dónde está el archivo, qué contiene de verdad y si el color se ve sobre el fondo — antes de sospechar del código entero.

### GitHub y logo

El mismo día creé el repositorio público [Haruka2401/kidou](https://github.com/Haruka2401/kidou), subí la versión 1 dentro de su carpeta `Versión 1` (cada versión vivirá en la suya para que el historial quede claro), añadí un README en la raíz explicando qué hace la app, cómo ejecutarla y el roadmap, y cerré el logo: mi zorro kitsune en degradado violeta-turquesa con ojos naranjas, el mismo de mi marca HaruKa, con su `.ico` listo para cuando haga el ejecutable.

### Estado al cerrar el día

Kidou v1 funciona en Mac: tarjetas con imagen, crear/editar/borrar packs, menú contextual, guardado local e identidad visual propia. Limitaciones conocidas: solo abre aplicaciones en macOS, una sola app por pack, sin packs precargados y sin reordenar ni buscar.

### Siguientes pasos

- [ ] Soporte para Windows (donde juego de verdad)
- [ ] Varias aplicaciones por pack
- [ ] Los 5 packs de ejemplo precargados
- [ ] Copiar la imagen dentro de la app en vez de guardar solo la ruta
- [ ] Ejecutable con el logo y release en GitHub
- [ ] Valorar publicación en itch.io
