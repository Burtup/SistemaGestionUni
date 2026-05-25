package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.UsuarioRoles;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRolesDAO {

    // =========================================================================
    // MÉTODOS CRUD: UsuarioRoles
    // =========================================================================

    public boolean insertar(UsuarioRoles usuarioRoles) {
        String sql = "INSERT INTO usuario_roles (id_usuario, id_rol) VALUES (?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, usuarioRoles.getId_Usuario());
            ps.setInt(2, usuarioRoles.getId_Rol());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public UsuarioRoles obtenerPorId(int idUsuario, int idRol) {
        String sql = "SELECT * FROM usuario_roles WHERE id_usuario = ? AND id_rol = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idRol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UsuarioRoles obj = new UsuarioRoles();
                    obj.setId_Usuario(rs.getInt("id_usuario"));
                    obj.setId_Rol(rs.getInt("id_rol"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }

    public List<UsuarioRoles> listar() {
        List<UsuarioRoles> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuario_roles";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                UsuarioRoles obj = new UsuarioRoles();
                obj.setId_Usuario(rs.getInt("id_usuario"));
                obj.setId_Rol(rs.getInt("id_rol"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean eliminar(int idUsuario, int idRol) {
        String sql = "DELETE FROM usuario_roles WHERE id_usuario = ? AND id_rol = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idRol);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".eliminar: " + e.getMessage());
            return false;
        }
    }

    public List<Integer> obtenerRolesPorUsuario(int idUsuario) {
        List<Integer> roles = new ArrayList<>();
        String sql = "SELECT id_rol FROM usuario_roles WHERE id_usuario = ?";

        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    roles.add(rs.getInt("id_rol"));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerRolesPorUsuario: " + e.getMessage());
        }
        return roles;
    }

}