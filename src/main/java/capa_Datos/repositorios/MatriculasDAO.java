package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.Matriculas;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatriculasDAO {

    // =========================================================================
    // MÉTODOS CRUD: Matriculas
    // =========================================================================

    public boolean insertar(Matriculas matriculas) {
        String sql = "INSERT INTO matriculas (id_estudiante, id_materia, periodo, estado) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, matriculas.getIdEstudiante());
            ps.setInt(2, matriculas.getIdMateria());
            ps.setString(3, matriculas.getPeriodo());
            ps.setString(4, matriculas.getEstado()); // Manejado como String mapeando al ENUM
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public Matriculas obtenerPorId(int id) {
        String sql = "SELECT * FROM matriculas WHERE id_matricula = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Matriculas obj = new Matriculas();
                    obj.setIdMatricula(rs.getInt("id_matricula"));
                    obj.setIdEstudiante(rs.getInt("id_estudiante"));
                    obj.setIdMateria(rs.getInt("id_materia"));
                    obj.setPeriodo(rs.getString("periodo"));
                    obj.setFechaMatricula(rs.getTimestamp("fecha_matricula"));
                    obj.setEstado(rs.getString("estado"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }

    public List<Matriculas> listar() {
        List<Matriculas> lista = new ArrayList<>();
        String sql = "SELECT * FROM matriculas";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Matriculas obj = new Matriculas();
                obj.setIdMatricula(rs.getInt("id_matricula"));
                obj.setIdEstudiante(rs.getInt("id_estudiante"));
                obj.setIdMateria(rs.getInt("id_materia"));
                obj.setPeriodo(rs.getString("periodo"));
                obj.setFechaMatricula(rs.getTimestamp("fecha_matricula"));
                obj.setEstado(rs.getString("estado"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Matriculas matriculas) {
        String sql = "UPDATE matriculas SET id_estudiante = ?, id_materia = ?, periodo = ?, estado = ? WHERE id_matricula = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, matriculas.getIdEstudiante());
            ps.setInt(2, matriculas.getIdMateria());
            ps.setString(3, matriculas.getPeriodo());
            ps.setString(4, matriculas.getEstado());
            ps.setInt(5, matriculas.getIdMatricula());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM matriculas WHERE id_matricula = ?";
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