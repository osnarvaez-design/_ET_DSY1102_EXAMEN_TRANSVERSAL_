package cl.duoc.supermercado.model;

import java.util.List;

public abstract class Producto implements Etiquetable {

    public static final String ESTADO_INGRESADO = "Ingresado";
    public static final String ESTADO_EN_SALA = "En sala";
    public static final String ESTADO_RETIRADO = "Retirado";

    private String codigo;
    private String nombre;
    private double precioBase;
    private String estado;
    private Proveedor proveedor;

    protected Producto(String codigo, String nombre, double precioBase, String estado, Proveedor proveedor) {
        setCodigo(codigo);
        setNombre(nombre);
        setPrecioBase(precioBase);
        setEstado(estado);
        setProveedor(proveedor);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^PRD-\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener formato PRD-000 (ej: PRD-001).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0 || precioBase > 1000000) {
            throw new IllegalArgumentException("El precio base debe ser mayor que 0 y hasta 1.000.000.");
        }
        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!List.of(ESTADO_INGRESADO, ESTADO_EN_SALA, ESTADO_RETIRADO).contains(estado)) {
            throw new IllegalArgumentException("Estado inválido.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe indicar un proveedor.");
        }
        this.proveedor = proveedor;
    }

    @Override
    public String generarEtiqueta() {
        return "[" + codigo + "] " + nombre + " - $" + Math.round(calcularPrecioFinal());
    }

    public boolean coincide(String texto) {
        return coincide(texto, null);
    }

    public boolean coincide(String texto, String tipo) {
        String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
        boolean coincideTexto = filtro.isEmpty()
                || codigo.toLowerCase().contains(filtro)
                || proveedor.getRut().toLowerCase().contains(filtro)
                || proveedor.getRazonSocial().toLowerCase().contains(filtro);
        boolean coincideTipo = (tipo == null || tipo.equals("Todos") || getTipo().equals(tipo));
        return coincideTexto && coincideTipo;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();
}
