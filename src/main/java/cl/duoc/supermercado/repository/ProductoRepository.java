package cl.duoc.supermercado.repository;

import cl.duoc.supermercado.dao.PersistenciaException;
import cl.duoc.supermercado.dao.ProductoDAO;
import cl.duoc.supermercado.model.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ProductoRepository {

    private final ProductoDAO dao;
    private final ObservableList<Producto> productos = FXCollections.observableArrayList();

    public ProductoRepository(ProductoDAO dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaException {
        productos.setAll(dao.obtenerTodos());
    }

    public ObservableList<Producto> obtenerTodos() {
        return productos;
    }

    public void agregar(Producto nuevo) throws PersistenciaException {
        if (buscar(nuevo.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un producto con el código " + nuevo.getCodigo() + ".");
        }
        dao.insertar(nuevo);
        productos.add(nuevo);
    }

    public void actualizar(Producto editado) throws PersistenciaException {
        dao.actualizar(editado);
        int posicion = productos.indexOf(buscar(editado.getCodigo()));
        productos.set(posicion, editado);
    }

    public void eliminar(Producto seleccionado) throws PersistenciaException {
        dao.eliminar(seleccionado.getCodigo());
        productos.remove(seleccionado);
    }

    public Producto buscar(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }
}
