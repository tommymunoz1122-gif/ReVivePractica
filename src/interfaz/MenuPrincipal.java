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
            System.out.println("\n1. M1 Registrar oferta | 2. M2 Evaluar | 3. M3 Asignar | 4. M4 Logistica | 5. M5 Indicadores | 6. Adelantar reloj | 7. Estado | 8. Reiniciar | 0. Salir");
            try {
                int op = entero("Opcion: ");
                if (op == 0) break;
                switch (op) {
                    case 1: sistema.registrar(numero("Kilos de pan: "), entero("Minutos hasta limite de retiro (30-240): ")); System.out.println("Oferta registrada"); break;
                    case 2: sistema.evaluacion.evaluar(oferta(), si("Empaque integro?"), si("Etiqueta correcta?"), true, sistema.getAhora()); System.out.println("Estado: " + oferta().getEstado() + " | Prioridad: " + sistema.evaluacion.prioridad(oferta(), sistema.getAhora())); break;
                    case 3: asignar(); break;
                    case 4: logistica(); break;
                    case 5: indicadores(); break;
                    case 6: sistema.avanzar(entero("Minutos a adelantar: ")); System.out.println("Reloj actualizado"); break;
                    case 7: estado(); break;
                    case 8: sistema = new SistemaReVive(); actual = null; System.out.println("Reiniciado"); break;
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
    private static void asignar() throws ReglaNegocioException {
        Oferta o=oferta();
        int op=entero("1. Proponer | 2. Confirmar propuesta actual | 3. Seleccionar asignacion existente: ");
        if(op==1) {
            List<Receptor> lista=sistema.asignaciones.ranking(o,sistema.getReceptores(),sistema.getAhora());
            if(lista.isEmpty()) { System.out.println("No hay receptores compatibles"); return; }
            for(int i=0;i<lista.size();i++) System.out.printf("%d. %s: %.1f puntos, %.1f kg capacidad%n",i+1,lista.get(i).getNombre(),sistema.asignaciones.puntaje(o,lista.get(i),sistema.getAhora()),lista.get(i).getCapacidadRestante());
            int n=entero("Receptor: "); if(n<1||n>lista.size()) throw new ReglaNegocioException("Receptor invalido");
            actual=sistema.asignaciones.proponer(o,lista.get(n-1),numero("Kilos: "),sistema.getAhora()); System.out.println("Propuesta creada");
        } else if(op==2) { sistema.asignaciones.confirmar(o,actual(),sistema.getAhora(),sistema.parametros.getExpiracion()); System.out.println("Confirmada"); }
        else if(op==3) { List<Asignacion> lista=o.getAsignaciones(); for(int i=0;i<lista.size();i++) System.out.println((i+1)+". "+lista.get(i).getReceptor().getNombre()+" - "+lista.get(i).getEstado()); int n=entero("Numero: "); if(n<1||n>lista.size()) throw new ReglaNegocioException("Numero invalido"); actual=lista.get(n-1); }
        else throw new ReglaNegocioException("Opcion invalida");
    }
    private static void logistica() throws ReglaNegocioException {
        Oferta o=oferta(); Asignacion a=actual(); int t=sistema.getAhora(); double tol=sistema.parametros.getTolerancia();
        switch(entero("1. Programar ahora | 2. Registrar retiro | 3. Entregar | 4. Resolver incidente | 5. Cerrar: ")) {
            case 1: sistema.logistica.programar(o,a,t,t); System.out.println("Retiro programado"); break;
            case 2: sistema.logistica.retirar(o,a,numero("Kilos recogidos: "),t); System.out.println("Retiro registrado"); break;
            case 3: sistema.logistica.entregar(o,a,numero("Kilos entregados: "),t,tol); System.out.printf("Merma total: %.1f%%%n",sistema.logistica.porcentajeMerma(a)); if(a.isIncidenteAbierto()) System.out.println("Incidente abierto"); break;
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
        Oferta o=oferta(); int t=sistema.getAhora(); System.out.printf("Hora simulada: %02d:%02d%n",t/60,t%60); System.out.printf("%s | ofrecido %.1f kg | comprometido %.1f kg | disponible %.1f kg%n",o.getEstado(),o.getCantidad(),o.calcularComprometido(),o.calcularDisponible());
    }
}
