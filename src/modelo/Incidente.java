package modelo;

public final class Incidente {
    public enum Tipo {
        RETRASO, PRODUCTO_EN_MAL_ESTADO, RECEPTOR_AUSENTE, DIFERENCIA_DE_CANTIDAD
    }

    private final Tipo tipo;
    private final String descripcion;
    private final int abiertoEn;
    private Integer cerradoEn;
    private String resolucion;

    public Incidente(Tipo tipo, String descripcion, int abiertoEn) {
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.abiertoEn = abiertoEn;
    }
    public Tipo tipo() { return tipo; }
    public String descripcion() { return descripcion; }
    public int abiertoEn() { return abiertoEn; }
    public Integer cerradoEn() { return cerradoEn; }
    public String resolucion() { return resolucion; }
    public boolean abierto() { return cerradoEn == null; }
    public void cerrar(String motivo, int ahora) {
        resolucion = motivo;
        cerradoEn = ahora;
    }
}
