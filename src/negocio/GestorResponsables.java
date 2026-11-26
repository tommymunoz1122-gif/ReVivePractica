package negocio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GestorResponsables {
    public enum Funcion { EVALUADOR, RETIRO, ENTREGA }

    public record Responsable(String cedula, String nombre, Funcion funcion, boolean disponible) {}

    private final Map<String, Responsable> responsables = new LinkedHashMap<>();

    public void guardar(String cedula, String nombre, Funcion funcion, boolean disponible, boolean editar)
            throws ReglaNegocioException {
        if (!cedulaValida(cedula)) throw new ReglaNegocioException("Cédula inválida");
        if (nombre == null || nombre.isBlank() || funcion == null) {
            throw new ReglaNegocioException("Nombre y función obligatorios");
        }
        if (responsables.containsKey(cedula) != editar) {
            throw new ReglaNegocioException(editar ? "Responsable no encontrado" : "Cédula duplicada");
        }
        responsables.put(cedula, new Responsable(cedula, nombre.trim(), funcion, disponible));
    }

    public List<Responsable> listar() { return List.copyOf(responsables.values()); }

    public Responsable verificar(String cedula, Funcion funcion) throws ReglaNegocioException {
        Responsable responsable = responsables.get(cedula);
        if (responsable == null || responsable.funcion() != funcion || !responsable.disponible()) {
            throw new ReglaNegocioException("Se requiere un responsable disponible de función " + funcion);
        }
        return responsable;
    }

    private boolean cedulaValida(String numero) {
        if (numero == null || !numero.matches("[0-9]{10}")) return false;
        int provincia = Integer.parseInt(numero.substring(0, 2));
        if (provincia < 1 || provincia > 24 || numero.charAt(2) > '5') return false;
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int cifra = numero.charAt(i) - '0';
            int producto = i % 2 == 0 ? cifra * 2 : cifra;
            suma += producto > 9 ? producto - 9 : producto;
        }
        return (10 - suma % 10) % 10 == numero.charAt(9) - '0';
    }
}
