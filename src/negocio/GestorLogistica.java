package negocio;
import modelo.*;
import java.util.ArrayList;
import java.util.List;

public class GestorLogistica {
    private final List<Asignacion> agenda = new ArrayList<>();

    public void programar(Oferta oferta, Asignacion asignacion, int hora, int ahora)
            throws ReglaNegocioException {
        programar(oferta, asignacion, hora, ahora, "Retiro demo");
    }

    public synchronized void programar(Oferta oferta, Asignacion asignacion, int hora, int ahora,
                                        String responsable) throws ReglaNegocioException {
        verificarAsignacion(oferta, asignacion);
        if (!asignacion.getEstado().equals("Confirmada") || hora < ahora || hora > oferta.getLimite()
                || asignacion.getHoraRetiro() >= 0) {
            throw new ReglaNegocioException("Retiro no permitido");
        }
        for (Asignacion anterior : agenda) {
            if (anterior.getEstado().equals("Cancelada")) continue;
            int inicio = anterior.getHoraRetiro();
            if (responsable.equals(anterior.getResponsableRetiro())
                    && hora < inicio + 60 && inicio < hora + 60) {
                throw new ReglaNegocioException("El responsable ya tiene un retiro en ese horario");
            }
        }
        asignacion.programar(hora, responsable);
        agenda.add(asignacion);
        oferta.registrarEvento("Retiro programado por " + responsable + " para minuto " + hora, ahora, responsable);
    }

    public void retirar(Oferta o, Asignacion a, double kg, int ahora) throws ReglaNegocioException {
        verificarAsignacion(o, a);
        if (!a.getEstado().equals("Confirmada") || a.getHoraRetiro() < 0 || ahora < a.getHoraRetiro()
                || ahora > o.getLimite() || a.isRetiroCompleto() || !Double.isFinite(kg)
                || kg < 0 || kg > a.getCantidad()) {
            throw new ReglaNegocioException("Retiro inválido");
        }
        a.recoger(kg);
        o.registrarEvento("Retiro por " + a.getResponsableRetiro() + ": " + kg + " " + o.getUnidad(), ahora, a.getResponsableRetiro());
    }

    public void entregar(Oferta o, Asignacion a, double kg, int ahora, double tolerancia)
            throws ReglaNegocioException {
        entregar(o, a, kg, "", "Entrega demo", ahora, tolerancia);
    }

    public void entregar(Oferta o, Asignacion a, double kg, String rechazo, String responsable,
                         int ahora, double tolerancia) throws ReglaNegocioException {
        verificarAsignacion(o, a);
        boolean rechazada = !rechazo.isBlank();
        if (!a.getEstado().equals("Confirmada") || !a.isRetiroCompleto() || a.isEntregaRegistrada()
                || !Double.isFinite(kg) || kg < 0 || kg > a.getRecogida() || (rechazada && kg != 0)) {
            throw new ReglaNegocioException("Entrega inválida");
        }
        String estado = rechazada ? "Rechazada" : kg == a.getRecogida() ? "Entregada" : "Entregada parcial";
        a.entregar(kg, estado, ahora);
        if (o.getUnidad().equalsIgnoreCase("kg")) a.getReceptor().registrarEntrega(kg, ahora);
        o.registrarEvento(estado + " por " + responsable + ": " + kg + " " + o.getUnidad()
                + (rechazada ? " | " + rechazo : ""), ahora, responsable);
        if (porcentajeMerma(a) > tolerancia) {
            registrarIncidente(o, a, Incidente.Tipo.DIFERENCIA_DE_CANTIDAD, "Superó la tolerancia", ahora);
        }
    }

    public void registrarIncidente(Oferta oferta, Asignacion asignacion, Incidente.Tipo tipo,
                                   String descripcion, int ahora) throws ReglaNegocioException {
        verificarAsignacion(oferta, asignacion);
        if (!asignacion.getEstado().equals("Confirmada") || tipo == null || descripcion.isBlank()) {
            throw new ReglaNegocioException("La asignación debe estar confirmada y el incidente requiere tipo y descripción");
        }
        asignacion.abrirIncidente(tipo, descripcion, ahora);
        oferta.registrarEvento("Incidente abierto: " + tipo + " | " + descripcion, ahora);
    }

    private void verificarAsignacion(Oferta oferta, Asignacion asignacion) throws ReglaNegocioException {
        if (!oferta.getAsignaciones().contains(asignacion)) {
            throw new ReglaNegocioException("La asignación no pertenece a la oferta");
        }
    }

    public double mermaRetiro(Asignacion a) { return a.getCantidad()-a.getRecogida(); }
    public double mermaEntrega(Asignacion a) { return a.getRecogida()-a.getEntregada(); }
    public double porcentajeMerma(Asignacion a) { return (a.getCantidad()-a.getEntregada())/a.getCantidad()*100; }
    public void resolver(Oferta o, Asignacion a, String motivo, int ahora) throws ReglaNegocioException {
        Incidente incidente = a.getIncidentes().stream().filter(Incidente::abierto).findFirst()
                .orElseThrow(() -> new ReglaNegocioException("No hay incidentes abiertos"));
        resolver(o, a, a.getIncidentes().indexOf(incidente) + 1, motivo, ahora);
    }

    public void resolver(Oferta o, Asignacion a, int numero, String motivo, int ahora)
            throws ReglaNegocioException {
        verificarAsignacion(o, a);
        if (numero < 1 || numero > a.getIncidentes().size() || motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Seleccione un incidente y escriba la resolución");
        }
        Incidente incidente = a.getIncidentes().get(numero - 1);
        if (!incidente.abierto()) throw new ReglaNegocioException("Incidente ya cerrado");
        incidente.cerrar(motivo, ahora);
        o.registrarEvento("Incidente resuelto: " + incidente.tipo() + " | " + motivo, ahora);
    }

    public void cerrar(Oferta o, Asignacion a, int ahora, double tolerancia) throws ReglaNegocioException {
        verificarAsignacion(o, a);
        if (!a.isEntregaRegistrada() || a.isIncidenteAbierto() || !a.getEstado().equals("Confirmada")) throw new ReglaNegocioException("No se puede cerrar: falta entrega o existe incidente abierto");
        a.cambiarEstado(porcentajeMerma(a)>tolerancia?"Cerrada con diferencia":"Cerrada conforme");
        o.registrarEvento("Asignación " + a.getEstado(), ahora);
        GestorOfertas.cerrarSiTerminada(o, ahora);
    }
}
