# ForensicTriage explicado desde cero

Este documento explica **qué hace cada parte del proyecto y cómo funciona**, sin dar nada por sabido. Está pensado para estudiar la defensa.

## 0. Palabras que vamos a usar
- **Algoritmo:** una receta paso a paso para resolver un problema.
- **Estructura de datos:** una forma de guardar datos en memoria (lista, pila, mapa...). Cada una es buena para unas cosas.
- **Clase:** un "molde" en Java. `Evidencia` es el molde de cualquier evidencia; cada evidencia concreta es un *objeto* hecho con ese molde.
- **Paquete:** una carpeta que agrupa clases relacionadas (`modelo`, `estructuras`, `algoritmos`, `ui`, `app`).
- **Operación:** en nuestras métricas, una "unidad de trabajo" del algoritmo (una llamada, una comparación...). Cuantas menos, más rápido es.
- **Complejidad:** cómo crece el trabajo cuando crecen los datos. `O(n)` = crece a la par que los datos; `O(2^n)` = se **duplica** con cada dato nuevo (explota enseguida); `O(log n)` = casi no crece.

## 1. ¿Qué problema resuelve?
Tras un ciberataque, un laboratorio forense tiene muchas **evidencias** (volcados de memoria, logs, discos, correos...). Cada una cuesta unos **minutos de análisis** y aporta un **valor probatorio** (cuánto ayuda a demostrar lo ocurrido). Pero solo hay un **tiempo límite**. La pregunta: *¿qué evidencias analizo para conseguir el máximo valor sin pasarme del tiempo?*

Es el clásico **problema de la mochila 0/1**: tienes una mochila con capacidad limitada (el tiempo), objetos con peso (minutos) y valor, y cada objeto se coge **entero o no se coge** (el "0/1").

Resolvemos el problema de dos formas y las comparamos (es lo que pide la rúbrica):

| | Backtracking (RA2) | Greedy (RA3) |
|---|---|---|
| Idea | Probar todas las combinaciones razonables | Coger siempre lo "más rentable" que quepa |
| Resultado | **Siempre el mejor posible** (exacto) | Bueno, pero **sin garantía** |
| Velocidad | Lenta si hay muchas evidencias (`O(2^n)`) | Muy rápida (`O(n log n)`) |

## 2. Los datos
Un fichero CSV es texto con columnas separadas por `;`:
```
id;nombre;categoria;tiempoMin;valorProbatorio
EV-01;Volcado de memoria RAM;VOLATIL;10;60
```
- `datos/caso_pequeno.csv`: 6 evidencias, para ver las trazas paso a paso.
- `datos/caso_grande.csv`: 24 evidencias, para ver la diferencia de velocidad.
Los datos son inventados (no hay información personal real, como exige el enunciado).

## 3. Qué hace cada archivo

### Paquete `modelo` (los "datos")
- **`Evidencia.java`**: una evidencia (id, nombre, categoría, minutos, valor). Tiene `getRatioHeuristico()` = valor ÷ minutos, es decir, *cuánto valor da cada minuto invertido*. Es la "pista" que usa Greedy.
- **`ResultadoTriaje.java`**: el resultado de ejecutar un algoritmo: qué evidencias eligió, valor total, minutos usados, nº de operaciones y tiempo de ejecución. Sirve para comparar.

### Paquete `estructuras` (guardar datos)
- **`GestorEvidencias.java`**: guarda las evidencias usando tres estructuras:
  - **`ArrayList`** (lista): la lista principal, en orden. Sirve para recorrerla y acceder por posición.
  - **`HashMap`** (mapa): agrupa las evidencias por categoría. Dada una categoría (la *clave*) te da su lista al instante, sin recorrer todo.
  - **`ArrayDeque` usada como pila**: la **cadena de custodia**. Una *pila* es como una pila de platos: el último que pones es el primero que quitas (**LIFO**: *Last In, First Out*). Cada acción (cargar, añadir, modificar...) se apunta con `push` y se retira con `pop`.
  - También lee el CSV y descarta las líneas mal formadas sin romperse.

### Paquete `algoritmos` (la parte importante)
- **`TriajeBacktracking.java`** (exacto). *Backtracking* = "vuelta atrás". Para cada evidencia se prueban dos ramas: **incluirla** o **descartarla**. Se va explorando como un árbol; cuando una rama no puede llevar a nada mejor, se **corta (poda)** y se vuelve atrás para probar otra. Dos podas:
  1. *Por capacidad*: si añadir la evidencia supera el límite, esa rama no existe.
  2. *Por cota*: si ni cogiendo **todo** lo que queda se superaría el mejor valor ya encontrado, no merece la pena seguir.
  Se escribe con **recursión** (una función que se llama a sí misma para la siguiente evidencia). Al volver, deshace la decisión (`actual[i] = false`): eso es el *backtrack*.
- **`TriajeGreedy.java`** (heurística). *Greedy* = "voraz/avaricioso". Ordena las evidencias por ratio (valor/minuto) de mayor a menor y va cogiendo cada una **si cabe**. Nunca se arrepiente de una decisión. Es rapidísimo, pero puede equivocarse: coger lo más rentable ahora puede dejar sin hueco para una combinación mejor.
- **`BuscadorEvidencias.java`** (búsqueda binaria). Para encontrar una evidencia por ID: ordena la lista, mira la casilla **del medio**, y según si el ID buscado es menor o mayor, **descarta la mitad** de la lista. Repite con la mitad que queda. Con 1.000 evidencias necesita como mucho ~10 pasos (`O(log n)`), mientras que mirar una a una necesitaría hasta 1.000.

