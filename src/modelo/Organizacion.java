package modelo;

// Clase padre: comparte los datos comunes de donantes y receptores.
public abstract class Organizacion {
    private final String nombre;
    private final String zona;
    public Organizacion(String nombre, String zona) {
        this.nombre = nombre;
        this.zona = zona;
    }
    public String getNombre() { return nombre; }
    public String getZona() { return zona; }
    public abstract String getTipoOrganizacion();
}
