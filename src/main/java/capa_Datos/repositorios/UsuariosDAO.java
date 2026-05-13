package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.Usuarios; // Asegúrese de que coincida con el nombre generado por POJOs.groovy

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuariosDAO {

    /**
     * Busca un usuario por su correo electrónico (que actúa como username)
     */
    public Usuarios buscarPorCorreo(String correo) {
        String sql = "SELECT id_usuario, nombre, apellido, correo, password_hash, estado FROM usuarios WHERE correo = ?";
        Connection cn = ConexionBD.getConexion();

        if (cn == null) return null;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, correo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuarios usuario = new Usuarios();

                    usuario.setIdUsuario(rs.getInt("id_usuario"));
                    usuario.setNombre(rs.getString("nombre"));
                    usuario.setApellido(rs.getString("apellido"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setPasswordHash(rs.getString("password_hash"));
                    usuario.setEstado(rs.getBoolean("estado"));
                    return usuario;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en UsuarioDAO.buscarPorCorreo: " + e.getMessage());
        }
        return null;
    }


    /**
     * Obtiene los nombres de los roles asociados a un usuario específico.
     */
    public List<String> obtenerRolesPorUsuario(int idUsuario) {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT r.nombre_rol FROM roles r " +
                "INNER JOIN usuario_roles ur ON r.id_rol = ur.id_rol " +
                "WHERE ur.id_usuario = ?";

        Connection cn = ConexionBD.getConexion();
        if (cn == null) return roles;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    roles.add(rs.getString("nombre_rol"));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en UsuarioDAO.obtenerRolesPorUsuario: " + e.getMessage());
        }
        return roles;
    }

    // =========================================================================
    // MÉTODOS CRUD: Usuarios
    // =========================================================================
    
    public boolean insertar(Usuarios usuarios) {
        String sql = "INSERT INTO usuarios (nombre,apellido,correo,password_hash,estado,id_supervisor) VALUES (?, ?, ?, ?,?,?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, usuarios.getNombre());
            ps.setString(2, usuarios.getApellido());
            ps.setString(3, usuarios.getCorreo());
            ps.setString(4, usuarios.getPasswordHash());
            ps.setBoolean(5, usuarios.getEstado());
            if (usuarios.getIdSupervisor() == null) { ps.setNull(6, java.sql.Types.INTEGER); } else { ps.setInt(6, usuarios.getIdSupervisor()); }


            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }
    
    public Usuarios obtenerPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuarios obj = new Usuarios();
                    obj.setIdUsuario(rs.getInt("id_usuario"));
                    obj.setNombre(rs.getString("nombre"));
                    obj.setApellido(rs.getString("apellido"));
                    obj.setCorreo(rs.getString("correo"));
                    obj.setPasswordHash(rs.getString("password_hash"));
                    obj.setEstado(rs.getBoolean("estado"));
                    int supervisorId = rs.getInt("id_supervisor");
                    obj.setIdSupervisor(rs.wasNull() ? null : supervisorId);
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }
    
    public List<Usuarios> listar() {
        List<Usuarios> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Usuarios obj = new Usuarios();
                obj.setIdUsuario(rs.getInt("id_usuario"));
                obj.setNombre(rs.getString("nombre"));
                obj.setApellido(rs.getString("apellido"));
                obj.setCorreo(rs.getString("correo"));
                obj.setPasswordHash(rs.getString("password_hash"));
                obj.setEstado(rs.getBoolean("estado"));
                int supervisorId = rs.getInt("id_supervisor");
                obj.setIdSupervisor(rs.wasNull() ? null : supervisorId);
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }
    
    public boolean actualizar(Usuarios usuarios) {
        String sql = "UPDATE usuarios SET nombre = ?, apellido = ?, correo = ?, password_hash = ?, estado = ?, id_supervisor = ? WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, usuarios.getNombre());
            ps.setString(2, usuarios.getApellido());
            ps.setString(3, usuarios.getCorreo());
            ps.setString(4, usuarios.getPasswordHash());
            ps.setBoolean(5, usuarios.getEstado());
            if (usuarios.getIdSupervisor() == null) { ps.setNull(6, Types.INTEGER); } else { ps.setInt(6, usuarios.getIdSupervisor()); }
            ps.setInt(7, usuarios.getIdUsuario());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";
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
