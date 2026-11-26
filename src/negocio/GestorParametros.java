package negocio;
public class GestorParametros {
    private double tolerancia = 5;
    private int expiracion = 30;
    public double getTolerancia() { return tolerancia; }
    public int getExpiracion() { return expiracion; }
    public void cambiarTolerancia(double valor) throws ReglaNegocioException {
        if (!Double.isFinite(valor) || valor < 0 || valor > 100) throw new ReglaNegocioException("Tolerancia invalida");
        tolerancia = valor;
    }
}
