# ReVive Alimentos — práctica para la defensa

Reconstrucción didáctica basada en el informe PDF Entregable 2. NO es el código original del grupo ni una implementación completa de RF-01 a RF-20. No sustituir el proyecto entregado sin revisar diferencias.

## IntelliJ IDEA
1. Descomprimir el ZIP y abrir la carpeta ReVivePractica (File > Open).
2. Seleccionar JDK 17 o superior en File > Project Structure > Project.
3. Si src no aparece azul, clic derecho en src > Mark Directory as > Sources Root.
4. Abrir src/interfaz/MenuPrincipal.java y pulsar el triángulo verde junto a main.
5. Para pruebas automáticas, ejecutar src/interfaz/PruebaFlujo.java.

## Terminal Mac/Linux (desde la carpeta del proyecto)
```sh
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out interfaz.MenuPrincipal
java -cp out interfaz.PruebaFlujo
```

## Demostración manual
1. M1: opción 1, 20 kg y 60 minutos.
2. M2: opción 2, S, S. Resultado Evaluada, prioridad Critica.
3. M3: opción 3, subopción 1, receptor 1, 20 kg. Luego opción 3, subopción 2. Confirmada.
4. M4: opción 4, subopción 1; opción 4, subopción 2, 19 kg; opción 4, subopción 3, 18 kg. Merma 10%, incidente abierto.
5. M4: opción 4, subopción 5. Debe mostrar error. Opción 4, subopción 4, escribir resolución. Opción 4, subopción 5: Cerrada con diferencia.
6. M5: opción 5, subopción 1: 90%. Opción 5, subopción 2: historial. Opción 7: estado de la oferta.
7. Prueba extra: reiniciar con opción 8, crear y evaluar una oferta, proponer sin confirmar, adelantar reloj 30 minutos y consultar estado: saldo liberado.

## Alcance y diferencias frente al PDF
- Una oferta de pan por ejecución, donante y tres receptores precargados; todas las cantidades en kg. No administra catálogos, zonas dinámicas, responsables ni CRUD completos; RUC de ejemplo solo valida formato.
- Reloj simulado en minutos, horarios de un solo día, prioridad con 4 horas incluida en Alta. Sin persistencia.
- Propuesta/confirmación/expiración, filtrado y puntaje básico. No se incluye historial por fechas, desempate semanal, rechazo/cancelación manual, gestión de múltiples franjas ni todos los estados de negocio.
- Logística simplificada dentro de Asignacion: no hay clases separadas Retiro, Entrega e Incidente, responsables ni validación de solapamiento. No gestiona todos los tipos de incidentes.
- M5: tolerancia configurable, aprovechamiento de una oferta, alerta y bitácora textual. No incluye todos los parámetros, tasas, reportes por zona/período, historial de parámetros ni observación de receptores.
- Los menús están juntos en MenuPrincipal para facilitar el estudio. La estructura completa de 38 clases descrita en el PDF no se reproduce.
- Compilado con JDK 21, objetivo Java 17. Se ejecutaron 21 comprobaciones automáticas y el flujo de consola; ver pruebas.txt y demostracion.txt. No son pruebas exhaustivas ni certifican el código original.
