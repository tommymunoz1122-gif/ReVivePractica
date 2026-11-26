package negocio;

import modelo.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GestorIndicadores {
    public record Reporte(double ofrecidosAptos, double entregados, double aprovechamiento,
                          double tasaVencimiento, double minutosPromedio) {}
    public record Grupo(int frecuencia, double porcentaje, double minutosPromedioResolucion) {}
    private record Registro(String zona, String receptor, Incidente incidente) {}

    public double aprovechamiento(Oferta o) throws ReglaNegocioException {
        if (!o.fueEvaluadaApta()) throw new ReglaNegocioException("La oferta no fue evaluada como apta");
        return entregado(o) / o.getCantidad() * 100;
    }

    public Reporte reporte(List<Oferta> ofertas, int desde, int hasta, String zona)
            throws ReglaNegocioException {
        if (desde > hasta) throw new ReglaNegocioException("Período inválido");
        List<Oferta> periodo = ofertas.stream().filter(o -> o.getRegistrada() >= desde
                && o.getRegistrada() <= hasta && (zona.isBlank() || zona.equalsIgnoreCase(o.getZona()))).toList();
        List<Oferta> aptasKg = periodo.stream().filter(o -> o.fueEvaluadaApta()
                && o.getUnidad().equalsIgnoreCase("kg")).toList();
        double ofrecidos = aptasKg.stream().mapToDouble(Oferta::getCantidad).sum();
        double entregados = aptasKg.stream().mapToDouble(this::entregado).sum();
        long vencidas = periodo.stream().filter(o -> o.getEstado().equals(Oferta.VENCIDA)).count();
        double promedio = periodo.stream().flatMap(o -> o.getAsignaciones().stream()
                .filter(a -> a.isEntregaRegistrada() && !a.getEstadoEntrega().equals("Rechazada"))
                .map(a -> a.getEntregadaEn() - o.getRegistrada())).mapToInt(Integer::intValue)
                .average().orElse(Double.NaN);
        return new Reporte(ofrecidos, entregados, ofrecidos == 0 ? Double.NaN : entregados / ofrecidos * 100,
                periodo.isEmpty() ? Double.NaN : 100.0 * vencidas / periodo.size(), promedio);
    }

    public Map<String, Grupo> informeIncidentes(List<Oferta> ofertas) {
        List<Registro> registros = ofertas.stream().flatMap(o -> o.getAsignaciones().stream()
                .flatMap(a -> a.getIncidentes().stream().map(i ->
                        new Registro(o.getZona(), a.getReceptor().getNombre(), i)))).toList();
        Map<String, List<Registro>> agrupados = new LinkedHashMap<>();
        for (Registro r : registros) {
            String grupo = r.incidente.tipo() + " | " + r.zona + " | " + r.receptor;
            agrupados.computeIfAbsent(grupo, k -> new java.util.ArrayList<>()).add(r);
        }
        Map<String, Grupo> resultado = new LinkedHashMap<>();
        agrupados.forEach((clave, grupo) -> {
            double promedio = grupo.stream().map(Registro::incidente).filter(i -> !i.abierto())
                    .mapToInt(i -> i.cerradoEn() - i.abiertoEn()).average().orElse(Double.NaN);
            resultado.put(clave, new Grupo(grupo.size(), 100.0 * grupo.size() / registros.size(), promedio));
        });
        return resultado;
    }

    private double entregado(Oferta oferta) {
        return oferta.getAsignaciones().stream().filter(Asignacion::isEntregaRegistrada)
                .mapToDouble(Asignacion::getEntregada).sum();
    }

    public boolean alerta(double porcentaje) { return porcentaje < 70; }
}
