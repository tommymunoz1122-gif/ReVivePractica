package modelo;

// Clase padre: comparte los datos comunes de donantes y receptores.
public abstract class Organizacion {
    private String nombre;
    private String zona;
    public Organizacion(String nombre, String zona) {
        this.nombre = nombre;
        this.zona = zona;
    }
    public String getNombre() { return nombre; }
    public String getZona() { return zona; }
    protected void actualizarDatos(String nombre, String zona) {
        this.nombre = nombre;
        this.zona = zona;
    }
    public abstract String getTipoOrganizacion();
}
