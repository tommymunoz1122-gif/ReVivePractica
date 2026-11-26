package negocio;
import modelo.Oferta;

public class GestorEvaluacion {
    // M2: todas las condiciones obligatorias deben cumplirse.
    public void evaluar(Oferta o, boolean empaque, boolean etiqueta, boolean temperatura, int ahora) throws ReglaNegocioException {
        if (o == null || !o.getEstado().equals(Oferta.REGISTRADA) || ahora >= o.getLimite()) throw new ReglaNegocioException("Oferta no evaluable");
        boolean perecible = esPerecible(o);
        if (empaque && etiqueta && (!perecible || temperatura)) o.cambiarEstado(Oferta.EVALUADA, ahora);
        else o.cambiarEstado(Oferta.RECHAZADA, ahora);
    }
    public boolean esPerecible(Oferta o) { return o.getCategoria().equalsIgnoreCase("Lacteos") || o.getCategoria().equalsIgnoreCase("Preparados"); }
    public String prioridad(Oferta o, int ahora) {
        int minutos = o.getLimite() - ahora;
        if (minutos <= 0) return "Vencida";
        int nivel;
        if (minutos < 120) nivel = 0;
        else if (minutos <= 240) nivel = 1;
        else if (minutos <= 480) nivel = 2;
        else nivel = 3;
        if (esPerecible(o)) nivel = Math.max(0, nivel - 1);
        return new String[]{"Critica", "Alta", "Media", "Baja"}[nivel];
    }
    public boolean asignable(Oferta o, int ahora) {
        return o != null && (o.getEstado().equals(Oferta.EVALUADA) || o.getEstado().equals(Oferta.PARCIAL)) && o.calcularDisponible() > 0 && ahora < o.getLimite();
    }
}
