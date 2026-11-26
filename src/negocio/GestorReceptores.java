package negocio;

import modelo.Receptor;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class GestorReceptores {
    private final Map<Integer, Receptor> registros = new LinkedHashMap<>();
    private final GestorDonantes zonas;

    public GestorReceptores(GestorDonantes zonas) { this.zonas = zonas; }

    public int registrar(String nombre, String contacto, String zona, double capacidad,
                         Set<String> categorias, List<Receptor.Franja> franjas) throws ReglaNegocioException {
        List<Receptor.Franja> ordenadas = validar(nombre, contacto, zona, capacidad, categorias, franjas);
        Receptor receptor = new Receptor(nombre, zona, capacidad, categorias.iterator().next(),
                ordenadas.get(0).inicio(), ordenadas.get(0).fin());
        actualizarDatos(receptor, nombre, contacto, zona, capacidad, categorias, ordenadas);
        int id = registros.size() + 1;
        registros.put(id, receptor);
        return id;
    }

    public void actualizar(int id, String nombre, String contacto, String zona, double capacidad,
                           Set<String> categorias, List<Receptor.Franja> franjas) throws ReglaNegocioException {
        Receptor receptor = consultar(id);
        actualizarDatos(receptor, nombre, contacto, zona, capacidad, categorias,
                validar(nombre, contacto, zona, capacidad, categorias, franjas));
    }

    public Receptor consultar(int id) throws ReglaNegocioException {
        Receptor receptor = registros.get(id);
        if (receptor == null) throw new ReglaNegocioException("Receptor no encontrado");
        return receptor;
    }

    public List<Receptor> listar() { return List.copyOf(registros.values()); }

    private List<Receptor.Franja> validar(String nombre, String contacto, String zona, double capacidad,
                                         Set<String> categorias, List<Receptor.Franja> franjas)
            throws ReglaNegocioException {
        if (nombre.isBlank() || contacto.isBlank() || categorias.isEmpty()
                || categorias.stream().anyMatch(String::isBlank) || franjas.isEmpty()) {
            throw new ReglaNegocioException("Nombre, contacto, categorías y franjas obligatorios");
        }
        zonas.verificarZona(zona);
        if (!Double.isFinite(capacidad) || capacidad <= 0) {
            throw new ReglaNegocioException("La capacidad debe ser mayor a cero");
        }
        List<Receptor.Franja> ordenadas = franjas.stream().sorted(
                Comparator.comparingInt(Receptor.Franja::inicio)).toList();
        int finAnterior = -1;
        for (Receptor.Franja franja : ordenadas) {
            if (franja.inicio() < 0 || franja.fin() > 1440 || franja.fin() <= franja.inicio()) {
                throw new ReglaNegocioException("Franja inválida");
            }
            if (franja.inicio() < finAnterior) throw new ReglaNegocioException("Las franjas se superponen");
            finAnterior = franja.fin();
        }
        return ordenadas;
    }

    private void actualizarDatos(Receptor receptor, String nombre, String contacto, String zona,
                                 double capacidad, Set<String> categorias, List<Receptor.Franja> franjas) {
        Set<String> normalizadas = categorias.stream().map(c -> c.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        receptor.actualizar(nombre.trim(), zona.trim(), contacto.trim(), capacidad, normalizadas, franjas);
    }
}
