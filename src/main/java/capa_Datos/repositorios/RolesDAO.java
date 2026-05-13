package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.Roles; // Asegúrese de que coincida con el nombre generado por POJOs.groovy

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RolesDAO {
    
    // =========================================================================
    // MÉTODOS CRUD: Roles
    // =========================================================================
    
    public boolean insertar(Roles roles) {
        String sql = "INSERT INTO Roles (nombre_rol) VALUES (?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
    
            ps.setString(1, roles.getNombreRol());
    
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }
    
    public Roles obtenerPorId(int id) {
        String sql = "SELECT * FROM Roles WHERE id_rol = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
    
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Roles obj = new Roles();
                    obj.setIdRol(rs.getInt("idRol"));
                    obj.setNombreRol(rs.getString("nombre_rol"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }
    
    public List<Roles> listar() {
        List<Roles> lista = new ArrayList<>();
        String sql = "SELECT * FROM Roles";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
    
            while (rs.next()) {
                Roles obj = new Roles();
                obj.setIdRol(rs.getInt("idRol"));
                obj.setNombreRol(rs.getString("nombre_rol"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }
    
    public boolean actualizar(Roles roles) {
        String sql = "UPDATE Roles SET nombre_rol = ? WHERE id_rol = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
    
            ps.setString(1, roles.getNombreRol());

    
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Roles WHERE id_rol = ?";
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
