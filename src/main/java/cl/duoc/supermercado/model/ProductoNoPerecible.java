package cl.duoc.supermercado.model;

import java.util.List;

public class ProductoNoPerecible extends Producto {

    public static final String TIPO = "No Perecible";

    private double pesoGramos;
    private String categoria;

    public ProductoNoPerecible(String codigo, String nombre, double precioBase, String estado,
                               Proveedor proveedor, double pesoGramos, String categoria) {
        super(codigo, nombre, precioBase, estado, proveedor);
        setPesoGramos(pesoGramos);
        setCategoria(categoria);
    }

    public double getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(double pesoGramos) {
        if (pesoGramos < 10 || pesoGramos > 50000) {
            throw new IllegalArgumentException("El peso debe estar entre 10 y 50.000 gramos.");
        }
        this.pesoGramos = pesoGramos;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (!List.of("Abarrotes", "Aseo", "Bebidas").contains(categoria)) {
            throw new IllegalArgumentException("Seleccione una categoría válida (Abarrotes, Aseo o Bebidas).");
        }
        this.categoria = categoria;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double valor = getPrecioBase() * 1.19;
        if (pesoGramos > 5000) {
            valor += 300;
        }
        return valor;
    }
}
