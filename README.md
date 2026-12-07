# TorneoTotal

Aplicación de escritorio en Java para organizar torneos deportivos. Permite registrar participantes, formar grupos y llaves, registrar resultados y consultar tablas de posiciones. Los datos se guardan en archivos CSV.

Proyecto final del curso Desarrollo de Software Orientado a Objetos, Escuela Profesional de Ingeniería de Sistemas (EPIS), Universidad Nacional de San Agustín de Arequipa (UNSA), 2026.

## Contenido

1. [Equipo de desarrollo](#equipo-de-desarrollo)
2. [Descripción general](#descripción-general)
3. [Funcionalidades](#funcionalidades)
4. [Tecnologías](#tecnologías)
5. [Estructura del proyecto](#estructura-del-proyecto)
6. [Instalación y ejecución](#instalación-y-ejecución)
7. [Manual de usuario](#manual-de-usuario)
8. [Capturas de pantalla](#capturas-de-pantalla)
9. [Metodología de trabajo](#metodología-de-trabajo)
10. [Trabajo futuro](#trabajo-futuro)
11. [Licencia](#licencia)

## Equipo de desarrollo

**Nombre del equipo:** Los Sin Tokens

| N.º | Apellidos y nombres | Módulo a cargo |
|-----|---------------------|----------------|
| 1 | Mamáni Paucar Francisco Joan (líder) | Tenis de mesa |
| 2 | Mendoza Florez Yael Jesus | Fútbol |
| 3 | Bobbio Pérez Kiara Antonella | Vóley |
| 4 | Sacari Pacoambia Delisse Anamilé | Básquet |

## Descripción general

TorneoTotal reúne cuatro deportes en una sola aplicación. Desde un menú principal se elige el deporte y se abre su módulo correspondiente.

| Tipo | Deporte | Formato del torneo |
|------|---------|--------------------|
| Individual | Tenis de mesa | Fase de grupos y eliminación directa |
| Por equipos | Fútbol | Liga, todos contra todos a una vuelta |
| Por equipos | Básquet | Eliminación directa por rondas |
| Por equipos | Vóley | Llaves aleatorias con resultado manual o simulado |

## Funcionalidades

### Tenis de mesa

- Registro, edición y eliminación de jugadores, con nivel de fuerza de 1 a 10 (se elige con estrellas).
- Formación automática de grupos de hasta 4 jugadores, equilibrados por nivel de fuerza.
- Fase de grupos todos contra todos. Clasifican los 2 primeros de cada grupo.
- Sorteo de llaves de eliminación directa, con pase libre (BYE) cuando hace falta y cuadro gráfico.
- Partidos al mejor de 5 sets. Cada set se registra por puntos (11 con 2 de diferencia) y el ganador se calcula automáticamente.
- Ranking general: 3 puntos por victoria y 1 por derrota.
- Guardar, abrir, buscar y eliminar torneos. Búsqueda por nombre, ID, deporte o fecha.
- Aviso de cambios sin guardar y atajos de teclado: Ctrl+N (nuevo), Ctrl+O (abrir) y Ctrl+S (guardar).

### Fútbol

- Registro de equipos y jugadores (posición, camiseta, titular o suplente). Cada equipo necesita 11 titulares.
- Fixture todos contra todos a una vuelta.
- Registro de resultados y eventos del partido: goles, autogoles y tarjetas amarillas o rojas, con validaciones.
- Tabla de posiciones: 3 puntos por victoria y 1 por empate. Desempate por diferencia de goles y goles a favor.
- Tabla de goleadores.
- Guardado automático, opción «Guardar como…», opción «Abrir…» y carga de datos de ejemplo.

### Básquet

- Registro de equipos y de jugadores en una bolsa, desde la cual se forman equipos nuevos.
- Llaves aleatorias, pase libre cuando el número de equipos es impar y generación de rondas hasta definir al campeón.
- Ventana de partido en vivo con cronómetro, períodos, botones de +1, +2 y +3 puntos y tiempo extra.
- Guardado y carga de datos en CSV.

### Vóley

- Registro y búsqueda de equipos.
- Llaves aleatorias.
- Registro del marcador por sets, de forma manual o simulada según la fuerza de cada equipo.
- Guardado automático en CSV.

### Estado del proyecto

- [x] Creación de torneos individuales y por equipos
- [x] Registro de jugadores y equipos
- [x] Formación de grupos y llaves
- [x] Registro de marcadores y resultados
- [x] Tabla de posiciones y ranking
- [x] Persistencia en archivos CSV
- [ ] Persistencia en base de datos (MySQL con JDBC)
- [ ] Interfaz visual unificada para los cuatro deportes

## Tecnologías

| Componente | Tecnología |
|------------|------------|
| Lenguaje | Java 11 o superior |
| Interfaz gráfica | Java Swing |
| Apariencia (Look and Feel) | FlatLaf |
| Persistencia actual | Archivos CSV (UTF-8) |
| Persistencia prevista | MySQL con JDBC |
| Arquitectura | MVC (Modelo, Vista, Controlador) |
| Diseño | Programación orientada a objetos y UML |
| Control de versiones | Git y GitHub |
| Metodología | Scrum simplificado |

## Estructura del proyecto

```
Torneo_Total/
├── src/
│   ├── app/pruebas/     Clases con método main y pruebas
│   ├── model/           Clases del dominio (compartidas y de cada deporte)
│   ├── view/            Ventanas y paneles Swing
│   ├── controller/      Controladores de cada deporte
│   └── persistencia/    Lectura y escritura de archivos CSV
├── datos/               Archivos CSV generados al ejecutar la aplicación
├── lib/                 Librerías externas (FlatLaf)
├── docs/                Diagramas UML, informes semanales y capturas
└── README.md
```

### Arquitectura

La aplicación sigue el patrón MVC:

- **Modelo:** reglas y datos del torneo. No depende de la interfaz. Las clases `Equipo`, `Jugador` y `Partido` son comunes y cada deporte las extiende.
- **Vista:** ventanas y paneles que muestran la información y reciben las acciones del usuario.
- **Controlador:** valida las acciones, actualiza el modelo y ordena el guardado.

La persistencia está separada mediante la interfaz `Repositorio` (métodos `guardar()` y `cargar()`). Esto permite incorporar una base de datos más adelante sin modificar la interfaz gráfica. Al guardar, cada archivo se escribe primero como temporal y luego reemplaza al original, para evitar daños si ocurre un error.

## Instalación y ejecución

### Requisitos

- JDK 11 o superior
- Librería FlatLaf en la carpeta `lib/` (archivo `flatlaf-<versión>.jar`)
- Un IDE como Eclipse o VS Code (opcional)

### Pasos

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/kyssifur/Torneo_Total
   cd Torneo_Total
   ```

2. Compilar desde la carpeta raíz del proyecto.

   Linux y macOS:
   ```bash
   mkdir -p out
   javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
   ```

   Windows (PowerShell):
   ```powershell
   $fuentes = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName
   javac -encoding UTF-8 -cp "lib/*" -d out $fuentes
   ```

3. Ejecutar el menú principal desde la carpeta raíz, para que la carpeta `datos/` se cree en el lugar correcto.

   Linux y macOS:
   ```bash
   java -cp "out:lib/*" app.pruebas.MainPrincipal
   ```

   Windows:
   ```powershell
   java -cp "out;lib/*" app.pruebas.MainPrincipal
   ```

Como alternativa, se puede abrir el proyecto en un IDE, agregar el `.jar` de `lib/` a las librerías y ejecutar la clase `MainPrincipal`.

### Ejecutar un módulo por separado

| Módulo | Clase principal |
|--------|-----------------|
| Tenis de mesa | `app.pruebas.MainTenisDeMesa` |
| Fútbol | `app.pruebas.MainFutbolGUI` |
| Básquet | `app.pruebas.MainBasquet` |
| Vóley | `app.pruebas.MainVoley` |

### Pruebas automáticas

El módulo de tenis de mesa incluye pruebas automáticas:

```bash
java -cp "out:lib/*" app.pruebas.PruebasTenisDeMesa
```

Al terminar muestra cuántas comprobaciones fueron correctas y cuáles fallaron.

## Manual de usuario

Los datos se guardan en la carpeta `datos/<deporte>/`.

### Tenis de mesa

1. Elegir «Crear torneo» o «Abrir torneo» en la pantalla de inicio.
2. En la pestaña **Jugadores**, registrar al menos 4 jugadores y pulsar «Crear grupos». Después de crear los grupos ya no se pueden agregar ni eliminar jugadores.
3. En la pestaña **Grupos**, registrar el resultado de cada partido con el botón «Registrar».
4. Cuando todos los partidos de grupo estén jugados, ir a **Llaves y sorteo** y pulsar «Realizar sorteo».
5. Registrar los resultados de las llaves hasta definir al campeón.
6. Consultar la pestaña **Ranking** y guardar el torneo con Ctrl+S.

### Fútbol

1. En **Equipos y jugadores**, registrar los equipos y sus jugadores. También se puede usar «Cargar datos de ejemplo».
2. En **Partidos y resultados**, pulsar «Generar fixture».
3. Seleccionar un partido, guardar su resultado y agregar los eventos (goles y tarjetas).
4. Consultar **Tabla de posiciones** y **Goleadores**.

### Básquet

1. Registrar equipos o agregar jugadores a la bolsa y formar equipos con ella.
2. Pulsar «Generar Llaves».
3. Pulsar «Siguiente Partido / Jugar» para abrir la ventana del partido en vivo.
4. Repetir hasta que se defina al campeón y pulsar «Guardar Local» para conservar los datos.

### Vóley

1. En **Equipos**, registrar los equipos.
2. En **Llaves**, pulsar «Generar llaves (Aleatorio)».
3. En **Partidos**, indicar el número de partido y registrar los sets manualmente o usar «Simular partido».

## Capturas de pantalla

Las imágenes se guardan en `docs/capturas/`.

| Pantalla | Archivo |
|----------|---------|
| Menú principal | `docs/capturas/menu.png` |
| Tenis de mesa: llaves | `docs/capturas/tt_llaves.png` |
| Fútbol: tabla de posiciones | `docs/capturas/futbol_tabla.png` |
| Básquet: partido en vivo | `docs/capturas/basquet_vivo.png` |

## Metodología de trabajo

### Scrum

- 4 sprints de 1 semana cada uno.
- Presentación de avance semanal.
- Product Backlog y tablero en GitHub Projects.
- Informes semanales en `docs/informes/`.

### Flujo con Git

- La rama `main` siempre debe compilar y ejecutarse.
- Cada módulo se desarrolla en su propia rama (por ejemplo `feature/futbol`).
- Los cambios llegan a `main` mediante Pull Request revisado por otro integrante.
- Los commits son pequeños y con mensajes claros (por ejemplo: `Agrega clase PartidoFutbol`).
- Antes de empezar a trabajar se ejecuta `git pull origin main`.

## Trabajo futuro

- Guardar los datos en MySQL mediante JDBC, con una nueva implementación de `Repositorio`.
- Unificar el estilo visual de los cuatro módulos.
- Agregar penales en eliminatorias de fútbol (el modelo ya lo soporta).
- Permitir guardar y abrir torneos con nombre en básquet y vóley.
- Exportar tablas y llaves a PDF.

## Licencia

Proyecto académico sin fines comerciales.