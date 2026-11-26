package negocio;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GestorParametros {
    public enum Catalogo { CATEGORIA, UNIDAD }
    public record Umbrales(int critica, int alta, int media) {}
    public record Pesos(int zona, int capacidad, int horario, int historial) {}
    public record Cambio(ZonedDateTime fecha, String campo, String anterior, String nuevo) {}

    private double tolerancia = 5;
    private int expiracion = 30;
    private Umbrales umbrales = new Umbrales(120, 240, 480);
    private Pesos pesos = new Pesos(40, 30, 20, 10);
    private final Map<String, String> categorias = new LinkedHashMap<>();
    private final Map<String, String> unidades = new LinkedHashMap<>();
    private final List<Cambio> historial = new ArrayList<>();

    public GestorParametros() {
        for (String categoria : List.of("Pan", "Lacteos", "Preparados", "Fruta", "Verduras")) {
            categorias.put(clave(categoria), categoria);
        }
        for (String unidad : List.of("kg", "litros", "unidades")) unidades.put(clave(unidad), unidad);
    }
    public double getTolerancia() { return tolerancia; }
    public int getExpiracion() { return expiracion; }
    public Umbrales getUmbrales() { return umbrales; }
    public Pesos getPesos() { return pesos; }
    public List<Cambio> historial() { return List.copyOf(historial); }
    public List<String> listar(Catalogo catalogo) { return List.copyOf(elementos(catalogo).values()); }
    public String verificar(Catalogo catalogo, String nombre) throws ReglaNegocioException {
        String valor = elementos(catalogo).get(clave(nombre));
        if (valor == null) throw new ReglaNegocioException("Elemento no registrado: " + nombre);
        return valor;
    }
    public void agregar(Catalogo catalogo, String nombre) throws ReglaNegocioException {
        if (clave(nombre).isEmpty() || elementos(catalogo).containsKey(clave(nombre))) {
            throw new ReglaNegocioException("Nombre vacío o duplicado");
        }
        elementos(catalogo).put(clave(nombre), nombre.trim());
        anotar(catalogo.toString(), "", nombre.trim());
    }
    public void cambiarUmbrales(int critica, int alta, int media) throws ReglaNegocioException {
        if (critica <= 0 || critica >= alta || alta >= media) {
            throw new ReglaNegocioException("Los umbrales deben ser positivos y crecientes");
        }
        Umbrales nuevo = new Umbrales(critica, alta, media);
        anotar("Umbrales en minutos", umbrales, nuevo);
        umbrales = nuevo;
    }
    public void cambiarPesos(int zona, int capacidad, int horario, int historial)
            throws ReglaNegocioException {
        if (Math.min(Math.min(zona, capacidad), Math.min(horario, historial)) < 0
                || (long) zona + capacidad + horario + historial != 100) {
            throw new ReglaNegocioException("Los pesos deben ser no negativos y sumar 100");
        }
        Pesos nuevo = new Pesos(zona, capacidad, horario, historial);
        anotar("Pesos", pesos, nuevo);
        this.pesos = nuevo;
    }
    public void cambiarTolerancia(double valor) throws ReglaNegocioException {
        if (!Double.isFinite(valor) || valor < 0 || valor > 100) {
            throw new ReglaNegocioException("Tolerancia inválida");
        }
        anotar("Tolerancia", tolerancia, valor);
        tolerancia = valor;
    }
    public void cambiarExpiracion(int valor) throws ReglaNegocioException {
        if (valor <= 0) throw new ReglaNegocioException("La expiración debe ser positiva");
        anotar("Expiración en minutos", expiracion, valor);
        expiracion = valor;
    }
    private Map<String, String> elementos(Catalogo catalogo) {
        return catalogo == Catalogo.CATEGORIA ? categorias : unidades;
    }
    private static String clave(String valor) { return valor.trim().toLowerCase(Locale.ROOT); }
    private void anotar(String campo, Object anterior, Object nuevo) {
        historial.add(new Cambio(ZonedDateTime.now(java.time.ZoneId.of("America/Guayaquil")),
                campo, anterior.toString(), nuevo.toString()));
    }
}
