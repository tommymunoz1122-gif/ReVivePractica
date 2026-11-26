package negocio;
import modelo.*;
import java.util.ArrayList;
import java.util.List;

public class GestorAsignaciones {
    private final GestorEvaluacion evaluacion = new GestorEvaluacion();
    // M3: primero se filtra, despues se calcula el puntaje.
    public boolean compatible(Oferta o, Receptor r, int ahora) {
        return evaluacion.asignable(o, ahora) && r.getCategoria().equalsIgnoreCase(o.getCategoria()) && r.getCapacidadRestante() > 0 && r.getInicio() < o.getLimite() && r.getFin() > ahora;
    }
    public double puntaje(Oferta o, Receptor r, int ahora) {
        if (!compatible(o, r, ahora)) return -1;
        double zona = 0;
        if (o.getDonante().getZona().equals(r.getZona())) zona = 40;
        else if ((o.getDonante().getZona().equals("Centro") && r.getZona().equals("Norte")) || (o.getDonante().getZona().equals("Norte") && r.getZona().equals("Centro"))) zona = 20;
        double capacidad = 30 * Math.min(1, r.getCapacidadRestante() / o.calcularDisponible());
        double horario = o.getLimite() - r.getInicio() >= 60 ? 20 : 10;
        double historial = r.getIncidentes() == 0 ? 10 : 0;
        return zona + capacidad + horario + historial;
    }
    public List<Receptor> ranking(Oferta o, List<Receptor> receptores, int ahora) {
        List<Receptor> lista = new ArrayList<>();
        for (Receptor r : receptores) if (compatible(o,r,ahora)) lista.add(r);
        lista.sort((a,b) -> Double.compare(puntaje(o,b,ahora), puntaje(o,a,ahora)));
        return lista;
    }
    public Asignacion proponer(Oferta o, Receptor r, double kg, int ahora) throws ReglaNegocioException {
        if (!compatible(o,r,ahora) || !Double.isFinite(kg) || kg <= 0 || kg > o.calcularDisponible() || kg > r.getCapacidadRestante()) throw new ReglaNegocioException("Asignacion incompatible o cantidad invalida");
        for (Asignacion a : o.getAsignaciones()) if (a.getReceptor() == r && a.reservaAlimentos()) throw new ReglaNegocioException("Receptor ya tiene asignacion activa");
        Asignacion a = new Asignacion(r, kg, ahora);
        o.agregarAsignacion(a); o.registrarEvento("Propuesta de " + kg + " kg", ahora);
        return a;
    }
    public void confirmar(Oferta o, Asignacion a, int ahora, int expiracion) throws ReglaNegocioException {
        if (!o.getAsignaciones().contains(a) || !a.getEstado().equals("Propuesta") || ahora-a.getCreada() >= expiracion || ahora >= o.getLimite() || o.calcularComprometido() > o.getCantidad() || a.getCantidad() > a.getReceptor().getCapacidadRestante()) throw new ReglaNegocioException("No se puede confirmar");
        a.getReceptor().reservar(a.getCantidad()); a.cambiarEstado("Confirmada");
        double confirmado = 0;
        for (Asignacion x : o.getAsignaciones()) if (x.getEstado().equals("Confirmada") || x.getEstado().startsWith("Cerrada")) confirmado += x.getCantidad();
        o.cambiarEstado(confirmado >= o.getCantidad() ? Oferta.TOTAL : Oferta.PARCIAL, ahora);
        o.registrarEvento("Asignacion confirmada: " + a.getReceptor().getNombre(), ahora);
    }
}