### Paquete `app`
- **`VentanaPrincipal.java`**: abre la ventana con la interfaz gráfica. **Es la clase que se ejecuta.**
- **`Main.java`**: versión de **consola** (menú de texto + demo automática con casos límite). Útil para enseñar los algoritmos sin interfaz.

### Paquete `ui` (la interfaz gráfica, con Swing)
*Swing* es la librería de Java para hacer ventanas. Todo el aspecto (colores, botones redondeados, gráficos, animaciones) está dibujado con código propio.
- **`Modelo.java`**: el "cerebro". Guarda las evidencias, el límite y los resultados, y es el único que llama a los algoritmos. Cuando algo cambia avisa a las pantallas (`avisar()`) y estas se redibujan.
- **`PanelRaiz.java`**: monta la ventana: menú lateral, cabecera con botones y la pantalla activa.
- **Pantallas**: `VistaEvidencias` (tabla), `VistaComparativa` (resultados y gráficos), `VistaTraza` (decisiones paso a paso), `VistaBusqueda` + `VisorBusqueda` (dibuja la búsqueda binaria), `VistaCustodia` (la pila).
- **Piezas visuales**: `Tema` (colores y fuentes), `BotonRedondo`, `Tarjeta`, `CampoTexto`, `CampoNumero`, `Dialogos`, `Banner`, `Kpi`, `GraficoBarras`, `LineaTiempo`, `Iconos`, `Animacion`, `PanelScroll`.

## 4. Cómo se ejecuta una comparación (el flujo completo)
1. Pulsas «Ejemplo pequeño»: `PanelRaiz` pide a `Modelo.cargar(...)` que lea el CSV con `GestorEvidencias`.
2. `Modelo` avisa y `VistaEvidencias` pinta la tabla.
3. Pulsas «Comparar ambos»: `Modelo.comparar()` llama a `TriajeBacktracking.resolver(...)` y a `TriajeGreedy.resolver(...)`. Cada uno devuelve un `ResultadoTriaje`.
4. `Modelo` avisa otra vez y `VistaComparativa` dibuja tarjetas, línea de tiempo y gráficos con esos resultados.

> Las trazas se obtienen **capturando lo que los algoritmos escriben por consola** (`println`) y mostrándolo en la pantalla "Traza". Así el mismo código sirve para consola e interfaz.
> El tiempo mostrado es el **mejor de 5 repeticiones**, para no contar el "calentamiento" inicial de Java.

## 5. Ejemplo resuelto a mano (caso pequeño, límite 50 min)
| ID | Min | Valor | Ratio |
|---|---|---|---|
| EV-01 | 10 | 60 | 6,0 |
| EV-02 | 20 | 100 | 5,0 |
| EV-03 | 30 | 120 | 4,0 |
| EV-04 | 15 | 45 | 3,0 |
| EV-05 | 25 | 70 | 2,8 |
| EV-06 | 12 | 30 | 2,5 |

**Greedy** (por ratio): coge EV-01 (10 min) → EV-02 (30 min) → EV-03 no cabe (60 > 50) → EV-04 (45 min) → EV-05 y EV-06 no caben. **Valor 205.**
**Backtracking** prueba combinaciones y encuentra EV-02 + EV-03 = 50 min → **valor 220** (el óptimo). Greedy se equivocó al coger EV-01 al principio, porque eso le quitó el hueco para EV-03.

**Búsqueda binaria de EV-06** (lista ordenada EV-01..EV-06): medio = EV-03 → EV-06 es mayor, nos quedamos con la mitad derecha; medio = EV-05 → mayor; medio = EV-06 → ¡encontrada en 3 comparaciones!

## 6. Resultados que se obtienen
| Caso | Backtracking | Greedy | Operaciones BT / Greedy |
|---|---|---|---|
| Pequeño (6 evid., 50 min) | 220 | 205 | 31 / 11 |
| Grande (24 evid., 145 min) | 710 | 693 | 802.874 / 103 |

**Conclusión para la defensa:** Backtracking siempre acierta pero su coste se dispara al crecer los datos; Greedy es miles de veces más rápido y casi siempre se queda muy cerca, pero no garantiza el mejor resultado. Elegir uno u otro depende de si prima la exactitud o la rapidez.

## 7. Preguntas típicas de la defensa
- **¿Por qué Backtracking es `O(2^n)`?** Porque por cada evidencia hay 2 opciones (incluir / descartar), así que hay 2·2·2... = 2ⁿ combinaciones en el peor caso. Las podas reducen mucho el trabajo real, pero no cambian el peor caso.
- **¿Por qué Greedy puede fallar?** Porque decide con información local (el ratio) y no puede deshacer.
- **¿Para qué la pila?** Para llevar el historial de acciones: lo último hecho es lo primero que se puede retirar (LIFO).
- **¿Por qué el `HashMap`?** Para agrupar por categoría y consultar una categoría directamente, sin recorrer toda la lista.
- **¿Qué es la poda?** Cortar una rama del árbol de decisiones cuando ya se sabe que no puede mejorar la mejor solución.
- **¿Por qué la búsqueda binaria necesita la lista ordenada?** Porque su truco es descartar la mitad según si el valor buscado es menor o mayor que el del medio.
