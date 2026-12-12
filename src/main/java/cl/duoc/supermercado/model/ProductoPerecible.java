package cl.duoc.supermercado.model;

public class ProductoPerecible extends Producto {

    public static final String TIPO = "Perecible";

    private int diasVidaUtil;
    private boolean requiereRefrigeracion;

    public ProductoPerecible(String codigo, String nombre, double precioBase, String estado,
                             Proveedor proveedor, int diasVidaUtil, boolean requiereRefrigeracion) {
        super(codigo, nombre, precioBase, estado, proveedor);
        setDiasVidaUtil(diasVidaUtil);
        this.requiereRefrigeracion = requiereRefrigeracion;
    }

    public int getDiasVidaUtil() {
        return diasVidaUtil;
    }

    public void setDiasVidaUtil(int diasVidaUtil) {
        if (diasVidaUtil < 1 || diasVidaUtil > 365) {
            throw new IllegalArgumentException("Los días de vida útil deben estar entre 1 y 365.");
        }
        this.diasVidaUtil = diasVidaUtil;
    }

    public boolean isRequiereRefrigeracion() {
        return requiereRefrigeracion;
    }

    public void setRequiereRefrigeracion(boolean requiereRefrigeracion) {
        this.requiereRefrigeracion = requiereRefrigeracion;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double valor = getPrecioBase() * 1.19;
        if (requiereRefrigeracion) {
            valor += 500;
        }
        return valor;
    }
}
