package modelo;

public class Donante extends Organizacion {
    private final String ruc;
    private String tipo;
    private String contacto;
    private boolean activo = true;
    public Donante(String nombre, String zona, String ruc) {
        this(nombre, zona, ruc, "", "");
    }
    public Donante(String nombre, String zona, String ruc, String tipo, String contacto) {
        super(nombre, zona);
        this.ruc = ruc;
        this.tipo = tipo;
        this.contacto = contacto;
    }
    public String getRuc() { return ruc; }
    public String getTipo() { return tipo; }
    public String getContacto() { return contacto; }
    public boolean isActivo() { return activo; }
    public void desactivar() { activo = false; }
    public void actualizar(String nombre, String zona, String tipo, String contacto) {
        actualizarDatos(nombre, zona);
        this.tipo = tipo;
        this.contacto = contacto;
    }
    @Override
    public String getTipoOrganizacion() { return "Donante"; }
}
