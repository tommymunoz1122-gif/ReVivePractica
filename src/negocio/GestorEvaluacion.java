package negocio;
import modelo.Oferta;

public class GestorEvaluacion {
    private final GestorParametros parametros;
    public GestorEvaluacion() { this(new GestorParametros()); }
    public GestorEvaluacion(GestorParametros parametros) { this.parametros = parametros; }
    // M2: todas las condiciones obligatorias deben cumplirse.
    public void evaluar(Oferta o, boolean empaque, boolean etiqueta, boolean temperatura, int ahora) throws ReglaNegocioException {
        evaluarConNombre(o, empaque, etiqueta, temperatura, ahora, "Evaluador", false);
    }

    private void evaluarConNombre(Oferta oferta, boolean empaque, boolean etiqueta, boolean temperatura,
                                  int ahora, String nombre, boolean reevaluar) throws ReglaNegocioException {
        verificarEvaluable(oferta, ahora, reevaluar);
        java.util.List<String> fallas = new java.util.ArrayList<>();
        if (!empaque) fallas.add("empaque dañado");
        if (!etiqueta) fallas.add("etiqueta sin fecha de caducidad");
        if (esPerecible(oferta) && !temperatura) fallas.add("temperatura inadecuada");
        oferta.cambiarEstado(fallas.isEmpty() ? Oferta.EVALUADA : Oferta.RECHAZADA, ahora, nombre);
        if (!fallas.isEmpty()) {
            oferta.registrarEvento("Motivo de rechazo: " + String.join(", ", fallas), ahora, nombre);
        }
    }
    public void evaluar(Oferta oferta, GestorResponsables.Responsable responsable,
                        boolean empaque, boolean etiqueta, boolean temperatura, int ahora)
            throws ReglaNegocioException {
        evaluar(oferta, responsable, empaque, etiqueta, temperatura, ahora, false);
    }

    public void verificarEvaluable(Oferta oferta, int ahora, boolean reevaluar) throws ReglaNegocioException {
        if (oferta == null) throw new ReglaNegocioException("Seleccione una oferta");
        if (ahora >= oferta.getCaducidad()) throw new ReglaNegocioException("El alimento ha caducado");
        if (ahora >= oferta.getLimite()) throw new ReglaNegocioException("El plazo de retiro venció");
        String estado = oferta.getEstado();
        if (Oferta.REGISTRADA.equals(estado) && !reevaluar) return;
        if (!reevaluar || !(Oferta.EVALUADA.equals(estado) || Oferta.RECHAZADA.equals(estado))) {
            throw new ReglaNegocioException("No se puede evaluar una oferta en estado " + estado);
        }
        if (oferta.calcularComprometido() > 0) {
            throw new ReglaNegocioException("Resuelva las asignaciones vigentes antes de reevaluar");
        }
    }

    public void evaluar(Oferta oferta, GestorResponsables.Responsable responsable,
                        boolean empaque, boolean etiqueta, boolean temperatura, int ahora, boolean reevaluar)
            throws ReglaNegocioException {
        if (responsable == null || !responsable.disponible()
                || responsable.funcion() != GestorResponsables.Funcion.EVALUADOR) {
            throw new ReglaNegocioException("Se requiere un evaluador disponible");
        }
        evaluarConNombre(oferta, empaque, etiqueta, temperatura, ahora, responsable.nombre(), reevaluar);
        oferta.registrarEvento((reevaluar ? "Reevaluación" : "Evaluación") + " | " + oferta.getEstado()
                + " | Empaque: " + empaque + " | Etiqueta: " + etiqueta
                + " | Temperatura: " + (esPerecible(oferta) ? temperatura : "no aplica"), ahora, responsable.nombre());
    }
    public java.util.List<Oferta> ordenadas(java.util.List<Oferta> ofertas, int ahora) {
        java.util.List<String> niveles = java.util.List.of("Critica", "Alta", "Media", "Baja");
        return ofertas.stream().filter(o -> asignable(o, ahora)).sorted(
                java.util.Comparator.<Oferta>comparingInt(o -> niveles.indexOf(prioridad(o, ahora)))
                        .thenComparingInt(Oferta::getLimite)).toList();
    }
    public boolean esPerecible(Oferta o) { return o.getCategoria().equalsIgnoreCase("Lacteos") || o.getCategoria().equalsIgnoreCase("Preparados"); }
    public String prioridad(Oferta o, int ahora) {
        int minutos = o.getLimite() - ahora;
        if (minutos <= 0) return "Vencida";
        int nivel;
        var umbrales = parametros.getUmbrales();
        if (minutos < umbrales.critica()) nivel = 0;
        else if (minutos <= umbrales.alta()) nivel = 1;
        else if (minutos <= umbrales.media()) nivel = 2;
        else nivel = 3;
        if (esPerecible(o)) nivel = Math.max(0, nivel - 1);
        return new String[]{"Critica", "Alta", "Media", "Baja"}[nivel];
    }
    public boolean asignable(Oferta o, int ahora) {
        return o != null && (o.getEstado().equals(Oferta.EVALUADA) || o.getEstado().equals(Oferta.PARCIAL)) && o.calcularDisponible() > 0 && ahora < o.getLimite();
    }
}
