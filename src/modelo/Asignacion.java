package modelo;

public class Asignacion {
    private final Receptor receptor;
    private final double cantidad;
    private final int creada;
    private String estado = "Propuesta";
    private double recogida, entregada;
    private int horaRetiro = -1;
    private boolean retiroCompleto, entregaRegistrada, incidenteAbierto;
    private String resolucion = "";
    public Asignacion(Receptor receptor, double cantidad, int creada) { this.receptor = receptor; this.cantidad = cantidad; this.creada = creada; }
    public Receptor getReceptor() { return receptor; }
    public double getCantidad() { return cantidad; }
    public int getCreada() { return creada; }
    public String getEstado() { return estado; }
    public double getRecogida() { return recogida; }
    public double getEntregada() { return entregada; }
    public int getHoraRetiro() { return horaRetiro; }
    public boolean isRetiroCompleto() { return retiroCompleto; }
    public boolean isEntregaRegistrada() { return entregaRegistrada; }
    public boolean isIncidenteAbierto() { return incidenteAbierto; }
    public String getResolucion() { return resolucion; }
    public boolean reservaAlimentos() { return !estado.equals("Expirada") && !estado.equals("Cancelada") && !estado.equals("Rechazada"); }
    public void cambiarEstado(String estado) { this.estado = estado; }
    public void programar(int hora) { horaRetiro = hora; }
    public void recoger(double kg) { recogida = kg; retiroCompleto = true; }
    public void entregar(double kg) { entregada = kg; entregaRegistrada = true; }
    public void abrirIncidente() { incidenteAbierto = true; receptor.registrarIncidente(); }
    public void resolver(String texto) { resolucion = texto; incidenteAbierto = false; }
}
