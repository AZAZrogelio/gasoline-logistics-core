# Sistema de Distribución de Combustible de YPFB: Optimización de Rutas y Análisis de Grafos

Aplicación de escritorio en Java puro (sin librerías externas) para **INF131 / Programación III - UMSA**, orientada a la optimización de rutas sobre la red vial nacional de Bolivia, análisis matemático de grafos, gestión jerárquica de empleados y penalizaciones, operaciones de planta con colas y pilas, e interfaz gráfica con persistencia por serialización.

## Arquitectura del Proyecto (`src/ypfb/`)

- `ypfb.app`
  - `Main`: Punto de entrada con soporte para interfaz gráfica Swing (por defecto), consola interactiva (`--consola`), demostración integrada (`--demo`) y suite de pruebas (`--pruebas`).
- `ypfb.estructuras`
  - Estructuras de datos propias serializables: `Nodo`, `ListaSimple`, `NodoD`, `ListaDoble`, `Pila`, `Cola`, `NodoPrioridad`, `ColaPrioridad`, `VerticeN` y `ArbolJerarquia`.
- `ypfb.grafo`
  - `VerticeG`, `Arista`, `Grafo`, `Mapa`, `ResultadoRuta`, `ResultadoMultidestino` y `ResultadoAnalisisGrafo`.
  - Red vial nacional de Bolivia con 19 vértices (5 plantas YPFB, 9 capitales de departamento y 5 estaciones estratégicas) y 27 carreteras ponderadas por distancia (`km`), tiempo (`h`) y costo (`Bs`).
  - Algoritmos: **Dijkstra** (clásico y con `ColaPrioridad`), **A*** con heurística geográfica, **BFS**, **DFS**, **componentes conexas**, **nodos críticos** (puntos de articulación), **Prim MST**, **Kruskal MST** (con *Union-Find*), **Floyd-Warshall**, **métricas de centralidad** (grado, cercanía e intermediación), **planificación multidestino** (vecino más cercano + Dijkstra), **recálculo automático ante cortes viales** y **generador de escenarios con semilla reproducible**.
- `ypfb.jerarquia` y `ypfb.modelo`
  - Árboles N-arios unilaterales (`ArbolEmpleados`, `ArbolCastigos`) y entidades de dominio (`UsuarioSistema`, `Gerente`, `Supervisor`, `Conductor`, `Castigo`, `ViajeResultado`, `Incidencia`, `Penalizacion`, `Apelacion`, `Evidencia`, `Merito`, `Notificacion`, `RegistroAuditoria`).
  - Entidades de planta: `Cisterna`, `CompartimentoCisterna`, `TurnoPlanta`, `PedidoDespacho` y `OperacionHistorial`.
- `ypfb.servicio`
  - `SistemaYPFB`: Fachada coordinadora del sistema.
  - `Servicios`: Evaluación de viajes, incidencias, escalamiento de castigos por cadena de mando, justificaciones, apelaciones, méritos, notificaciones, auditoría e historial de rutas.
  - `GestorPlanta`: Cola FIFO de turnos de empleados, cola FIFO de cisternas en espera de carga, `ColaPrioridad` de despachos urgentes por bajo stock, pila LIFO de compartimentos por cisterna y pila LIFO de historial con opción de deshacer (`deshacerUltimaOperacion`).
- `ypfb.persistencia`
  - `PersistenciaSistema`: Guardado y carga binaria por serialización nativa (`datos/sistema_ypfb.ser`) con validación de integridad estructural (`validarIntegridad`).
- `ypfb.ui`
  - Interfaz gráfica Swing (`VentanaPrincipal`, `TemaYPFB`, `MapaCanvas`, `PanelMapaGrafo`, `PanelOperacionesUnificado`, `PanelPlantaOperaciones`, `PanelAuditoria` y `ConsolaVisual`).
- `ypfb.pruebas`
  - `PruebasSistemaYPFB`: 18 pruebas unitarias e integradas y tabla comparativa experimental de algoritmos bajo semilla reproducible.

## Compilación y Ejecución

Compilar desde la raíz del proyecto:

```bash
javac -d bin src/ypfb/app/*.java src/ypfb/estructuras/*.java src/ypfb/grafo/*.java src/ypfb/jerarquia/*.java src/ypfb/modelo/*.java src/ypfb/persistencia/*.java src/ypfb/pruebas/*.java src/ypfb/servicio/*.java src/ypfb/ui/*.java
```

Ejecutar según el modo deseado:

```bash
# 1. Interfaz gráfica Swing (por defecto)
java -cp bin ypfb.app.Main

# 2. Pruebas unitarias, integradas y comparativa experimental
java -cp bin ypfb.app.Main --pruebas

# 3. Demostración integrada en consola
java -cp bin ypfb.app.Main --demo

# 4. Menú interactivo en consola
java -cp bin ypfb.app.Main --consola
```
