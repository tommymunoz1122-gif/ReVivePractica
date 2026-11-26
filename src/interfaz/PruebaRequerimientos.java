package interfaz;

import modelo.Asignacion;
import modelo.Incidente;
import modelo.Oferta;
import modelo.Receptor;
import negocio.GestorParametros;
import negocio.GestorResponsables;
import negocio.ReglaNegocioException;
import negocio.SistemaReVive;

import java.util.List;
import java.util.Set;

public class PruebaRequerimientos {
    private static int aprobados;

    public static void main(String[] args) throws ReglaNegocioException {
        SistemaReVive sistema = new SistemaReVive();
        int ahora = sistema.getAhora();

        sistema.donantes.registrarZona("Valle");
        sistema.donantes.relacionar("Valle", "Centro");
        falla(() -> sistema.donantes.relacionar("Valle", "Valle"));
        verificar("RF-02", sistema.donantes.adyacentes("Valle", "Centro")
                && sistema.donantes.adyacentes("Centro", "Valle"));

        String ruc = "1791234567001";
        var donante = sistema.donantes.registrar("Pan del Valle", ruc, "Panadería", "Ana", "Valle");
        falla(() -> sistema.donantes.registrar("Otro", ruc, "Panadería", "Ana", "Valle"));
        falla(() -> sistema.donantes.registrar("Otro", "123", "Panadería", "Ana", "Valle"));
        sistema.donantes.actualizar(ruc, "Pan del Valle", "Panadería", "Luis", "Valle");
        sistema.seleccionarDonante(ruc);
        sistema.registrar(20, 60);
        Oferta oferta = sistema.getOferta();
        falla(() -> sistema.desactivarDonante(ruc));
        falla(() -> sistema.eliminarZona("Valle"));
        verificar("RF-01", oferta.getDonante() == donante && donante.getContacto().equals("Luis"));

        falla(() -> sistema.registrar(20, 29));
        falla(() -> sistema.registrar("Pan", "kg", 20, 61, 60));
        sistema.registrar("Pan", "kg", 10, 90, 120);
        Oferta segunda = sistema.getOferta();
        sistema.ofertas.editar(segunda, "Pan", "kg", 15, ahora, ahora + 90, ahora + 120);
        sistema.ofertas.cancelar(segunda, ahora);
        verificar("RF-03", oferta.getNumero() != segunda.getNumero() && segunda.getCantidad() == 15
                && segunda.getEstado().equals(Oferta.CANCELADA));

        var rol = GestorResponsables.Funcion.EVALUADOR;
        falla(() -> sistema.responsables.guardar("1710034060", "Ana", rol, true, false));
        falla(() -> sistema.responsables.guardar("1710034065", "Ana", rol, true, false));
        sistema.responsables.guardar("1710034065", "Ana", rol, true, true);
        var evaluador = sistema.responsables.verificar("1710034065", rol);
        verificar("RF-05", evaluador.nombre().equals("Ana"));
        verificar("RF-08", !sistema.evaluacion.asignable(oferta, ahora));

        var retiro = sistema.responsables.verificar("1710034073", GestorResponsables.Funcion.RETIRO);
        falla(() -> sistema.evaluacion.evaluar(oferta, retiro, true, true, true, ahora));
        sistema.evaluacion.evaluar(oferta, evaluador, true, true, true, ahora);
        falla(() -> sistema.ofertas.editar(oferta, "Pan", "kg", 25, ahora, ahora + 90, ahora + 120));
        sistema.registrar("Lacteos", "kg", 20, 180, 240);
        var leche = sistema.getOferta();
        sistema.evaluacion.evaluar(leche, evaluador, true, true, false, ahora);
        verificar("RF-06", oferta.fueEvaluadaApta() && leche.getEstado().equals(Oferta.RECHAZADA)
                && leche.getHistorial().stream().anyMatch(e -> e.contains("temperatura inadecuada")));
        verificar("RF-07", sistema.evaluacion.ordenadas(sistema.listarOfertas(), ahora).equals(List.of(oferta))
                && sistema.evaluacion.prioridad(oferta, ahora).equals("Critica"));

        var franja = new Receptor.Franja(960, 1200);
        falla(() -> sistema.receptores.registrar("Valle", "Eva", "Valle", 50, Set.of("Pan"),
                List.of(franja, new Receptor.Franja(1000, 1100))));
        int receptorId = sistema.receptores.registrar("Valle", "Eva", "Valle", 50, Set.of("Pan"), List.of(franja));
        Receptor receptor = sistema.receptores.consultar(receptorId);
        sistema.receptores.actualizar(receptorId, "Comedor Valle", "Eva", "Valle", 40,
                Set.of("Pan", "Fruta"), List.of(franja));
        receptor.activar(false);
        verificar("RF-09", !receptor.isActivo() && receptor.getNombre().equals("Comedor Valle"));
        verificar("RF-10", !sistema.asignaciones.ranking(oferta, sistema.getReceptores(), ahora).contains(receptor));
        receptor.activar(true);
        comprobar(sistema.asignaciones.ranking(oferta, sistema.getReceptores(), ahora).get(0) == receptor);
        verificar("RF-11", sistema.asignaciones.puntaje(oferta, receptor, ahora) == 100);

        Asignacion propuesta = sistema.asignaciones.proponer(oferta, receptor, 20, ahora);
        comprobar(oferta.calcularDisponible() == 0);
        sistema.asignaciones.rechazar(oferta, propuesta, ahora);
        Asignacion cancelada = confirmar(sistema, oferta, receptor, ahora);
        sistema.asignaciones.cancelar(oferta, cancelada, ahora);
        comprobar(receptor.getCapacidadRestante(ahora) == 40 && oferta.calcularDisponible() == 20);
        Asignacion asignacion = confirmar(sistema, oferta, receptor, ahora);
        verificar("RF-12", asignacion.getEstado().equals("Confirmada")
                && cancelada.getEstado().equals("Cancelada") && propuesta.getEstado().equals("Rechazada"));

        sistema.registrar(10, 60);
        Oferta vence = sistema.getOferta();
        sistema.evaluacion.evaluar(vence, evaluador, true, true, true, ahora);
        Asignacion expira = sistema.asignaciones.proponer(vence, receptor, 10, ahora);
        sistema.avanzar(30);
        comprobar(expira.getEstado().equals("Expirada") && vence.calcularDisponible() == 10);

        sistema.logistica.programar(oferta, asignacion, ahora + 40, ahora + 30, retiro.cedula());
        sistema.registrar(10, 60);
        Oferta cruce = sistema.getOferta();
        sistema.evaluacion.evaluar(cruce, evaluador, true, true, true, sistema.getAhora());
        Asignacion otra = confirmar(sistema, cruce, receptor, sistema.getAhora());
        falla(() -> sistema.logistica.programar(cruce, otra, ahora + 45, ahora + 30, retiro.cedula()));
        falla(() -> sistema.logistica.entregar(oferta, asignacion, 10, ahora + 30, 5));
        sistema.avanzar(10);
        falla(() -> sistema.logistica.retirar(oferta, asignacion, 21, sistema.getAhora()));
        sistema.logistica.retirar(oferta, asignacion, 19, sistema.getAhora());
        verificar("RF-13", asignacion.isRetiroCompleto() && asignacion.getRecogida() == 19);

        falla(() -> sistema.logistica.entregar(oferta, asignacion, 20, sistema.getAhora(), 5));
        sistema.logistica.entregar(oferta, asignacion, 18, "", "Entrega", sistema.getAhora(), 5);
        verificar("RF-14", asignacion.getEstadoEntrega().equals("Entregada parcial"));
        sistema.logistica.registrarIncidente(oferta, asignacion, Incidente.Tipo.RETRASO, "Tráfico", sistema.getAhora());
        sistema.logistica.registrarIncidente(oferta, asignacion, Incidente.Tipo.RETRASO, "Lluvia", sistema.getAhora());
        falla(() -> sistema.logistica.resolver(oferta, asignacion, 1, "", sistema.getAhora()));
        falla(() -> sistema.logistica.cerrar(oferta, asignacion, sistema.getAhora(), 5));
        for (int i = 1; i <= 3; i++) sistema.logistica.resolver(oferta, asignacion, i, "Revisado", sistema.getAhora());
        verificar("RF-15", asignacion.getIncidentes().size() == 3 && !asignacion.isIncidenteAbierto());
        sistema.logistica.cerrar(oferta, asignacion, sistema.getAhora(), 5);
        verificar("RF-16", sistema.logistica.mermaRetiro(asignacion) == 1
                && sistema.logistica.mermaEntrega(asignacion) == 1
                && sistema.logistica.porcentajeMerma(asignacion) == 10 && oferta.getEstado().equals(Oferta.CERRADA));

        falla(() -> sistema.parametros.cambiarPesos(20, 20, 20, 20));
        falla(() -> sistema.parametros.cambiarUmbrales(120, 90, 480));
        sistema.parametros.cambiarPesos(30, 40, 20, 10);
        sistema.parametros.agregar(GestorParametros.Catalogo.CATEGORIA, "Verdura fresca");
        verificar("RF-17", sistema.parametros.historial().size() == 2
                && sistema.parametros.getPesos().capacidad() == 40);
        sistema.avanzar(20);
        verificar("RF-04", vence.getEstado().equals(Oferta.VENCIDA) && vence.calcularDisponible() == 10);
        var reporte = sistema.indicadores.reporte(sistema.listarOfertas(), ahora, sistema.getAhora(), "Valle");
        verificar("RF-18", reporte.entregados() == 18 && reporte.ofrecidosAptos() == 40
                && reporte.aprovechamiento() == 45 && reporte.tasaVencimiento() == 20
                && sistema.indicadores.alerta(reporte.aprovechamiento()));
        var incidentes = sistema.indicadores.informeIncidentes(sistema.listarOfertas());
        verificar("RF-19", incidentes.size() == 2
                && incidentes.values().stream().mapToInt(g -> g.frecuencia()).sum() == 3
                && receptor.incidentesRecientes(sistema.getAhora()) == 3);
        verificar("RF-20", oferta.getHistorial().get(0).contains("15/10/2026 16:00")
                && oferta.getHistorial().stream().anyMatch(e -> e.contains("Ana") && e.contains("Evaluada"))
                && oferta.getHistorial().get(oferta.getHistorial().size() - 1).contains("-> Cerrada"));

        System.out.println("Requisitos con casos de prueba aprobados: " + aprobados);
    }

    private static Asignacion confirmar(SistemaReVive s, Oferta o, Receptor r, int ahora)
            throws ReglaNegocioException {
        Asignacion a = s.asignaciones.proponer(o, r, o.calcularDisponible(), ahora);
        s.asignaciones.confirmar(o, a, ahora, s.parametros.getExpiracion());
        return a;
    }

    private static void verificar(String requisito, boolean condicion) {
        if (!condicion) throw new AssertionError("Falló " + requisito);
        aprobados++;
        System.out.println("OK " + requisito);
    }

    private static void comprobar(boolean condicion) {
        if (!condicion) throw new AssertionError("Resultado inesperado");
    }

    private static void falla(Accion accion) throws ReglaNegocioException {
        try {
            accion.ejecutar();
        } catch (ReglaNegocioException esperada) {
            return;
        }
        throw new AssertionError("La operación debía bloquearse");
    }

    @FunctionalInterface
    private interface Accion { void ejecutar() throws ReglaNegocioException; }
}
