package negocio;
import modelo.*;
import java.util.List;

public class SistemaReVive {
    public final GestorOfertas ofertas = new GestorOfertas();
    public final GestorEvaluacion evaluacion = new GestorEvaluacion();
    public final GestorAsignaciones asignaciones = new GestorAsignaciones();
    public final GestorLogistica logistica = new GestorLogistica();
    public final GestorParametros parametros = new GestorParametros();
    public final GestorIndicadores indicadores = new GestorIndicadores();
    private int ahora = 16*60;
    private Oferta oferta;
    private final Donante donante = new Donante("Panaderia Demo", "Centro", "1234567890001");
    private final List<Receptor> receptores = List.of(new Receptor("Comedor Centro", "Centro", 30, "Pan", 16*60, 20*60), new Receptor("Comedor Norte", "Norte", 10, "Pan", 16*60, 19*60), new Receptor("Fundacion Lacteos", "Sur", 50, "Lacteos", 16*60, 20*60));
    public int getAhora() { return ahora; }
    public Oferta getOferta() { return oferta; }
    public List<Receptor> getReceptores() { return receptores; }
    public void registrar(double kg, int minutos) throws ReglaNegocioException {
        if (oferta != null) throw new ReglaNegocioException("Esta practica admite una oferta por ejecucion");
        oferta = ofertas.registrar(donante,"Pan",kg,ahora,ahora+minutos,ahora+240);
    }
    public void avanzar(int minutos) throws ReglaNegocioException {
        if (minutos <= 0 || minutos > 1440) throw new ReglaNegocioException("Minutos invalidos");
        ahora += minutos; ofertas.actualizarTiempo(oferta, ahora, parametros.getExpiracion());
    }
}
