package negocio;
import modelo.*;
public class GestorIndicadores {
    // M5: indicador de aprovechamiento para una oferta apta.
    public double aprovechamiento(Oferta o) throws ReglaNegocioException {
        if (o.getEstado().equals(Oferta.REGISTRADA) || o.getEstado().equals(Oferta.RECHAZADA) || o.getEstado().equals(Oferta.VENCIDA)) throw new ReglaNegocioException("Oferta no apta para este indicador de practica");
        double total = 0;
        for (Asignacion a : o.getAsignaciones()) if (a.isEntregaRegistrada()) total += a.getEntregada();
        return total/o.getCantidad()*100;
    }
    public boolean alerta(double porcentaje) { return porcentaje < 70; }
}
