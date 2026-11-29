package negocio;
import modelo.*;
import java.util.ArrayList;
import java.util.List;

public class GestorAsignaciones {
    private final GestorEvaluacion evaluacion;
    private final GestorParametros parametros;
    private final GestorDonantes zonas;
    public GestorAsignaciones() { this(null, new GestorParametros()); }
    public GestorAsignaciones(GestorDonantes zonas, GestorParametros parametros) {
        this.zonas = zonas;
        this.parametros = parametros;
        evaluacion = new GestorEvaluacion(parametros);
    }

    private final List<Asignacion> propuestas = new ArrayList<>();

    public record Puntaje(double zona, double capacidad, double horario, double historial) {
        public double total() { return zona + capacidad + horario + historial; }
    }

    public double cupoRestante(Receptor receptor, int ahora) {
        return cupoRestante(receptor, ahora, null);
    }

    private double cupoRestante(Receptor receptor, int ahora, Asignacion propia) {
        double reservado = propuestas.stream().filter(a -> a != propia && a.getReceptor() == receptor
                && a.getEstado().equals("Propuesta") && a.getCreada() / 1440 == ahora / 1440
                && ahora - a.getCreada() < parametros.getExpiracion()).mapToDouble(Asignacion::getCantidad).sum();
        return Math.max(0, receptor.getCapacidadRestante(ahora) - reservado);
    }

    // M3: primero se filtra, despues se calcula el puntaje.
    public boolean compatible(Oferta o, Receptor r, int ahora) {
        return evaluacion.asignable(o, ahora) && receptorDisponible(o, r, ahora) && cupoRestante(r, ahora) > 0;
    }
    private boolean receptorDisponible(Oferta o, Receptor r, int ahora) {
        return r.isActivo() && r.acepta(o.getCategoria()) && r.getCapacidadRestante(ahora) > 0
                && r.franjaDisponible(ahora, o.getLimite()) >= 0;
    }
    public double puntaje(Oferta o, Receptor r, int ahora) {
        return compatible(o, r, ahora) ? desglose(o, r, ahora).total() : -1;
    }
    public Puntaje desglose(Oferta o, Receptor r, int ahora) {
        String origen = o.getZona();
        var pesos = parametros.getPesos();
        double zona = origen.equalsIgnoreCase(r.getZona()) ? pesos.zona()
                : zonas != null && zonas.adyacentes(origen, r.getZona()) ? pesos.zona() / 2.0 : 0;
        double capacidad = pesos.capacidad() * Math.min(1, cupoRestante(r, ahora) / o.calcularDisponible());
        double horario = o.getLimite() - r.franjaDisponible(ahora, o.getLimite()) >= 60 ? pesos.horario() : pesos.horario() / 2.0;
        double historial = r.incidentesRecientes(ahora) == 0 ? pesos.historial() : 0;
        return new Puntaje(zona, capacidad, horario, historial);
    }
    public List<Receptor> ranking(Oferta o, List<Receptor> receptores, int ahora) {
        List<Receptor> lista = new ArrayList<>();
        for (Receptor r : receptores) if (compatible(o,r,ahora)) lista.add(r);
        lista.sort(java.util.Comparator.<Receptor>comparingDouble(r -> puntaje(o,r,ahora)).reversed()
                .thenComparingDouble(r -> r.recibidoEstaSemana(ahora)));
        return lista;
    }
    public synchronized Asignacion proponer(Oferta o, Receptor r, double kg, int ahora) throws ReglaNegocioException {
        if (!compatible(o,r,ahora) || !Double.isFinite(kg) || kg <= 0 || kg > o.calcularDisponible() || kg > cupoRestante(r, ahora)) throw new ReglaNegocioException("Cantidad inválida o supera el saldo de la oferta o el cupo del receptor (" + cupoRestante(r, ahora) + ")");
        for (Asignacion a : o.getAsignaciones()) if (a.getReceptor() == r && (a.getEstado().equals("Propuesta") || a.getEstado().equals("Confirmada"))) throw new ReglaNegocioException("Receptor ya tiene asignacion activa");
        Asignacion a = new Asignacion(r, kg, ahora);
        propuestas.add(a);
        o.agregarAsignacion(a); o.registrarEvento("Propuesta de " + kg + " " + o.getUnidad(), ahora);
        return a;
    }
    public synchronized void confirmar(Oferta o, Asignacion a, int ahora, int expiracion) throws ReglaNegocioException {
        if (!o.getAsignaciones().contains(a) || !a.getEstado().equals("Propuesta") || ahora-a.getCreada() >= expiracion || ahora >= o.getLimite() || o.calcularComprometido() > o.getCantidad() || !receptorDisponible(o, a.getReceptor(), ahora) || a.getCantidad() > cupoRestante(a.getReceptor(), ahora, a)) throw new ReglaNegocioException("No se puede confirmar");
        a.getReceptor().reservar(a.getCantidad(), ahora); a.confirmar(ahora);
        actualizarEstadoOferta(o, ahora);
        o.registrarEvento("Asignacion confirmada: " + a.getReceptor().getNombre(), ahora);
    }
    public synchronized void rechazar(Oferta oferta, Asignacion asignacion, int ahora)
            throws ReglaNegocioException {
        validarEstado(oferta, asignacion, "Propuesta");
        asignacion.cambiarEstado("Rechazada");
        oferta.registrarEvento("Asignacion rechazada: " + asignacion.getReceptor().getNombre(), ahora);
        GestorOfertas.cerrarSiTerminada(oferta, ahora);
    }

    public synchronized void cancelar(Oferta oferta, Asignacion asignacion, int ahora)
            throws ReglaNegocioException {
        validarEstado(oferta, asignacion, "Confirmada");
        if (asignacion.isRetiroCompleto()) {
            throw new ReglaNegocioException("No se puede cancelar despues del retiro");
        }
        asignacion.getReceptor().liberar(asignacion.getCantidad(), asignacion.getConfirmadaEn());
        asignacion.cambiarEstado("Cancelada");
        actualizarEstadoOferta(oferta, ahora);
        oferta.registrarEvento("Asignacion cancelada: " + asignacion.getReceptor().getNombre(), ahora);
        GestorOfertas.cerrarSiTerminada(oferta, ahora);
    }

    private void validarEstado(Oferta oferta, Asignacion asignacion, String estado)
            throws ReglaNegocioException {
        if (!oferta.getAsignaciones().contains(asignacion) || !asignacion.getEstado().equals(estado)) {
            throw new ReglaNegocioException("La asignacion debe estar en estado " + estado);
        }
    }

    private void actualizarEstadoOferta(Oferta oferta, int ahora) {
        double confirmado = oferta.getAsignaciones().stream()
                .filter(a -> a.getEstado().equals("Confirmada") || a.getEstado().startsWith("Cerrada"))
                .mapToDouble(Asignacion::getCantidad)
                .sum();
        if (confirmado >= oferta.getCantidad()) {
            oferta.cambiarEstado(Oferta.TOTAL, ahora);
        } else if (confirmado > 0) {
            oferta.cambiarEstado(Oferta.PARCIAL, ahora);
        } else {
            oferta.cambiarEstado(ahora < oferta.getLimite() ? Oferta.EVALUADA : Oferta.VENCIDA, ahora);
            if (ahora >= oferta.getLimite()) {
                new GestorOfertas().actualizarTiempo(oferta, ahora, 0);
            }
        }
    }
}
