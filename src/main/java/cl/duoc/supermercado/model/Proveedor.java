package cl.duoc.supermercado.model;

public class Proveedor {

    private String rut;
    private String razonSocial;
    private String telefono;

    public Proveedor(String rut, String razonSocial, String telefono) {
        setRut(rut);
        setRazonSocial(razonSocial);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new IllegalArgumentException("El RUT debe tener formato 12345678-9.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social del proveedor no puede estar vacía.");
        }
        this.razonSocial = razonSocial.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + razonSocial;
    }
}
