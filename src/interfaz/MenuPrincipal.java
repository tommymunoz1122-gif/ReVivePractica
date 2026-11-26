package interfaz;
import modelo.*;
import negocio.*;
import java.util.Scanner;
import java.util.List;

public class MenuPrincipal {
    private static final Scanner sc = new Scanner(System.in);
    private static SistemaReVive sistema = new SistemaReVive();
    private static Asignacion actual;
    public static void main(String[] args) {
        System.out.println("REVIVE ALIMENTOS - VERSION DE PRACTICA");
        while (true) {
            System.out.println("\n1. M1 Registrar oferta | 2. M2 Evaluar | 3. M3 Asignar | 4. M4 Logistica | 5. M5 Indicadores | 6. Adelantar reloj | 7. Estado | 8. Reiniciar | 9. Donantes y zonas | 10. Gestionar ofertas | 11. Responsables y evaluación | 12. Receptores | 13. Operaciones de logística | 14. Parámetros y reportes | 0. Salir");
            try {
                int op = entero("Opcion: ");
                if (op == 0) break;
                switch (op) {
                    case 1:
                        sistema.registrar(numero("Kilos de pan: "), entero("Minutos hasta limite de retiro (30-240): "));
                        actual = null;
                        System.out.println("Oferta registrada. Número: " + oferta().getNumero());
                        break;
                    case 2:
                        Oferta seleccionada = oferta();
                        var evaluador = sistema.responsables.verificar("1710034065", GestorResponsables.Funcion.EVALUADOR);
                        boolean empaque = si("Empaque integro?");
                        boolean etiqueta = si("Etiqueta correcta?");
                        boolean temperatura = !sistema.evaluacion.esPerecible(seleccionada) || si("Temperatura adecuada?");
                        sistema.evaluacion.evaluar(seleccionada, evaluador, empaque, etiqueta, temperatura, sistema.getAhora());
                        System.out.println("Estado: " + seleccionada.getEstado()
                                + " | Prioridad: " + sistema.evaluacion.prioridad(seleccionada, sistema.getAhora()));
                        break;
                    case 3: asignar(); break;
                    case 4: logistica(); break;
                    case 5: indicadores(); break;
                    case 6: sistema.avanzar(entero("Minutos a adelantar: ")); System.out.println("Reloj actualizado"); break;
                    case 7: estado(); break;
                    case 8: sistema = new SistemaReVive(); actual = null; System.out.println("Reiniciado"); break;
                    case 9: donantesYZonas(); break;
                    case 10: gestionarOfertas(); break;
                    case 11: gestionarEvaluacion(); break;
                    case 12: gestionarReceptores(); break;
                    case 13: gestionarLogistica(); break;
                    case 14: parametrosYReportes(); break;
                    default: System.out.println("Opcion invalida");
                }
            } catch (ReglaNegocioException | IllegalArgumentException e) { System.out.println("ERROR: " + e.getMessage()); }
        }
    }
    private static Oferta oferta() throws ReglaNegocioException { if (sistema.getOferta()==null) throw new ReglaNegocioException("Registre una oferta primero"); return sistema.getOferta(); }
    private static Asignacion actual() throws ReglaNegocioException { if (actual==null) throw new ReglaNegocioException("Seleccione una asignacion primero"); return actual; }
    private static String leer(String texto) { System.out.print(texto); return sc.nextLine().trim(); }
    private static int entero(String texto) { return Integer.parseInt(leer(texto)); }
    private static double numero(String texto) { return Double.parseDouble(leer(texto)); }
    private static boolean si(String texto) { String s=leer(texto+" (S/N): "); if (!s.equalsIgnoreCase("S") && !s.equalsIgnoreCase("N")) throw new IllegalArgumentException("Use S o N"); return s.equalsIgnoreCase("S"); }
    private static void parametrosYReportes() throws ReglaNegocioException {
        System.out.println("1. Ver catálogos y parámetros | 2. Agregar categoría o unidad | 3. Cambiar umbrales");
        System.out.println("4. Cambiar pesos | 5. Cambiar tolerancia | 6. Cambiar expiración | 7. Historial");
        System.out.println("8. Indicadores por período | 9. Informe de incidentes | 10. Trazabilidad");
        var parametros = sistema.parametros;
        switch (entero("Opción: ")) {
            case 1 -> {
                System.out.println("Categorías: " + parametros.listar(GestorParametros.Catalogo.CATEGORIA));
                System.out.println("Unidades: " + parametros.listar(GestorParametros.Catalogo.UNIDAD));
                System.out.println(parametros.getUmbrales() + " | " + parametros.getPesos());
                System.out.println("Tolerancia: " + parametros.getTolerancia() + "% | Expiración: " + parametros.getExpiracion() + " min");
            }
            case 2 -> {
                int catalogo = entero("1. Categoría | 2. Unidad: ");
                if (catalogo < 1 || catalogo > 2) throw new ReglaNegocioException("Catálogo inválido");
                parametros.agregar(GestorParametros.Catalogo.values()[catalogo - 1], leer("Nombre: "));
                System.out.println("Elemento registrado");
            }
            case 3 -> parametros.cambiarUmbrales(entero("Límite crítica (min): "), entero("Límite alta (min): "), entero("Límite media (min): "));
            case 4 -> parametros.cambiarPesos(entero("Zona: "), entero("Capacidad: "), entero("Horario: "), entero("Historial: "));
            case 5 -> parametros.cambiarTolerancia(numero("Tolerancia (%): "));
            case 6 -> sistema.cambiarExpiracion(entero("Expiración (min): "));
            case 7 -> parametros.historial().forEach(System.out::println);
            case 8 -> {
                int desde = leerFecha("Fecha inicial (dd/MM/aaaa): ");
                int hasta = leerFecha("Fecha final (dd/MM/aaaa): ");
                var reporte = sistema.indicadores.reporte(sistema.listarOfertas(), desde, hasta + 1439,
                        leer("Zona (Enter para todas): "));
                System.out.printf("Ofrecidos aptos: %.2f kg | Entregados: %.2f kg%n",
                        reporte.ofrecidosAptos(), reporte.entregados());
                System.out.println("Aprovechamiento: " + indicador(reporte.aprovechamiento(), "%")
                        + " | Vencimiento: " + indicador(reporte.tasaVencimiento(), "%")
                        + " | Tiempo promedio: " + indicador(reporte.minutosPromedio(), " min"));
                if (sistema.indicadores.alerta(reporte.aprovechamiento())) System.out.println("ALERTA: menor a 70%");
            }
            case 9 -> {
                var informe = sistema.indicadores.informeIncidentes(sistema.listarOfertas());
                if (informe.isEmpty()) System.out.println("No hay incidentes registrados");
                informe.forEach((grupo, datos) -> System.out.printf("%s | frecuencia %d | %.1f%% | promedio %s%n",
                        grupo, datos.frecuencia(), datos.porcentaje(), indicador(datos.minutosPromedioResolucion(), " min")));
                for (Receptor r : sistema.getReceptores()) {
                    if (r.incidentesRecientes(sistema.getAhora()) >= 3) {
                        System.out.println(r.getNombre() + " | En observación");
                    }
                }
            }
            case 10 -> oferta().getHistorial().forEach(System.out::println);
            default -> throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static String indicador(double valor, String unidad) {
        return Double.isNaN(valor) ? "No aplica" : String.format("%.1f%s", valor, unidad);
    }

    private static int leerFecha(String mensaje) throws ReglaNegocioException {
        try {
            var formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            var fecha = java.time.LocalDate.parse(leer(mensaje), formato);
            return Math.toIntExact(java.time.temporal.ChronoUnit.MINUTES.between(Oferta.fecha(0), fecha.atStartOfDay()));
        } catch (java.time.DateTimeException | ArithmeticException error) {
            throw new ReglaNegocioException("Fecha inválida");
        }
    }

    private static void gestionarLogistica() throws ReglaNegocioException {
        Oferta oferta = oferta();
        Asignacion asignacion = actual();
        int ahora = sistema.getAhora();
        System.out.println("1. Programar retiro | 2. Registrar retiro | 3. Registrar entrega");
        System.out.println("4. Abrir incidente | 5. Listar incidentes | 6. Resolver incidente | 7. Cerrar y ver mermas");
        switch (entero("Opción: ")) {
            case 1 -> {
                var responsable = sistema.responsables.verificar(leer("Cédula para el retiro: "), GestorResponsables.Funcion.RETIRO);
                int demora = entero("Minutos desde ahora para el retiro: ");
                sistema.logistica.programar(oferta, asignacion, ahora + demora, ahora, responsable.cedula());
                System.out.println("Retiro programado");
            }
            case 2 -> {
                sistema.logistica.retirar(oferta, asignacion, numero("Cantidad recogida: "), ahora);
                System.out.println("Retiro completado");
            }
            case 3 -> {
                var responsable = sistema.responsables.verificar(leer("Cédula para la entrega: "), GestorResponsables.Funcion.ENTREGA);
                boolean acepta = si("¿El receptor aceptó la entrega?");
                double cantidad = acepta ? numero("Cantidad entregada: ") : 0;
                String rechazo = acepta ? "" : leer("Motivo del rechazo: ");
                if (!acepta && rechazo.isBlank()) throw new ReglaNegocioException("Motivo obligatorio");
                sistema.logistica.entregar(oferta, asignacion, cantidad, rechazo, responsable.cedula(),
                        ahora, sistema.parametros.getTolerancia());
                System.out.println("Estado: " + asignacion.getEstadoEntrega());
            }
            case 4 -> {
                Incidente.Tipo[] tipos = Incidente.Tipo.values();
                for (int i = 0; i < tipos.length; i++) System.out.println((i + 1) + ". " + tipos[i]);
                int tipo = entero("Tipo: ");
                if (tipo < 1 || tipo > tipos.length) throw new ReglaNegocioException("Tipo inválido");
                sistema.logistica.registrarIncidente(oferta, asignacion, tipos[tipo - 1], leer("Descripción: "), ahora);
                System.out.println("Incidente abierto");
            }
            case 5 -> {
                List<Incidente> incidentes = asignacion.getIncidentes();
                for (int i = 0; i < incidentes.size(); i++) {
                    Incidente incidente = incidentes.get(i);
                    System.out.printf("#%d | %s | %s | %s%n", i + 1, incidente.tipo(),
                            incidente.abierto() ? "Abierto" : "Cerrado", incidente.descripcion());
                }
            }
            case 6 -> {
                sistema.logistica.resolver(oferta, asignacion, entero("Número del incidente: "), leer("Resolución: "), ahora);
                System.out.println("Incidente cerrado");
            }
            case 7 -> {
                sistema.logistica.cerrar(oferta, asignacion, ahora, sistema.parametros.getTolerancia());
                double retiro = sistema.logistica.mermaRetiro(asignacion);
                double entrega = sistema.logistica.mermaEntrega(asignacion);
                System.out.printf("%s | merma de retiro %.2f (%.2f%%) | merma de entrega %.2f (%.2f%%) | merma total %.2f%%%n",
                        asignacion.getEstado(), retiro, retiro * 100 / asignacion.getCantidad(),
                        entrega, entrega * 100 / asignacion.getCantidad(), sistema.logistica.porcentajeMerma(asignacion));
            }
            default -> throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static void gestionarReceptores() throws ReglaNegocioException {
        int accion = entero("1. Registrar | 2. Listar | 3. Editar | 4. Activar o desactivar: ");
        if (accion == 2) {
            List<Receptor> lista = sistema.getReceptores();
            for (int i = 0; i < lista.size(); i++) {
                Receptor r = lista.get(i);
                System.out.printf("#%d | %s | %s | %s | capacidad %.2f kg | %s | %s | %s%n",
                        i + 1, r.getNombre(), r.getContacto(), r.getZona(), r.getCapacidad(),
                        r.getFranjas(), r.getCategorias(), r.isActivo() ? "Activo" : "Inactivo");
            }
        } else if (accion == 4) {
            Receptor receptor = sistema.receptores.consultar(entero("Número de receptor: "));
            receptor.activar(si("¿Activo?"));
        } else if (accion == 1 || accion == 3) {
            int id = accion == 3 ? entero("Número de receptor: ") : 0;
            String nombre = leer("Nombre: ");
            String contacto = leer("Contacto: ");
            String zona = leer("Zona: ");
            double capacidad = numero("Capacidad diaria en kg: ");
            var categorias = new java.util.LinkedHashSet<>(List.of(leer("Categorías separadas por coma: ").split(",", -1)));
            int total = entero("Número de franjas: ");
            if (total <= 0 || total > 1440) throw new ReglaNegocioException("Número de franjas inválido");
            var franjas = new java.util.ArrayList<Receptor.Franja>();
            for (int i = 0; i < total; i++) {
                franjas.add(new Receptor.Franja(leerHora("Inicio (HH:mm): "), leerHora("Fin (HH:mm): ")));
            }
            if (accion == 1) {
                System.out.println("Receptor registrado. Número: "
                        + sistema.receptores.registrar(nombre, contacto, zona, capacidad, categorias, franjas));
            } else {
                sistema.receptores.actualizar(id, nombre, contacto, zona, capacidad, categorias, franjas);
                System.out.println("Receptor actualizado");
            }
        } else {
            throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static int leerHora(String pregunta) throws ReglaNegocioException {
        String hora = leer(pregunta);
        if (hora.equals("24:00")) return 1440;
        if (!hora.matches("(?:[01][0-9]|2[0-3]):[0-5][0-9]")) {
            throw new ReglaNegocioException("Hora inválida");
        }
        return Integer.parseInt(hora.substring(0, 2)) * 60 + Integer.parseInt(hora.substring(3));
    }

    private static void gestionarEvaluacion() throws ReglaNegocioException {
        System.out.println("1. Registrar responsable | 2. Actualizar responsable | 3. Listar responsables");
        System.out.println("4. Evaluar con responsable | 5. Ofertas por prioridad | 6. Consultar asignabilidad");
        int op = entero("Opción: ");
        switch (op) {
            case 1, 2 -> {
                String cedula = leer("Cédula: ");
                String nombre = leer("Nombre: ");
                int funcion = entero("1. Evaluador | 2. Retiro | 3. Entrega: ");
                if (funcion < 1 || funcion > 3) throw new ReglaNegocioException("Función inválida");
                sistema.responsables.guardar(cedula, nombre, GestorResponsables.Funcion.values()[funcion - 1],
                        si("¿Disponible?"), op == 2);
                System.out.println("Responsable guardado");
            }
            case 3 -> sistema.responsables.listar().forEach(System.out::println);
            case 4 -> {
                Oferta oferta = oferta();
                var evaluador = sistema.responsables.verificar(leer("Cédula del evaluador: "),
                        GestorResponsables.Funcion.EVALUADOR);
                boolean empaque = si("¿Empaque íntegro?");
                boolean etiqueta = si("¿Etiqueta con caducidad?");
                boolean temperatura = !sistema.evaluacion.esPerecible(oferta) || si("¿Temperatura adecuada?");
                sistema.evaluacion.evaluar(oferta, evaluador, empaque, etiqueta, temperatura, sistema.getAhora());
                System.out.println("Estado: " + oferta.getEstado());
            }
            case 5 -> {
                int ahora = sistema.getAhora();
                for (Oferta o : sistema.evaluacion.ordenadas(sistema.listarOfertas(), ahora)) {
                    System.out.printf("#%d | %s | %d minutos restantes%n", o.getNumero(),
                            sistema.evaluacion.prioridad(o, ahora), o.getLimite() - ahora);
                }
            }
            case 6 -> {
                Oferta oferta = oferta();
                if (sistema.evaluacion.asignable(oferta, sistema.getAhora())) {
                    System.out.println("Oferta asignable");
                } else if (sistema.getAhora() >= oferta.getLimite()) {
                    System.out.println("Tiempo de retiro agotado");
                } else if (oferta.getEstado().equals(Oferta.REGISTRADA)) {
                    System.out.println("Oferta sin evaluar");
                } else {
                    System.out.println("Oferta bloqueada: " + oferta.getEstado() + " | saldo " + oferta.calcularDisponible());
                }
            }
            default -> throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static void gestionarOfertas() throws ReglaNegocioException {
        System.out.println("1. Registrar | 2. Listar | 3. Seleccionar | 4. Editar | 5. Cancelar");
        int accion = entero("Opción: ");
        if (accion == 1 || accion == 4) {
            String categoria = leer("Categoría: ");
            String unidad = leer("Unidad: ");
            double cantidad = numero("Cantidad: ");
            int limite = entero("Minutos desde ahora hasta el límite de retiro: ");
            int caducidad = entero("Minutos desde ahora hasta caducidad: ");
            if (accion == 1) {
                sistema.registrar(categoria, unidad, cantidad, limite, caducidad);
                actual = null;
                System.out.println("Oferta registrada. Número: " + oferta().getNumero());
            } else {
                int ahora = sistema.getAhora();
                sistema.ofertas.editar(oferta(),
                        sistema.parametros.verificar(GestorParametros.Catalogo.CATEGORIA, categoria),
                        sistema.parametros.verificar(GestorParametros.Catalogo.UNIDAD, unidad), cantidad,
                        ahora, ahora + limite, ahora + caducidad);
                System.out.println("Oferta actualizada");
            }
        } else if (accion == 2) {
            for (Oferta o : sistema.listarOfertas()) {
                System.out.printf("#%d | %s | %s | ofrecida %.2f | comprometida %.2f | disponible %.2f %s%n",
                        o.getNumero(), o.getCategoria(), o.getEstado(), o.getCantidad(),
                        o.calcularComprometido(), o.calcularDisponible(), o.getUnidad());
            }
        } else if (accion == 3) {
            sistema.seleccionarOferta(entero("Número de oferta: "));
            actual = null;
        } else if (accion == 5) {
            sistema.ofertas.cancelar(oferta(), sistema.getAhora());
            actual = null;
            System.out.println("Oferta cancelada");
        } else {
            throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static void donantesYZonas() throws ReglaNegocioException {
        System.out.println("1. Registrar donante | 2. Listar donantes | 3. Actualizar donante");
        System.out.println("4. Desactivar donante | 5. Seleccionar donante de la próxima oferta");
        System.out.println("6. Registrar zona | 7. Relacionar zonas | 8. Listar zonas | 9. Eliminar zona");
        switch (entero("Opción: ")) {
            case 1 -> {
                sistema.donantes.registrar(leer("Nombre: "), leer("RUC: "), leer("Tipo: "),
                        leer("Contacto: "), leer("Zona: "));
                System.out.println("Donante registrado");
            }
            case 2 -> {
                for (Donante d : sistema.donantes.listar()) {
                    System.out.printf("%s | %s | %s | %s | %s | %s%n", d.getRuc(), d.getNombre(),
                            d.getZona(), d.getTipo(), d.getContacto(), d.isActivo() ? "Activo" : "Inactivo");
                }
            }
            case 3 -> sistema.donantes.actualizar(leer("RUC: "), leer("Nombre: "), leer("Tipo: "),
                    leer("Contacto: "), leer("Zona: "));
            case 4 -> sistema.desactivarDonante(leer("RUC: "));
            case 5 -> sistema.seleccionarDonante(leer("RUC: "));
            case 6 -> sistema.donantes.registrarZona(leer("Nombre de la zona: "));
            case 7 -> sistema.donantes.relacionar(leer("Primera zona: "), leer("Segunda zona: "));
            case 8 -> System.out.println(String.join(", ", sistema.donantes.zonas()));
            case 9 -> sistema.eliminarZona(leer("Nombre de la zona: "));
            default -> throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static void asignar() throws ReglaNegocioException {
        Oferta o=oferta();
        int op=entero("1. Proponer | 2. Confirmar propuesta actual | 3. Seleccionar asignacion existente | 4. Rechazar | 5. Cancelar: ");
        if(op==1) {
            List<Receptor> lista=sistema.asignaciones.ranking(o,sistema.getReceptores(),sistema.getAhora());
            if(lista.isEmpty()) { System.out.println("No hay receptores compatibles"); return; }
            for(int i=0;i<lista.size();i++) System.out.printf("%d. %s: %.1f puntos, %.1f kg capacidad%n",i+1,lista.get(i).getNombre(),sistema.asignaciones.puntaje(o,lista.get(i),sistema.getAhora()),lista.get(i).getCapacidadRestante(sistema.getAhora()));
            int n=entero("Receptor: "); if(n<1||n>lista.size()) throw new ReglaNegocioException("Receptor invalido");
            actual=sistema.asignaciones.proponer(o,lista.get(n-1),numero("Kilos: "),sistema.getAhora()); System.out.println("Propuesta creada");
        } else if(op==2) { sistema.asignaciones.confirmar(o,actual(),sistema.getAhora(),sistema.parametros.getExpiracion()); System.out.println("Confirmada"); }
        else if(op==3) { List<Asignacion> lista=o.getAsignaciones(); for(int i=0;i<lista.size();i++) System.out.println((i+1)+". "+lista.get(i).getReceptor().getNombre()+" - "+lista.get(i).getEstado()); int n=entero("Numero: "); if(n<1||n>lista.size()) throw new ReglaNegocioException("Numero invalido"); actual=lista.get(n-1); }
        else if (op == 4) {
            sistema.asignaciones.rechazar(o, actual(), sistema.getAhora());
            System.out.println("Asignacion rechazada");
        } else if (op == 5) {
            sistema.asignaciones.cancelar(o, actual(), sistema.getAhora());
            System.out.println("Asignacion cancelada");
        } else throw new ReglaNegocioException("Opcion invalida");
    }
    private static void logistica() throws ReglaNegocioException {
        Oferta o=oferta(); Asignacion a=actual(); int t=sistema.getAhora(); double tol=sistema.parametros.getTolerancia();
        switch(entero("1. Programar ahora | 2. Registrar retiro | 3. Entregar | 4. Resolver incidente | 5. Cerrar: ")) {
            case 1: sistema.logistica.programar(o,a,t,t,
                    sistema.responsables.verificar("1710034073", GestorResponsables.Funcion.RETIRO).cedula()); System.out.println("Retiro programado"); break;
            case 2: sistema.logistica.retirar(o,a,numero("Kilos recogidos: "),t); System.out.println("Retiro registrado"); break;
            case 3: sistema.logistica.entregar(o,a,numero("Cantidad entregada: "), "",
                    sistema.responsables.verificar("1710034081", GestorResponsables.Funcion.ENTREGA).cedula(),t,tol); System.out.printf("Merma total: %.1f%%%n",sistema.logistica.porcentajeMerma(a)); if(a.isIncidenteAbierto()) System.out.println("Incidente abierto"); break;
            case 4: sistema.logistica.resolver(o,a,leer("Resolucion: "),t); System.out.println("Incidente resuelto"); break;
            case 5: sistema.logistica.cerrar(o,a,t,tol); System.out.println(a.getEstado()); break;
            default: throw new ReglaNegocioException("Opcion invalida");
        }
    }
    private static void indicadores() throws ReglaNegocioException {
        int op=entero("1. Aprovechamiento | 2. Trazabilidad | 3. Cambiar tolerancia: ");
        if(op==1) { double p=sistema.indicadores.aprovechamiento(oferta()); System.out.printf("Aprovechamiento: %.1f%%%n",p); if(sistema.indicadores.alerta(p)) System.out.println("ALERTA: menor a 70%"); }
        else if(op==2) for(String linea:oferta().getHistorial()) System.out.println(linea);
        else if(op==3) { sistema.parametros.cambiarTolerancia(numero("Nueva tolerancia (%): ")); System.out.println("Tolerancia actualizada"); }
        else throw new ReglaNegocioException("Opcion invalida");
    }
    private static void estado() throws ReglaNegocioException {
        Oferta o=oferta(); int t=sistema.getAhora(); System.out.printf("Hora simulada: %02d:%02d%n",(t/60)%24,t%60); System.out.printf("%s | ofrecido %.1f kg | comprometido %.1f kg | disponible %.1f kg%n",o.getEstado(),o.getCantidad(),o.calcularComprometido(),o.calcularDisponible());
    }
}
