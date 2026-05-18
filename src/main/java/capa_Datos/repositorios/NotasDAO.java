package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.Notas;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotasDAO {

    // =========================================================================
    // MÉTODOS CRUD: Notas
    // =========================================================================

    public boolean insertar(Notas notas) {
        String sql = "INSERT INTO notas (id_evaluacion, id_estudiante, nota, observaciones) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, notas.getIdEvaluacion());
            ps.setInt(2, notas.getIdEstudiante());
            ps.setDouble(3, notas.getNota());
            ps.setString(4, notas.getObservaciones());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public Notas obtenerPorId(int id) {
        String sql = "SELECT * FROM notas WHERE id_nota = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Notas obj = new Notas();
                    obj.setIdNota(rs.getInt("id_nota"));
                    obj.setIdEvaluacion(rs.getInt("id_evaluacion"));
                    obj.setIdEstudiante(rs.getInt("id_estudiante"));
                    obj.setNota(rs.getDouble("nota"));
                    obj.setObservaciones(rs.getString("observaciones"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }

    public List<Notas> listar() {
        List<Notas> lista = new ArrayList<>();
        String sql = "SELECT * FROM notas";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Notas obj = new Notas();
                obj.setIdNota(rs.getInt("id_nota"));
                obj.setIdEvaluacion(rs.getInt("id_evaluacion"));
                obj.setIdEstudiante(rs.getInt("id_estudiante"));
                obj.setNota(rs.getDouble("nota"));
                obj.setObservaciones(rs.getString("observaciones"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Notas notas) {
        String sql = "UPDATE notas SET id_evaluacion = ?, id_estudiante = ?, nota = ?, observaciones = ? WHERE id_nota = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, notas.getIdEvaluacion());
            ps.setInt(2, notas.getIdEstudiante());
            ps.setDouble(3, notas.getNota());
            ps.setString(4, notas.getObservaciones());
            ps.setInt(5, notas.getIdNota());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM notas WHERE id_nota = ?";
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