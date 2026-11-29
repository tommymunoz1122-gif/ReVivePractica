package interfaz;
import modelo.*;
import negocio.*;
import java.util.Scanner;
import java.util.List;

public class MenuPrincipal {
    private static final Scanner sc = new Scanner(System.in);
    private static final SistemaReVive sistema = new SistemaReVive();
    private static Asignacion actual;
    public static void main(String[] args) {
        System.out.println("REVIVE ALIMENTOS | Gestión de donaciones");
        while (true) {
            System.out.println("""

                    M1 · Donantes, zonas y ofertas
                     1. Registrar donante
                     2. Consultar, actualizar o desactivar donantes
                     3. Gestionar zonas y adyacencias
                     4. Gestionar ofertas
                     5. Consultar estado y caducidad
                     6. Adelantar reloj

                    M2 · Evaluación y prioridad
                     7. Responsables, evaluación y prioridad
                    M3 · Receptores y asignaciones
                     8. Gestionar receptores
                     9. Gestionar asignaciones
                    M4 · Logística
                    10. Retiros, entregas e incidentes
                    M5 · Parámetros, indicadores y trazabilidad
                    11. Parámetros, reportes y trazabilidad
                    12. Aprovechamiento de una oferta
                    13. Totales por unidad

                    14. Usuarios
                     0. Salir""");
            try {
                int op = entero("Opción: ");
                if (op == 0) break;
                switch (op) {
                    case 1 -> registrarDonante();
                    case 2 -> gestionarDonantes();
                    case 3 -> gestionarZonas();
                    case 4 -> gestionarOfertas();
                    case 5 -> estado();
                    case 6 -> {
                        sistema.avanzar(entero("Minutos a adelantar (entero de 1 a 1440): ", 1, 1440));
                        System.out.println("Reloj actualizado");
                    }
                    case 7 -> gestionarEvaluacion();
                    case 8 -> gestionarReceptores();
                    case 9 -> asignar();
                    case 10 -> gestionarLogistica();
                    case 11 -> parametrosYReportes();
                    case 12 -> {
                        double aprovechamiento = sistema.indicadores.aprovechamiento(oferta());
                        System.out.printf("Aprovechamiento: %.1f%%%n", aprovechamiento);
                        if (sistema.indicadores.alerta(aprovechamiento)) System.out.println("ALERTA: menor a 70%");
                    }
                    case 13 -> totales();
                    case 14 -> usuarios();
                    default -> System.out.println("Opción inválida");
                }
            } catch (java.util.NoSuchElementException e) { break; } catch (ReglaNegocioException | IllegalArgumentException | ArithmeticException e) { System.out.println("ERROR: " + e.getMessage()); }
        }
    }
    private static Oferta oferta() throws ReglaNegocioException { if (sistema.getOferta()==null) throw new ReglaNegocioException("Registre una oferta primero"); return sistema.getOferta(); }
    private static Asignacion actual() throws ReglaNegocioException { if (actual==null) throw new ReglaNegocioException("Seleccione una asignacion primero"); return actual; }
    private static String leer(String texto) { System.out.print(texto); return sc.nextLine().trim(); }
    private static String leerIdentificador(String etiqueta, int digitos, boolean opcional) {
        while (true) {
            String valor = leer(etiqueta + " (" + digitos + " dígitos, solo números): ");
            if ((opcional && valor.isEmpty()) || valor.matches("[0-9]{" + digitos + "}")) return valor;
            System.out.println("Ingresa exactamente " + digitos + " dígitos, sin espacios ni guiones.");
        }
    }

    private static String obligatorio(String etiqueta) {
        while (true) {
            String valor = leer(etiqueta + " (obligatorio): ");
            if (!valor.isBlank()) return valor;
            System.out.println("Escribe un valor para continuar.");
        }
    }

