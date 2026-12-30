# Kidou（起動）

<p align="center"><img src="logo.png" alt="Logo de Kidou" width="180"></p>

**Elige un pack y se abre todo solo: el juego, su playlist y el navegador.**

Kidou es una app de escritorio para lanzar tu sesión completa con un clic. En vez de abrir el juego, buscar la playlist y abrir las webs que siempre miras, guardas todo eso como un *pack* y lo lanzas desde una tarjeta.

![Java](https://img.shields.io/badge/Java-Swing-orange) ![FlatLaf](https://img.shields.io/badge/UI-FlatLaf-6E5ADC) ![Estado](https://img.shields.io/badge/estado-v1-2DD4BF)

## Qué hace

- Tarjetas visuales con imagen para cada pack, en una rejilla oscura con hover.
- Crear packs con nombre, aplicación, webs/playlist (una por línea) e imagen propia.
- Un clic en la tarjeta abre la aplicación y todas las webs del pack.
- Clic derecho para editar o borrar un pack, con confirmación al borrar.
- Los packs se guardan en tu equipo (`~/.kidou-packs.txt`) y se cargan al abrir la app.
- Avisos claros si falta el nombre, no se encuentra la app o una web no se puede abrir.

## Packs de ejemplo

La idea de uso diario detrás de Kidou:

| Pack | Abre |
| --- | --- |
| LoL | League of Legends + playlist + deeplol |
| Overwatch | Overwatch + playlist de ranked |
| Silver Palace | Silver Palace + playlist + Prydwen |
| Ocio | Discord + Netflix, Prime Video, YouTube y HBO Max |
| Desarrollo | VS Code + GitHub y documentación |

## Cómo ejecutarla

Requisitos: JDK 17 o superior y la librería [FlatLaf](https://github.com/JFormDesigner/FlatLaf) en el classpath.

```bash
cd "Versión 1"
javac -cp flatlaf.jar -d bin src/*.java
java -cp bin:flatlaf.jar App
```

En VS Code: abre la carpeta `Versión 1`, añade el `.jar` de FlatLaf a las dependencias del proyecto y ejecuta `App.java`.

> Nota: la v1 abre aplicaciones con `open -a`, así que de momento funciona en macOS. El soporte para Windows está en el roadmap.

## Estructura del repositorio

```
kidou/
├── README.md        este archivo
├── logo.png         logo de Kidou
├── kidou-final.ico  icono del ejecutable
└── Versión 1/
    └── src/
        ├── App.java       ventana, packs, formulario y lanzamiento
        └── Tarjeta.java   tarjeta visual de cada pack
```

Cada versión de la app vive en su carpeta (`Versión 1`, `Versión 2`, …) para que el historial quede claro.

## Roadmap

- [ ] Soporte para Windows
- [ ] Varias aplicaciones por pack
- [ ] Packs de ejemplo precargados
- [ ] Reordenar tarjetas arrastrando y buscador
- [ ] Exportar e importar packs
- [ ] Instalador (.exe / .dmg) y releases en GitHub

## Diario de proceso

Cómo se construyó Kidou, decisión a decisión y error a error: [DIARIO.md](DIARIO.md).

## Autor

Hecho por [Jordi Castro](https://github.com/Haruka2401), estudiante de DAM, como parte de una serie de apps propias para usar a diario y publicar en GitHub.
