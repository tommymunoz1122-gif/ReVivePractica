package negocio;
import modelo.*;

public class GestorOfertas {
    // M1: el gestor valida antes de crear el objeto.
    public Oferta registrar(Donante d, String categoria, double kg, int ahora, int limite, int caducidad) throws ReglaNegocioException {
        return registrar(d, categoria, "kg", kg, ahora, limite, caducidad);
    }

    public Oferta registrar(Donante donante, String categoria, String unidad, double cantidad,
                            int ahora, int limite, int caducidad) throws ReglaNegocioException {
        validar(donante, categoria, unidad, cantidad, ahora, limite, caducidad);
        Oferta oferta = new Oferta(donante, categoria, cantidad, limite, ahora);
        oferta.actualizarDatos(categoria, unidad, cantidad, limite, caducidad);
        return oferta;
    }

    public void editar(Oferta oferta, String categoria, String unidad, double cantidad,
                       int ahora, int limite, int caducidad) throws ReglaNegocioException {
        if (!Oferta.REGISTRADA.equals(oferta.getEstado()) || ahora >= oferta.getLimite()) {
            throw new ReglaNegocioException("Solo se editan ofertas registradas y no vencidas");
        }
        validar(oferta.getDonante(), categoria, unidad, cantidad, oferta.getRegistrada(), limite, caducidad);
        if (limite <= ahora) throw new ReglaNegocioException("Hora límite agotada");
        oferta.actualizarDatos(categoria, unidad, cantidad, limite, caducidad);
        oferta.registrarEvento("Datos de la oferta actualizados", ahora);
    }

    public void cancelar(Oferta oferta, int ahora) throws ReglaNegocioException {
        if (!oferta.estaActiva() || oferta.getAsignaciones().stream().anyMatch(a ->
                a.getEstado().equals("Confirmada") || a.getEstado().startsWith("Cerrada"))) {
            throw new ReglaNegocioException("No se puede cancelar la oferta");
        }
        for (Asignacion a : oferta.getAsignaciones()) {
            if (a.getEstado().equals("Propuesta")) a.cambiarEstado("Cancelada");
        }
        oferta.cambiarEstado(Oferta.CANCELADA, ahora);
    }

    private void validar(Donante donante, String categoria, String unidad, double cantidad,
                         int registro, int limite, int caducidad) throws ReglaNegocioException {
        if (donante == null || !donante.isActivo() || categoria == null || categoria.isBlank()
                || unidad == null || unidad.isBlank()) {
            throw new ReglaNegocioException("Donante activo, categoría y unidad son obligatorios");
        }
        if (!donante.getRuc().matches("[0-9]{13}")) {
            throw new ReglaNegocioException("RUC debe tener 13 dígitos");
        }
        if (!Double.isFinite(cantidad) || cantidad <= 0) {
            throw new ReglaNegocioException("Cantidad debe ser positiva");
        }
        if ((long) limite - registro < 30 || limite > caducidad) {
            throw new ReglaNegocioException("Hora límite inválida");
        }
    }
    public void actualizarTiempo(Oferta o, int ahora, int expiracion) {
        if (o == null) return;
        for (Asignacion a : o.getAsignaciones()) {
            if (a.getEstado().equals("Propuesta") && (ahora - a.getCreada() >= expiracion || ahora >= o.getLimite())) {
                a.cambiarEstado("Expirada"); o.registrarEvento("Propuesta expirada", ahora);
            }
        }
        boolean confirmada = false;
        for (Asignacion a : o.getAsignaciones()) if (a.getEstado().equals("Confirmada") || a.getEstado().startsWith("Cerrada")) confirmada = true;
        if (ahora >= o.getLimite() && !confirmada && o.estaActiva()) {
            o.cambiarEstado(Oferta.VENCIDA, ahora, "Sistema ReVive");
        }
        cerrarSiTerminada(o, ahora);
    }

    public static void cerrarSiTerminada(Oferta oferta, int ahora) {
        var vigentes = oferta.getAsignaciones().stream().filter(Asignacion::reservaAlimentos).toList();
        if (!vigentes.isEmpty() && vigentes.stream().allMatch(a -> a.getEstado().startsWith("Cerrada"))) {
            oferta.cambiarEstado(Oferta.CERRADA, ahora);
        }
    }
}
