package cl.duoc.supermercado.dao;

import cl.duoc.supermercado.conexion.ConexionBD;
import cl.duoc.supermercado.model.Producto;
import cl.duoc.supermercado.model.ProductoNoPerecible;
import cl.duoc.supermercado.model.ProductoPerecible;
import cl.duoc.supermercado.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {

    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT p.codigo, p.tipo, p.nombre, p.precio_base, p.estado, p.dias_vida_util, p.requiere_refrigeracion, p.peso_gramos, p.categoria, pr.rut, pr.razon_social, pr.telefono FROM producto p JOIN proveedor pr ON p.rut_proveedor = pr.rut ORDER BY p.codigo";
        List<Producto> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo");
                String nombre = rs.getString("nombre");
                double precioBase = rs.getDouble("precio_base");
                String estado = rs.getString("estado");
                Proveedor proveedor = new Proveedor(rs.getString("rut"), rs.getString("razon_social"), rs.getString("telefono"));

                Producto producto;
                if (tipo.equals(ProductoPerecible.TIPO)) {
                    int diasVidaUtil = rs.getInt("dias_vida_util");
                    boolean requiereRefrigeracion = rs.getBoolean("requiere_refrigeracion");
                    producto = new ProductoPerecible(codigo, nombre, precioBase, estado, proveedor, diasVidaUtil, requiereRefrigeracion);
                } else {
                    double pesoGramos = rs.getDouble("peso_gramos");
                    String categoria = rs.getString("categoria");
                    producto = new ProductoNoPerecible(codigo, nombre, precioBase, estado, proveedor, pesoGramos, categoria);
                }
                lista.add(producto);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener los productos.", e);
        }
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        String sql = "INSERT INTO producto (codigo, tipo, nombre, precio_base, estado, rut_proveedor, dias_vida_util, requiere_refrigeracion, peso_gramos, categoria) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            guardarProveedor(con, producto.getProveedor());

            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getTipo());
            ps.setString(3, producto.getNombre());
            ps.setDouble(4, producto.getPrecioBase());
            ps.setString(5, producto.getEstado());
            ps.setString(6, producto.getProveedor().getRut());
            if (producto instanceof ProductoPerecible perecible) {
                ps.setInt(7, perecible.getDiasVidaUtil());
                ps.setBoolean(8, perecible.isRequiereRefrigeracion());
                ps.setNull(9, Types.DECIMAL);
                ps.setNull(10, Types.VARCHAR);
            } else if (producto instanceof ProductoNoPerecible noPerecible) {
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.BOOLEAN);
                ps.setDouble(9, noPerecible.getPesoGramos());
                ps.setString(10, noPerecible.getCategoria());
            }

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo insertar el producto.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar el producto.", e);
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        String sql = "UPDATE producto SET nombre = ?, precio_base = ?, estado = ?, rut_proveedor = ?, dias_vida_util = ?, requiere_refrigeracion = ?, peso_gramos = ?, categoria = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            guardarProveedor(con, producto.getProveedor());

            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecioBase());
            ps.setString(3, producto.getEstado());
            ps.setString(4, producto.getProveedor().getRut());
            if (producto instanceof ProductoPerecible perecible) {
                ps.setInt(5, perecible.getDiasVidaUtil());
                ps.setBoolean(6, perecible.isRequiereRefrigeracion());
                ps.setNull(7, Types.DECIMAL);
                ps.setNull(8, Types.VARCHAR);
            } else if (producto instanceof ProductoNoPerecible noPerecible) {
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.BOOLEAN);
                ps.setDouble(7, noPerecible.getPesoGramos());
                ps.setString(8, noPerecible.getCategoria());
            }
            ps.setString(9, producto.getCodigo());

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo actualizar el producto.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo eliminar el producto.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el producto.", e);
        }
    }

    private void guardarProveedor(Connection con, Proveedor proveedor) throws SQLException {
        String sql = "INSERT INTO proveedor (rut, razon_social, telefono) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE razon_social = VALUES(razon_social), telefono = VALUES(telefono)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getRazonSocial());
            ps.setString(3, proveedor.getTelefono());
            ps.executeUpdate();
        }
    }
}
