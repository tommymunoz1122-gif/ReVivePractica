package negocio;
import modelo.*;

public class GestorOfertas {
    // M1: el gestor valida antes de crear el objeto.
    public Oferta registrar(Donante d, String categoria, double kg, int ahora, int limite, int caducidad) throws ReglaNegocioException {
        if (d == null || categoria == null || categoria.isBlank()) throw new ReglaNegocioException("Datos obligatorios");
        if (!d.getRuc().matches("[0-9]{13}")) throw new ReglaNegocioException("RUC debe tener 13 digitos");
        if (!Double.isFinite(kg) || kg <= 0) throw new ReglaNegocioException("Cantidad debe ser positiva");
        if (limite - ahora < 30 || limite > caducidad) throw new ReglaNegocioException("Hora limite invalida");
        return new Oferta(d, categoria, kg, limite, ahora);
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
        if (ahora >= o.getLimite() && !confirmada && (o.getEstado().equals(Oferta.REGISTRADA) || o.getEstado().equals(Oferta.EVALUADA))) o.cambiarEstado(Oferta.VENCIDA, ahora);
    }
}
