package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.Materias;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MateriasDAO {

    // =========================================================================
    // MÉTODOS CRUD: Materias
    // =========================================================================

    public boolean insertar(Materias materias) {
        String sql = "INSERT INTO materias (nombre, codigo, creditos, descripcion) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, materias.getNombre());
            ps.setString(2, materias.getCodigo());
            ps.setInt(3, materias.getCreditos());
            ps.setString(4, materias.getDescripcion());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public Materias obtenerPorId(int id) {
        String sql = "SELECT * FROM materias WHERE id_materia = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Materias obj = new Materias();
                    obj.setIdMateria(rs.getInt("id_materia"));
                    obj.setNombre(rs.getString("nombre"));
                    obj.setCodigo(rs.getString("codigo"));
                    obj.setCreditos(rs.getInt("creditos"));
                    obj.setDescripcion(rs.getString("descripcion"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }

    public List<Materias> listar() {
        List<Materias> lista = new ArrayList<>();
        String sql = "SELECT * FROM materias";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Materias obj = new Materias();
                obj.setIdMateria(rs.getInt("id_materia"));
                obj.setNombre(rs.getString("nombre"));
                obj.setCodigo(rs.getString("codigo"));
                obj.setCreditos(rs.getInt("creditos"));
                obj.setDescripcion(rs.getString("descripcion"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Materias materias) {
        String sql = "UPDATE materias SET nombre = ?, codigo = ?, creditos = ?, descripcion = ? WHERE id_materia = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, materias.getNombre());
            ps.setString(2, materias.getCodigo());
            ps.setInt(3, materias.getCreditos());
            ps.setString(4, materias.getDescripcion());
            ps.setInt(5, materias.getIdMateria());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM materias WHERE id_materia = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".eliminar: " + e.getMessage());
            return false;
        }
    }
}