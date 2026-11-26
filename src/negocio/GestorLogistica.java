package negocio;
import modelo.*;

public class GestorLogistica {
    // M4: cantidades y orden de operaciones.
    public void programar(Oferta o, Asignacion a, int hora, int ahora) throws ReglaNegocioException {
        if (!a.getEstado().equals("Confirmada") || hora < ahora || hora > o.getLimite() || a.isRetiroCompleto()) throw new ReglaNegocioException("Retiro no permitido");
        a.programar(hora); o.registrarEvento("Retiro programado", ahora);
    }
    public void retirar(Oferta o, Asignacion a, double kg, int ahora) throws ReglaNegocioException {
        if (!a.getEstado().equals("Confirmada") || a.getHoraRetiro() < 0 || ahora < a.getHoraRetiro() || ahora > o.getLimite() || a.isRetiroCompleto() || !Double.isFinite(kg) || kg < 0 || kg > a.getCantidad()) throw new ReglaNegocioException("Retiro invalido");
        a.recoger(kg); o.registrarEvento("Retiro: " + kg + " kg", ahora);
    }
    public void entregar(Oferta o, Asignacion a, double kg, int ahora, double tolerancia) throws ReglaNegocioException {
        if (!a.isRetiroCompleto() || a.isEntregaRegistrada() || !Double.isFinite(kg) || kg < 0 || kg > a.getRecogida()) throw new ReglaNegocioException("Entrega invalida");
        a.entregar(kg); o.registrarEvento("Entrega: " + kg + " kg", ahora);
        if (porcentajeMerma(a) > tolerancia) { a.abrirIncidente(); o.registrarEvento("Incidente: diferencia de cantidad", ahora); }
    }
    public double mermaRetiro(Asignacion a) { return a.getCantidad()-a.getRecogida(); }
    public double mermaEntrega(Asignacion a) { return a.getRecogida()-a.getEntregada(); }
    public double porcentajeMerma(Asignacion a) { return (a.getCantidad()-a.getEntregada())/a.getCantidad()*100; }
    public void resolver(Oferta o, Asignacion a, String motivo, int ahora) throws ReglaNegocioException {
        if (!a.isIncidenteAbierto() || motivo == null || motivo.isBlank()) throw new ReglaNegocioException("Escriba una resolucion valida");
        a.resolver(motivo); o.registrarEvento("Incidente resuelto: " + motivo, ahora);
    }
    public void cerrar(Oferta o, Asignacion a, int ahora, double tolerancia) throws ReglaNegocioException {
        if (!a.isEntregaRegistrada() || a.isIncidenteAbierto() || !a.getEstado().equals("Confirmada")) throw new ReglaNegocioException("No se puede cerrar: falta entrega o existe incidente abierto");
        a.cambiarEstado(porcentajeMerma(a)>tolerancia?"Cerrada con diferencia":"Cerrada conforme");
        boolean todasCerradas = true;
        for (Asignacion x : o.getAsignaciones()) if (x.reservaAlimentos() && !x.getEstado().startsWith("Cerrada")) todasCerradas = false;
        if (todasCerradas && o.calcularDisponible() == 0) o.cambiarEstado(Oferta.CERRADA, ahora);
    }
}
