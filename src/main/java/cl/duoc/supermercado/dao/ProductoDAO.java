package cl.duoc.supermercado.dao;

import cl.duoc.supermercado.model.Producto;

import java.util.List;

public interface ProductoDAO {

    List<Producto> obtenerTodos() throws PersistenciaException;

    void insertar(Producto producto) throws PersistenciaException;

    void actualizar(Producto producto) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
