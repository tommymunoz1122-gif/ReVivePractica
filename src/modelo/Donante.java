package modelo;

public class Donante extends Organizacion {
    private final String ruc;
    public Donante(String nombre, String zona, String ruc) {
        super(nombre, zona);
        this.ruc = ruc;
    }
    public String getRuc() { return ruc; }
    @Override
    public String getTipoOrganizacion() { return "Donante"; }
}
