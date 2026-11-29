# ReVive Alimentos

Aplicación de consola en Java para gestionar donaciones de excedentes de alimentos. Esta implementación sigue los requisitos RF-01 a RF-20 del **Entregable 2**. El reloj de la aplicación comienza el 15/10/2026 a las 16:00. Los registros se mantienen en memoria durante la ejecución.

Para ejecutar en IntelliJ IDEA, abre esta carpeta como proyecto, selecciona un JDK 17 o posterior y ejecuta **MenuPrincipal**. También puedes ejecutar **PruebaRequerimientos** y **PruebaFlujo** desde el selector junto al botón verde.

| Módulo | Requisitos | Opciones |
| --- | --- | --- |
| Donantes, zonas y ofertas | RF-01 a RF-04 | **1–3** donantes y zonas. **4** ofertas. **5–6** estado y vencimientos. |
| Evaluación y prioridad | RF-05 a RF-08 | **7** responsables, evaluación con cédula, prioridad y asignabilidad. |
| Receptores y asignaciones | RF-09 a RF-12 | **8** receptores. **9** ranking, propuesta, confirmación, rechazo y cancelación. |
| Logística | RF-13 a RF-16 | **10** retiros, entregas, incidentes y mermas al cierre. |
| Parámetros, indicadores y trazabilidad | RF-17 a RF-20 | **11** parámetros, reportes y bitácora. **12** aprovechamiento por oferta. **13** totales por unidad. |

## Primera operación

1. En **1**, registra un donante. Queda seleccionado para la siguiente oferta. Si su zona aún no existe, créala en **3 → 1**.
2. En **4 → 1**, registra una oferta. Usa **4 → 6** para registrar varios alimentos con cantidades y caducidades independientes. Enter en el campo RUC usa al donante seleccionado. La única organización precargada es el donante ficticio **Panadería San Miguel**.
3. En **7 → 1**, registra al evaluador. En **7 → 4**, elige una oferta por número y evalúala usando su cédula.
4. En **8**, registra un receptor. En **9**, consulta el ranking y confirma la asignación.
5. En **7 → 1**, registra a los responsables de retiro y entrega. En **10**, registra las operaciones.
6. Usa **5** para consultar estado y caducidad, y **13** para ver los totales. En **14** puedes crear y seleccionar perfiles de consola para identificar al operador en la bitácora.

## Pruebas en terminal

```sh
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out interfaz.PruebaFlujo
java -cp out interfaz.PruebaRequerimientos
java -cp out interfaz.MenuPrincipal
```

`PruebaFlujo` comprueba el recorrido de demostración. `PruebaRequerimientos` asigna al menos un caso a cada requisito del Entregable 2 e incluye bloqueos por datos inválidos y operaciones fuera de orden.
