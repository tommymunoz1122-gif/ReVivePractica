# ReVive Alimentos

Aplicación de consola en Java que simula la gestión de excedentes de alimentos. Esta implementación sigue los requisitos RF-01 a RF-20 del **Entregable 2**. El reloj de demostración comienza el 15/10/2026 a las 16:00. Los registros se mantienen en memoria durante la ejecución.

Para ejecutar en IntelliJ IDEA, abre esta carpeta como proyecto, selecciona un JDK 17 o posterior y ejecuta **MenuPrincipal**. También puedes ejecutar **PruebaRequerimientos** y **PruebaFlujo** desde el selector junto al botón verde.

| Módulo | Requisitos | Dónde probarlos en la consola |
| --- | --- | --- |
| Donantes, zonas y ofertas | RF-01 a RF-04 | **9** administra donantes y zonas. **10** permite registrar, listar, seleccionar, editar y cancelar ofertas. **6** adelanta el reloj y aplica vencimientos. |
| Evaluación y prioridad | RF-05 a RF-08 | **11** administra responsables, evalúa con cédula y muestra prioridad y asignabilidad. |
| Receptores y asignaciones | RF-09 a RF-12 | **12** administra receptores, categorías y franjas. **3** muestra el ranking y permite proponer, confirmar, rechazar o cancelar. |
| Logística | RF-13 a RF-16 | **13** programa y registra retiros, registra entregas, administra incidentes y calcula mermas al cierre. |
| Parámetros, indicadores y trazabilidad | RF-17 a RF-20 | **14** administra parámetros y catálogos, muestra el historial de cambios, calcula indicadores y consulta incidentes y trazabilidad. |

## Registrar tus propios datos

- **1** pide el nombre del alimento, donante, categoría, unidad, cantidad, plazo de retiro y vida útil restante declarada. El plazo de retiro no puede superar la caducidad.
- **7** muestra la oferta seleccionada con su fecha y tiempo restante de retiro y de caducidad. **10 → 2** muestra las ofertas registradas.
- **15** permite registrar y seleccionar un usuario para identificar sus acciones en la bitácora. Son perfiles de la sesión de consola, sin contraseña.
- **16** suma lo registrado, comprometido, recogido y entregado entre todas las ofertas. Los totales se muestran por unidad para evitar mezclar kilos con litros o unidades.

## Demostración rápida

Ingresa cada número o letra por separado y presiona Enter. Las opciones **17**, **2** y **4** usan los datos de demostración precargados.

1. **17 → 20 → 60** registra 20 kg de pan con 60 minutos de plazo.
2. **2 → S → S** evalúa el empaque y la etiqueta. La prioridad queda en Crítica.
3. **3 → 1 → 1 → 20** propone asignar los 20 kg a Comedor Centro. **3 → 2** confirma.
4. **4 → 1** programa el retiro. **4 → 2 → 19** registra lo recogido. **4 → 3 → 18** registra lo entregado.
5. **4 → 5** comprueba que el incidente bloquea el cierre. **4 → 4** permite escribir una resolución. **4 → 5** cierra con diferencia.
6. **5 → 1** muestra 90 % de aprovechamiento. **14 → 10** muestra la bitácora.

La opción **8** reinicia la simulación. El donante, los receptores y los responsables precargados son ficticios. Los menús permiten registrar tus propios datos para las pruebas.

## Pruebas en terminal

```sh
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out interfaz.PruebaFlujo
java -cp out interfaz.PruebaRequerimientos
java -cp out interfaz.MenuPrincipal
```

`PruebaFlujo` comprueba el recorrido de demostración. `PruebaRequerimientos` asigna al menos un caso a cada requisito del Entregable 2 e incluye bloqueos por datos inválidos y operaciones fuera de orden.
