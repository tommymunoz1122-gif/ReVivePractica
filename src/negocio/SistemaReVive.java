package negocio;
import modelo.*;
import java.util.ArrayList;
import java.util.List;

public class SistemaReVive {
    public final GestorResponsables responsables = new GestorResponsables();
    public final GestorDonantes donantes = new GestorDonantes();
    public final GestorReceptores receptores = new GestorReceptores(donantes);
    public final GestorOfertas ofertas = new GestorOfertas();
    public final GestorParametros parametros = new GestorParametros();
    public final GestorEvaluacion evaluacion = new GestorEvaluacion(parametros);
    public final GestorAsignaciones asignaciones = new GestorAsignaciones(donantes, parametros);
    public final GestorLogistica logistica = new GestorLogistica();
    public final GestorIndicadores indicadores = new GestorIndicadores();
    private int ahora = 16*60;
    private Oferta oferta;
    private final List<Oferta> registroOfertas = new ArrayList<>();
    private Donante donante;
    private final java.util.Map<String, String> usuarios = new java.util.LinkedHashMap<>();
    private String usuario = "demo";
    public SistemaReVive() {
        usuarios.put("demo", "Coordinador demo");
        try {
            responsables.guardar("1710034065", "Evaluador demo", GestorResponsables.Funcion.EVALUADOR, true, false);
            responsables.guardar("1710034073", "Retiro demo", GestorResponsables.Funcion.RETIRO, true, false);
            responsables.guardar("1710034081", "Entrega demo", GestorResponsables.Funcion.ENTREGA, true, false);
            donantes.registrarZona("Centro");
            donantes.registrarZona("Norte");
            donantes.registrarZona("Sur");
            donantes.relacionar("Centro", "Norte");
            receptores.registrar("Comedor Centro", "Contacto demo", "Centro", 30,
                    java.util.Set.of("Pan"), List.of(new Receptor.Franja(16 * 60, 20 * 60)));
            receptores.registrar("Comedor Norte", "Contacto demo", "Norte", 10,
                    java.util.Set.of("Pan"), List.of(new Receptor.Franja(16 * 60, 19 * 60)));
            receptores.registrar("Fundacion Lacteos", "Contacto demo", "Sur", 50,
                    java.util.Set.of("Lacteos"), List.of(new Receptor.Franja(16 * 60, 20 * 60)));
            donante = donantes.registrar("Panaderia Demo", "1234567890001", "Panadería", "Contacto demo", "Centro");
        } catch (ReglaNegocioException e) {
            throw new IllegalStateException("Datos de demostración inválidos", e);
        }
    }
    public void seleccionarDonante(String ruc) throws ReglaNegocioException {
        Donante seleccionado = donantes.consultar(ruc);
        if (!seleccionado.isActivo()) throw new ReglaNegocioException("Donante inactivo");
        donante = seleccionado;
    }
    public void desactivarDonante(String ruc) throws ReglaNegocioException {
        donantes.desactivar(ruc, registroOfertas);
    }
    public void eliminarZona(String zona) throws ReglaNegocioException {
        donantes.eliminarZona(zona, receptores.listar().stream().map(Receptor::getZona).toList());
    }
    public void cambiarExpiracion(int minutos) throws ReglaNegocioException {
        parametros.cambiarExpiracion(minutos);
        registroOfertas.forEach(o -> ofertas.actualizarTiempo(o, ahora, minutos));
    }
    public String getUsuario() { return usuarios.get(usuario); }
    public List<String> listarUsuarios() {
        return usuarios.entrySet().stream().map(e -> e.getKey() + " | " + e.getValue()).toList();
    }
    public void registrarUsuario(String identificador, String nombre) throws ReglaNegocioException {
        if (!identificador.matches("[a-zA-Z0-9_.-]+") || nombre.isBlank()) {
            throw new ReglaNegocioException("Ingrese un identificador sin espacios y un nombre");
        }
        if (usuarios.putIfAbsent(identificador.toLowerCase(java.util.Locale.ROOT), nombre.strip()) != null) {
            throw new ReglaNegocioException("El usuario ya existe");
        }
    }
    public void seleccionarUsuario(String identificador) throws ReglaNegocioException {
        String clave = identificador.toLowerCase(java.util.Locale.ROOT);
        if (!usuarios.containsKey(clave)) throw new ReglaNegocioException("Usuario no encontrado");
        usuario = clave;
        registroOfertas.forEach(o -> o.identificarOperador(getUsuario()));
    }
    public Donante getDonanteSeleccionado() { return donante; }
    public int getAhora() { return ahora; }
    public Oferta getOferta() { return oferta; }
    public List<Receptor> getReceptores() { return receptores.listar(); }
    public void registrar(double kg, int minutos) throws ReglaNegocioException {
        registrar("Pan", "kg", kg, minutos, 240);
    }
    public void registrar(String categoria, String unidad, double cantidad, int minutos, int venceEn)
            throws ReglaNegocioException {
        registrar(categoria, categoria, unidad, cantidad, minutos, venceEn);
    }
    public void registrar(String producto, String categoria, String unidad, double cantidad, int minutos, int venceEn)
            throws ReglaNegocioException {
        Oferta nueva = ofertas.registrar(donante,
                parametros.verificar(GestorParametros.Catalogo.CATEGORIA, categoria),
                parametros.verificar(GestorParametros.Catalogo.UNIDAD, unidad), cantidad,
                ahora, Math.addExact(ahora, minutos), Math.addExact(ahora, venceEn));
        nueva.nombrarProducto(producto);
        nueva.identificarOperador(getUsuario());
        nueva.identificar(registroOfertas.size() + 1);
        nueva.registrarEvento("Oferta registrada: " + nueva.getProducto(), ahora);
        registroOfertas.add(nueva);
        oferta = nueva;
    }
    public List<Oferta> listarOfertas() { return List.copyOf(registroOfertas); }
    public void seleccionarOferta(int numero) throws ReglaNegocioException {
        if (numero < 1 || numero > registroOfertas.size()) {
            throw new ReglaNegocioException("Oferta no encontrada");
        }
        oferta = registroOfertas.get(numero - 1);
    }
    public void avanzar(int minutos) throws ReglaNegocioException {
        if (minutos <= 0 || minutos > 1440) throw new ReglaNegocioException("Minutos invalidos");
        ahora += minutos;
        for (Oferta registrada : registroOfertas) {
            ofertas.actualizarTiempo(registrada, ahora, parametros.getExpiracion());
        }
    }
}
