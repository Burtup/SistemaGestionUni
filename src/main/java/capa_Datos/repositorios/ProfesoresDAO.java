package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.Profesores;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProfesoresDAO {

    // =========================================================================
    // MÉTODOS CRUD: Profesores
    // =========================================================================

    public boolean insertar(Profesores profesores) {
        String sql = "INSERT INTO profesores (id_usuario, codigo_docente, especialidad, titulo_academico) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, profesores.getIdUsuario());
            ps.setString(2, profesores.getCodigoDocente());
            ps.setString(3, profesores.getEspecialidad());
            ps.setString(4, profesores.getTituloAcademico());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public Profesores obtenerPorId(int id) {
        String sql = "SELECT * FROM profesores WHERE id_profesor = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Profesores obj = new Profesores();
                    obj.setIdProfesor(rs.getInt("id_profesor"));
                    obj.setIdUsuario(rs.getInt("id_usuario"));
                    obj.setCodigoDocente(rs.getString("codigo_docente"));
                    obj.setEspecialidad(rs.getString("especialidad"));
                    obj.setTituloAcademico(rs.getString("titulo_academico"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }

    public List<Profesores> listar() {
        List<Profesores> lista = new ArrayList<>();
        String sql = "SELECT * FROM profesores";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Profesores obj = new Profesores();
                obj.setIdProfesor(rs.getInt("id_profesor"));
                obj.setIdUsuario(rs.getInt("id_usuario"));
                obj.setCodigoDocente(rs.getString("codigo_docente"));
                obj.setEspecialidad(rs.getString("especialidad"));
                obj.setTituloAcademico(rs.getString("titulo_academico"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Profesores profesores) {
        String sql = "UPDATE profesores SET id_usuario = ?, codigo_docente = ?, especialidad = ?, titulo_academico = ? WHERE id_profesor = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, profesores.getIdUsuario());
            ps.setString(2, profesores.getCodigoDocente());
            ps.setString(3, profesores.getEspecialidad());
            ps.setString(4, profesores.getTituloAcademico());
            ps.setInt(5, profesores.getIdProfesor());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM profesores WHERE id_profesor = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".eliminar: " + e.getMessage());
            return false;
        }
    }

    public Profesores buscarPorIdUsuario(int idUsuario) {
        String sql = "SELECT * FROM profesores WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Profesores obj = new Profesores();
                    obj.setIdProfesor(rs.getInt("id_profesor"));
                    obj.setIdUsuario(rs.getInt("id_usuario"));
                    obj.setCodigoDocente(rs.getString("codigo_docente"));
                    obj.setEspecialidad(rs.getString("especialidad"));
                    obj.setTituloAcademico(rs.getString("titulo_academico"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".buscarPorIdUsuario: " + e.getMessage());
        }
        return null;
    }

}