    private static int entero(String texto) {
        return entero(texto, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    private static int entero(String texto, int minimo, int maximo) {
        while (true) {
            try {
                int valor = Integer.parseInt(leer(texto));
                if (valor >= minimo && valor <= maximo) return valor;
                if (valor < minimo) System.out.printf("El mínimo permitido es %d.%n", minimo);
                else System.out.printf("El máximo permitido es %d.%n", maximo);
            } catch (NumberFormatException error) {
                System.out.println("Ingresa un número entero, sin decimales.");
            }
        }
    }

    private static double numero(String texto, double minimo, double maximo, boolean permiteMinimo) {
        while (true) {
            try {
                double valor = Double.parseDouble(leer(texto).replace(',', '.'));
                if (Double.isFinite(valor) && (permiteMinimo ? valor >= minimo : valor > minimo)
                        && valor <= maximo) return valor;
                System.out.println("Ingresa una cantidad dentro del rango indicado.");
            } catch (NumberFormatException error) {
                System.out.println("Ingresa solo la cantidad. Puedes usar punto o coma decimal.");
            }
        }
    }

    private static boolean si(String texto) {
        while (true) {
            String respuesta = leer(texto + " (S = sí / N = no): ");
            if (respuesta.equalsIgnoreCase("S")) return true;
            if (respuesta.equalsIgnoreCase("N")) return false;
            System.out.println("Responde S o N.");
        }
    }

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
                int catalogo = entero("1. Categoría | 2. Unidad: ", 1, 2);
                if (catalogo < 1 || catalogo > 2) throw new ReglaNegocioException("Catálogo inválido");
                parametros.agregar(GestorParametros.Catalogo.values()[catalogo - 1], obligatorio("Nombre"));
                System.out.println("Elemento registrado");
            }
            case 3 -> parametros.cambiarUmbrales(entero("Límite crítica (min): "), entero("Límite alta (min): "), entero("Límite media (min): "));
            case 4 -> {
                System.out.println("Pesos (enteros no negativos que sumen 100)");
                parametros.cambiarPesos(entero("Puntos de zona: ", 0, 100), entero("Puntos de capacidad: ", 0, 100), entero("Puntos de horario: ", 0, 100), entero("Puntos de historial: ", 0, 100));
            }
            case 5 -> parametros.cambiarTolerancia(numero("Tolerancia (porcentaje de 0 a 100): ", 0, 100, true));
            case 6 -> sistema.cambiarExpiracion(entero("Expiración de propuestas (minutos enteros, mínimo 1): ", 1, Integer.MAX_VALUE));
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

    private static int leerFecha(String mensaje) {
        var formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(java.time.format.ResolverStyle.STRICT);
        while (true) {
            try {
                var fecha = java.time.LocalDate.parse(leer(mensaje), formato);
                return Math.toIntExact(java.time.temporal.ChronoUnit.MINUTES.between(Oferta.fecha(0), fecha.atStartOfDay()));
            } catch (java.time.DateTimeException | ArithmeticException error) {
                System.out.println("Ingresa una fecha válida en formato dd/MM/aaaa, por ejemplo 15/10/2026.");
            }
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
                var responsable = sistema.responsables.verificar(leerIdentificador("Cédula del responsable del retiro", 10, false), GestorResponsables.Funcion.RETIRO);
                int maximo = oferta.getLimite() - ahora;
                if (maximo < 0) throw new ReglaNegocioException("El plazo de retiro venció");
                int demora = entero("Minutos hasta el retiro (de 0 a " + maximo + "): ", 0, maximo);
                sistema.logistica.programar(oferta, asignacion, ahora + demora, ahora, responsable.cedula());
                System.out.println("Retiro programado");
            }
            case 2 -> {
                sistema.logistica.retirar(oferta, asignacion, numero("Cantidad recogida (" + oferta.getUnidad() + ", de 0 a " + asignacion.getCantidad() + "): ", 0, asignacion.getCantidad(), true), ahora);
                System.out.println("Retiro completado");
            }
            case 3 -> {
                var responsable = sistema.responsables.verificar(leerIdentificador("Cédula del responsable de la entrega", 10, false), GestorResponsables.Funcion.ENTREGA);
                boolean acepta = si("¿El receptor aceptó la entrega?");
                double cantidad = acepta ? numero("Cantidad entregada (" + oferta.getUnidad() + ", de 0 a " + asignacion.getRecogida() + "): ", 0, asignacion.getRecogida(), true) : 0;
                String rechazo = acepta ? "" : obligatorio("Motivo del rechazo");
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
                sistema.logistica.registrarIncidente(oferta, asignacion, tipos[tipo - 1], obligatorio("Descripción"), ahora);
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
                sistema.logistica.resolver(oferta, asignacion, entero("Número del incidente: "), obligatorio("Resolución"), ahora);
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
            String nombre = obligatorio("Nombre");
            String contacto = obligatorio("Contacto");
            String zona = leer("Zona (usa una zona registrada): ");
            double capacidad = numero("Capacidad diaria (kg, mayor que 0): ", 0, Double.MAX_VALUE, false);
            var categorias = new java.util.LinkedHashSet<>(List.of(obligatorio("Categorías aceptadas, separadas por coma").split(",", -1)));
            int total = entero("Número de franjas (mínimo 1, sin horarios que se crucen): ", 1, 1440);
            if (total <= 0 || total > 1440) throw new ReglaNegocioException("Número de franjas inválido");
            var franjas = new java.util.ArrayList<Receptor.Franja>();
            for (int i = 0; i < total; i++) {
                franjas.add(new Receptor.Franja(leerHora("Inicio (HH:mm, formato de 24 horas): "), leerHora("Fin (HH:mm, posterior al inicio; 24:00 para medianoche): ")));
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
        while (true) {
            String hora = leer(pregunta);
            if (hora.equals("24:00")) return 1440;
            if (hora.matches("(?:[01][0-9]|2[0-3]):[0-5][0-9]")) {
                return Integer.parseInt(hora.substring(0, 2)) * 60 + Integer.parseInt(hora.substring(3));
            }
            System.out.println("Ingresa la hora en formato HH:mm, por ejemplo 16:30.");
        }
    }

    private static void gestionarEvaluacion() throws ReglaNegocioException {
        System.out.println("1. Registrar responsable | 2. Actualizar responsable | 3. Listar responsables");
        System.out.println("4. Evaluar con responsable | 5. Ofertas por prioridad | 6. Consultar asignabilidad");
        int op = entero("Opción: ");
        switch (op) {
            case 1, 2 -> {
                String cedula = leerIdentificador("Cédula ecuatoriana con dígito verificador válido", 10, false);
                String nombre = obligatorio("Nombre");
                int funcion = entero("1. Evaluador | 2. Retiro | 3. Entrega: ", 1, 3);
                if (funcion < 1 || funcion > 3) throw new ReglaNegocioException("Función inválida");
                sistema.responsables.guardar(cedula, nombre, GestorResponsables.Funcion.values()[funcion - 1],
                        si("¿Disponible?"), op == 2);
                System.out.println("Responsable guardado");
            }
            case 3 -> sistema.responsables.listar().forEach(System.out::println);
            case 4 -> evaluarOferta();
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
                } else if (sistema.getAhora() >= oferta.getCaducidad()) {
                    System.out.println("El alimento ha caducado");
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

    private static void usuarios() throws ReglaNegocioException {
        System.out.println("Usuario activo: " + sistema.getUsuario());
        switch (entero("1. Registrar usuario | 2. Listar | 3. Cambiar usuario: ")) {
            case 1 -> sistema.registrarUsuario(leer("Identificador (sin espacios, letras, números, punto, guion o guion bajo): "), obligatorio("Nombre"));
            case 2 -> sistema.listarUsuarios().forEach(System.out::println);
            case 3 -> {
                sistema.seleccionarUsuario(leer("Identificador (sin espacios, letras, números, punto, guion o guion bajo): "));
                System.out.println("Usuario activo: " + sistema.getUsuario());
            }
            default -> throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static void capturarOferta(boolean editar) throws ReglaNegocioException {
        Oferta existente = editar ? oferta() : null;
        String producto = obligatorio("¿Qué alimento vas a ofertar?");
        if (producto.isBlank()) throw new ReglaNegocioException("El producto es obligatorio");
        if (!editar) {
            String ruc = leerIdentificador("RUC del donante (Enter para " + sistema.getDonanteSeleccionado().getNombre() + ")", 13, true);
            if (!ruc.isEmpty()) sistema.seleccionarDonante(ruc);
        }
        System.out.println("Categorías disponibles: " + sistema.parametros.listar(GestorParametros.Catalogo.CATEGORIA));
        String categoria = leer("Categoría (Enter para usar el nombre del alimento): ");
        if (categoria.isEmpty()) categoria = producto;
        var catalogo = GestorParametros.Catalogo.CATEGORIA;
        boolean categoriaNueva = sistema.parametros.listar(catalogo).stream().noneMatch(categoria::equalsIgnoreCase);
        if (categoriaNueva && !si("¿Agregar la categoría " + categoria + " al catálogo?")) {
            throw new ReglaNegocioException("Elija una categoría del catálogo");
        }
        System.out.println("Unidades disponibles: " + sistema.parametros.listar(GestorParametros.Catalogo.UNIDAD));
        String unidad = sistema.parametros.verificar(GestorParametros.Catalogo.UNIDAD, leer("Unidad: "));
        double cantidad = numero("Cantidad (mayor que 0, acepta punto o coma decimal): ", 0, Double.MAX_VALUE, false);
        int ahora = sistema.getAhora();
        int minimo = editar ? Math.max(1, 30 - (ahora - existente.getRegistrada())) : 30;
        int maximo = Integer.MAX_VALUE - ahora;
        int retiro = entero("Minutos hasta el límite de retiro (desde ahora, mínimo " + minimo + "): ", minimo, maximo);
        int caducidad = entero("Minutos hasta caducar (mínimo " + retiro + "): ", retiro, maximo);
        if (categoriaNueva) sistema.parametros.agregar(catalogo, categoria);
        if (editar) {
            sistema.ofertas.editar(existente, categoria, unidad, cantidad, ahora,
                    Math.addExact(ahora, retiro), Math.addExact(ahora, caducidad));
            existente.nombrarProducto(producto);
            System.out.println("Oferta actualizada");
        } else {
            sistema.registrar(producto, categoria, unidad, cantidad, retiro, caducidad);
            actual = null;
            System.out.println("Oferta registrada");
        }
        mostrarOferta(oferta());
    }

    private static void totales() {
        var porUnidad = new java.util.TreeMap<String, double[]>();
        for (Oferta o : sistema.listarOfertas()) {
            var t = porUnidad.computeIfAbsent(o.getUnidad(), unidad -> new double[5]);
            t[0] += o.getCantidad();
            t[1] += o.calcularComprometido();
            t[2] += o.recogido();
            t[3] += o.entregado();
            if (o.estaActiva() && sistema.getAhora() < o.getLimite()) t[4] += o.calcularDisponible();
        }
        if (porUnidad.isEmpty()) System.out.println("No hay ofertas registradas");
        porUnidad.forEach((unidad, t) -> System.out.printf(
                "%s | Registrado %.2f | Comprometido %.2f | Recogido %.2f | Entregado %.2f | Saldo vigente %.2f%n",
                unidad, t[0], t[1], t[2], t[3], t[4]));
    }

    private static void mostrarOferta(Oferta o) {
        int ahora = sistema.getAhora();
        var formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
        System.out.printf("#%d | %s (%s) | %s | %s%n", o.getNumero(), o.getProducto(), o.getCategoria(),
                o.getEstado(), o.getDonante().getNombre());
        double propuesto = o.getAsignaciones().stream().filter(a -> a.getEstado().equals("Propuesta"))
                .mapToDouble(Asignacion::getCantidad).sum();
        double confirmado = o.calcularComprometido() - propuesto;
        double disponible = o.estaActiva() && ahora < o.getLimite() ? o.calcularDisponible() : 0;
        System.out.printf("Cantidades en %s | Ofrecido %.2f | Propuesto %.2f | Asignado %.2f | Disponible %.2f%n",
                o.getUnidad(), o.getCantidad(), propuesto, confirmado, disponible);
        System.out.printf("Recogido %.2f | Entregado %.2f | Por entregar (asignaciones abiertas) %.2f%n",
                o.recogido(), o.entregado(), o.getAsignaciones().stream()
                        .filter(a -> a.getEstado().equals("Confirmada") && !a.isEntregaRegistrada())
                        .mapToDouble(Asignacion::getCantidad).sum());
        System.out.printf("Límite de retiro: %s (%s) | Caducidad: %s (%s)%n",
                Oferta.fecha(o.getLimite()).format(formato), restante(o.getLimite() - ahora, "plazo agotado"),
                Oferta.fecha(o.getCaducidad()).format(formato), restante(o.getCaducidad() - ahora, "caducado"));
        System.out.println("Vida útil declarada al registrar: " + restante(o.getCaducidad() - o.getRegistrada(), "0 min"));
    }

    private static String restante(int minutos, String agotado) {
        if (minutos <= 0) return agotado;
        return (minutos / 1440) + " d " + (minutos / 60 % 24) + " h " + (minutos % 60) + " min";
    }

    private static void listarOfertasBreve() {
        for (Oferta o : sistema.listarOfertas()) {
            System.out.printf("#%d | %s | %s | %.2f %s%n",
                    o.getNumero(), o.getProducto(), o.getEstado(), o.getCantidad(), o.getUnidad());
        }
    }

    private static void gestionarOfertas() throws ReglaNegocioException {
        System.out.println("1. Registrar | 2. Listar | 3. Seleccionar | 4. Editar | 5. Cancelar | 6. Registrar varios alimentos");
        int accion = entero("Opción: ");
        if (accion == 1 || accion == 4) {
            capturarOferta(accion == 4);
        } else if (accion == 2) {
            for (Oferta o : sistema.listarOfertas()) mostrarOferta(o);
        } else if (accion == 3) {
            sistema.seleccionarOferta(entero("Número de oferta: "));
            actual = null;
        } else if (accion == 5) {
            sistema.ofertas.cancelar(oferta(), sistema.getAhora());
            actual = null;
            System.out.println("Oferta cancelada");
        } else if (accion == 6) {
            int total = entero("¿Cuántos alimentos desea registrar? ", 1, Integer.MAX_VALUE);
            if (total <= 0) throw new ReglaNegocioException("Ingrese una cantidad mayor que cero");
            for (int i = 1; i <= total; i++) {
                System.out.printf("Alimento %d de %d. Cada alimento conserva su propio plazo y caducidad.%n", i, total);
                capturarOferta(false);
            }
        } else {
            throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static void registrarDonante() throws ReglaNegocioException {
        String nombre = obligatorio("Nombre del donante");
        String ruc = leerIdentificador("RUC", 13, false);
        String tipo = obligatorio("Tipo de establecimiento");
        String contacto = obligatorio("Contacto");
        System.out.println("Zonas registradas: " + String.join(", ", sistema.donantes.zonas()));
        sistema.donantes.registrar(nombre, ruc, tipo, contacto, leer("Zona (usa una zona registrada): "));
        sistema.seleccionarDonante(ruc);
        System.out.println("Donante registrado y seleccionado para la próxima oferta. Ve a 4 → 1 para registrarla.");
    }

    private static void gestionarDonantes() throws ReglaNegocioException {
        switch (entero("1. Listar donantes | 2. Actualizar | 3. Desactivar | 4. Seleccionar: ")) {
            case 1 -> {
                for (Donante d : sistema.donantes.listar()) {
                    System.out.printf("%s | %s | %s | %s | %s | %s%n", d.getRuc(), d.getNombre(),
                            d.getZona(), d.getTipo(), d.getContacto(), d.isActivo() ? "Activo" : "Inactivo");
                }
            }
            case 2 -> sistema.donantes.actualizar(leerIdentificador("RUC", 13, false), obligatorio("Nombre"), obligatorio("Tipo"),
                    obligatorio("Contacto"), leer("Zona (usa una zona registrada): "));
            case 3 -> sistema.desactivarDonante(leerIdentificador("RUC", 13, false));
            case 4 -> sistema.seleccionarDonante(leerIdentificador("RUC", 13, false));
            default -> throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static void gestionarZonas() throws ReglaNegocioException {
        switch (entero("1. Registrar zona | 2. Relacionar zonas | 3. Listar zonas | 4. Eliminar zona: ")) {
            case 1 -> sistema.donantes.registrarZona(obligatorio("Nombre de la zona"));
            case 2 -> sistema.donantes.relacionar(leer("Primera zona: "), leer("Segunda zona: "));
            case 3 -> System.out.println(String.join(", ", sistema.donantes.zonas()));
            case 4 -> sistema.eliminarZona(obligatorio("Nombre de la zona"));
            default -> throw new ReglaNegocioException("Opción inválida");
        }
    }

    private static void asignar() throws ReglaNegocioException {
        Oferta o=oferta();
        int op=entero("1. Proponer | 2. Confirmar propuesta actual | 3. Seleccionar asignacion existente | 4. Rechazar | 5. Cancelar: ");
        if(op==1) {
            List<Receptor> lista=sistema.asignaciones.ranking(o,sistema.getReceptores(),sistema.getAhora());
            if(lista.isEmpty()) { System.out.println("No hay receptores compatibles"); return; }
            for (int i = 0; i < lista.size(); i++) {
                Receptor r = lista.get(i);
                int ahora = sistema.getAhora();
                var puntos = sistema.asignaciones.desglose(o, r, ahora);
                System.out.printf("%d. %s | Cupo restante %.2f de %.2f | %.1f puntos (zona %.1f, capacidad %.1f, horario %.1f, historial %.1f)%n",
                        i + 1, r.getNombre(), sistema.asignaciones.cupoRestante(r, ahora), r.getCapacidad(),
                        puntos.total(), puntos.zona(), puntos.capacidad(), puntos.horario(), puntos.historial());
            }
            int n = entero("Número del receptor (1 a " + lista.size() + "): ", 1, lista.size());
            Receptor receptor = lista.get(n - 1);
            int ahora = sistema.getAhora();
            double maximo = Math.min(o.calcularDisponible(), sistema.asignaciones.cupoRestante(receptor, ahora));
            double cantidad = numero("Cantidad en " + o.getUnidad() + " (mayor que 0, máximo " + maximo + "): ",
                    0, maximo, false);
            actual = sistema.asignaciones.proponer(o, receptor, cantidad, ahora);
            System.out.println("Propuesta creada");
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
    private static void evaluarOferta() throws ReglaNegocioException {
        listarOfertasBreve();
        if (sistema.listarOfertas().isEmpty()) throw new ReglaNegocioException("Registre una oferta primero");
        int numero = entero("Número de la oferta que desea evaluar (0 para volver): ");
        if (numero == 0) return;
        sistema.seleccionarOferta(numero);
        actual = null;
        Oferta seleccionada = oferta();
        int ahora = sistema.getAhora();
        boolean reevaluar = Oferta.EVALUADA.equals(seleccionada.getEstado()) || Oferta.RECHAZADA.equals(seleccionada.getEstado());
        if (!reevaluar && seleccionada.fueEvaluadaApta()) {
            throw new ReglaNegocioException("La oferta ya fue evaluada y su estado actual es " + seleccionada.getEstado());
        }
        if (reevaluar) {
            System.out.println("La oferta ya fue evaluada. Estado actual: " + seleccionada.getEstado());
            sistema.evaluacion.verificarEvaluable(seleccionada, ahora, true);
            if (!si("¿Desea reevaluarla?")) return;
        }
        sistema.evaluacion.verificarEvaluable(seleccionada, ahora, reevaluar);
        var evaluador = sistema.responsables.verificar(leerIdentificador("Cédula del evaluador", 10, false),
                GestorResponsables.Funcion.EVALUADOR);
        boolean empaque = si("¿Empaque íntegro?");
        boolean etiqueta = si("¿Etiqueta con caducidad?");
        boolean temperatura = !sistema.evaluacion.esPerecible(seleccionada) || si("¿Temperatura adecuada?");
        sistema.evaluacion.evaluar(seleccionada, evaluador, empaque, etiqueta, temperatura, sistema.getAhora(), reevaluar);
        System.out.println("Estado: " + seleccionada.getEstado());
        if (Oferta.EVALUADA.equals(seleccionada.getEstado())) {
            System.out.println("Prioridad: " + sistema.evaluacion.prioridad(seleccionada, sistema.getAhora()));
        }
    }
    private static void estado() throws ReglaNegocioException {
        mostrarOferta(oferta());
    }
}
