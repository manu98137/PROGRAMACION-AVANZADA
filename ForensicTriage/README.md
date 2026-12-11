# ForensicTriage — Priorizador forense de evidencias digitales

Proyecto de Programación Avanzada. Aplicación en Java con **interfaz gráfica (Swing)** y versión de consola que decide **qué evidencias analizar** cuando el tiempo es limitado, y compara un algoritmo **exacto (RA2)** con una **heurística (RA3)**.

## 1. Definición del problema
- **Problema:** tras un incidente, un laboratorio forense recopila evidencias (RAM, logs, discos, correos, USB…). Cada una tiene un *tiempo de análisis* y un *valor probatorio*. Hay un tiempo límite: hay que elegir qué analizar para maximizar el valor probatorio (problema de la mochila 0/1).
- **Usuarios:** peritos forenses, analistas CSIRT/SOC y estudiantes de ciberseguridad.
- **Datos de entrada:** CSV con `id;nombre;categoria;tiempoMin;valorProbatorio` (o introducidos/modificados por consola) + el límite de tiempo.
- **Resultado:** evidencias seleccionadas, valor total, tiempo usado y comparativa de rendimiento (operaciones y ms) entre ambos algoritmos.
- **Restricciones:** cada evidencia se analiza entera o se descarta; la suma de tiempos no puede superar el límite; datos 100 % simulados (sin información personal real).
- **Mejora con algoritmos avanzados:** Backtracking (óptimo garantizado, O(2^n)) frente a Greedy por ratio valor/tiempo (muy rápido, sin garantía de óptimo) y Búsqueda Binaria por ID.

## 2. Estructura
```
ForensicTriage/
├── datos/
│   ├── caso_pequeno.csv   (6 evidencias, para trazas paso a paso)
│   └── caso_grande.csv    (24 evidencias, para comparar tiempos)
├── src/
│   ├── modelo/        Evidencia, ResultadoTriaje
│   ├── estructuras/   GestorEvidencias (ArrayList, HashMap por categoría, ArrayDeque como pila)
│   ├── algoritmos/    TriajeBacktracking (RA2), TriajeGreedy (RA3), BuscadorEvidencias (búsqueda binaria)
│   ├── ui/            Interfaz gráfica propia en Swing (Modelo, PanelRaiz, Vista*, Tema, componentes...)
│   └── app/           VentanaPrincipal (ARRANQUE de la GUI), Main (versión consola)
├── README.md
├── EXPLICACION.md   (qué hace cada parte, explicado desde cero + preguntas de defensa)
└── REGISTRO_PROMPTS.md
```

## 3. Cómo ejecutarlo
**IntelliJ:** abrir la carpeta, marcar `src` como *Sources Root* y ejecutar `app.VentanaPrincipal` con el *Working directory* en la raíz del proyecto (para que encuentre `datos/`).

**Terminal** (desde la raíz, Java 17 o superior):
```
javac -d out src/modelo/*.java src/estructuras/*.java src/algoritmos/*.java src/ui/*.java src/app/*.java
java -cp out app.VentanaPrincipal      (interfaz gráfica)
java -cp out app.Main                  (versión consola; opción 14 = demo automática)
```

**Uso de la interfaz:** 1) pulsar «Ejemplo pequeño» o «Ejemplo grande» (o «Abrir CSV…»), 2) ajustar el límite de tiempo, 3) pulsar «Comparar ambos». Menú lateral: *Evidencias* (tabla editable), *Comparativa* (tarjetas, línea de tiempo y gráficos animados), *Traza paso a paso*, *Búsqueda binaria* (dibujada paso a paso) y *Cadena de custodia* (pila).

## 4. Estructuras de datos y algoritmos
| Elemento | Dónde | Para qué | Complejidad |
|---|---|---|---|
| `ArrayList` | GestorEvidencias | lista principal de evidencias | acceso O(1), búsqueda lineal O(n) |
| `HashMap<String, List>` | GestorEvidencias | agrupar por categoría | O(1) por clave |
| `ArrayDeque` como pila | GestorEvidencias | cadena de custodia / historial (LIFO, `push`/`pop`) | O(1) |
| Backtracking | TriajeBacktracking | solución exacta, con poda por capacidad y por cota de valor | O(2^n) peor caso |
| Greedy | TriajeGreedy | ordenar por ratio valor/tiempo y coger si cabe | O(n log n) |
| Búsqueda binaria | BuscadorEvidencias | localizar evidencia por ID en lista ordenada | O(log n) |

## 5. Resultados de las pruebas
| Caso | Límite | Backtracking | Greedy | Operaciones BT / Greedy |
|---|---|---|---|---|
| caso_pequeno (n=6) | 50 min | **220** (EV-02 + EV-03) | 205 (EV-01 + EV-02 + EV-04) | 31 / 11 |
| caso_grande (n=24) | 145 min | **710** | 693 | ~802 874 / 103 |

Greedy es muchísimo más rápido, pero en estos casos pierde valor porque decide por ratio y no puede "deshacer" decisiones. Los milisegundos varían según el equipo; la interfaz muestra el mejor de 5 ejecuciones para no contar el calentamiento de la JVM. Las operaciones son siempre las mismas.

## 6. Casos límite cubiertos
Límite 0, límite enorme, lista vacía, CSV inexistente o con líneas mal formadas, ID duplicado, ID inexistente en la búsqueda, pila de custodia vacía, valores no numéricos por consola.
