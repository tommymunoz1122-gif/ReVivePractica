package negocio;

import modelo.Donante;
import modelo.Oferta;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class GestorDonantes {
    private final Map<String, Set<String>> zonas = new LinkedHashMap<>();
    private final Map<String, Donante> donantes = new LinkedHashMap<>();

    public void registrarZona(String nombre) throws ReglaNegocioException {
        String zona = clave(nombre);
        if (zona.isEmpty() || zonas.containsKey(zona)) {
            throw new ReglaNegocioException("Zona vacía o ya registrada");
        }
        zonas.put(zona, new LinkedHashSet<>());
    }

    public void relacionar(String primera, String segunda) throws ReglaNegocioException {
        String a = verificarZona(primera);
        String b = verificarZona(segunda);
        if (a.equals(b)) throw new ReglaNegocioException("Una zona no puede ser adyacente a sí misma");
        zonas.get(a).add(b);
        zonas.get(b).add(a);
    }

    public boolean adyacentes(String primera, String segunda) {
        return zonas.getOrDefault(clave(primera), Set.of()).contains(clave(segunda));
    }

    public List<String> zonas() {
        return List.copyOf(zonas.keySet());
    }

    public void eliminarZona(String nombre, Collection<String> zonasReceptores) throws ReglaNegocioException {
        String zona = verificarZona(nombre);
        boolean tieneDonantes = donantes.values().stream().anyMatch(d -> clave(d.getZona()).equals(zona));
        boolean tieneReceptores = zonasReceptores.stream().anyMatch(z -> clave(z).equals(zona));
        if (tieneDonantes || tieneReceptores) throw new ReglaNegocioException("La zona está en uso");
        zonas.remove(zona);
        zonas.values().forEach(vecinas -> vecinas.remove(zona));
    }

    public String verificarZona(String nombre) throws ReglaNegocioException {
        String zona = clave(nombre);
        if (!zonas.containsKey(zona)) throw new ReglaNegocioException("La zona no existe");
        return zona;
    }

    public Donante registrar(String nombre, String ruc, String tipo, String contacto, String zona)
            throws ReglaNegocioException {
        validarDatos(nombre, ruc, tipo, contacto, zona);
        if (donantes.containsKey(ruc)) throw new ReglaNegocioException("RUC repetido");
        Donante donante = new Donante(nombre.trim(), zona.trim(), ruc, tipo.trim(), contacto.trim());
        donantes.put(ruc, donante);
        return donante;
    }

    public void actualizar(String ruc, String nombre, String tipo, String contacto, String zona)
            throws ReglaNegocioException {
        Donante donante = consultar(ruc);
        validarDatos(nombre, ruc, tipo, contacto, zona);
        donante.actualizar(nombre.trim(), zona.trim(), tipo.trim(), contacto.trim());
    }

    public Donante consultar(String ruc) throws ReglaNegocioException {
        Donante donante = donantes.get(ruc);
        if (donante == null) throw new ReglaNegocioException("Donante no encontrado");
        return donante;
    }

    public List<Donante> listar() {
        return List.copyOf(donantes.values());
    }

    public void desactivar(String ruc, Collection<Oferta> ofertas) throws ReglaNegocioException {
        Donante donante = consultar(ruc);
        boolean tieneOfertaActiva = ofertas.stream().anyMatch(o -> o.getDonante() == donante && o.estaActiva());
        if (tieneOfertaActiva) throw new ReglaNegocioException("El donante tiene ofertas activas");
        donante.desactivar();
    }

    private void validarDatos(String nombre, String ruc, String tipo, String contacto, String zona)
            throws ReglaNegocioException {
        if (ruc == null || !ruc.matches("[0-9]{13}")) {
            throw new ReglaNegocioException("El RUC debe tener 13 dígitos");
        }
        if (clave(nombre).isEmpty() || clave(tipo).isEmpty() || clave(contacto).isEmpty()) {
            throw new ReglaNegocioException("Nombre, tipo y contacto son obligatorios");
        }
        verificarZona(zona);
    }

    private static String clave(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }
}
