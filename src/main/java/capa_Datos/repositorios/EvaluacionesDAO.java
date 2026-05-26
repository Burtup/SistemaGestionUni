package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.Evaluaciones;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EvaluacionesDAO {

    // =========================================================================
    // MÉTODOS CRUD: Evaluaciones
    // =========================================================================
    
    public boolean insertar(Evaluaciones evaluaciones) {
        String sql = "INSERT INTO evaluaciones (id_materia, id_profesor, nombre, porcentaje, fecha) VALUES (?, ?, ?,?,?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
    
            ps.setInt(1, evaluaciones.getIdMateria());
            ps.setInt(2, evaluaciones.getIdProfesor());
            ps.setString(3, evaluaciones.getNombre());
            ps.setDouble(4, evaluaciones.getPorcentaje());
            ps.setDate(5, evaluaciones.getFecha());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public int insertarYRetornarId(Evaluaciones evaluaciones) {
        String sql = "INSERT INTO evaluaciones (id_materia, id_profesor, nombre, porcentaje, fecha) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, evaluaciones.getIdMateria());
            ps.setInt(2, evaluaciones.getIdProfesor());
            ps.setString(3, evaluaciones.getNombre());
            ps.setDouble(4, evaluaciones.getPorcentaje());
            ps.setDate(5, evaluaciones.getFecha());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertarYRetornarId: " + e.getMessage());
        }
        return -1;
    }
    
    public Evaluaciones obtenerPorId(int id) {
        String sql = "SELECT * FROM evaluaciones WHERE id_evaluacion = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
    
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Evaluaciones obj = new Evaluaciones();
                    obj.setIdEvaluacion(rs.getInt("id_evaluacion"));
                    obj.setIdMateria(rs.getInt("id_materia"));
                    obj.setIdProfesor(rs.getInt("id_profesor"));
                    obj.setNombre(rs.getString("nombre"));
                    obj.setPorcentaje(rs.getDouble("porcentaje"));
                    obj.setFecha(rs.getDate("fecha"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }
    
    public List<Evaluaciones> listar() {
        List<Evaluaciones> lista = new ArrayList<>();
        String sql = "SELECT * FROM evaluaciones";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
    
            while (rs.next()) {
                Evaluaciones obj = new Evaluaciones();
                obj.setIdEvaluacion(rs.getInt("id_evaluacion"));
                obj.setIdMateria(rs.getInt("id_materia"));
                obj.setIdProfesor(rs.getInt("id_profesor"));
                obj.setNombre(rs.getString("nombre"));
                obj.setPorcentaje(rs.getDouble("porcentaje"));
                obj.setFecha(rs.getDate("fecha"));

                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }
    
    public boolean actualizar(Evaluaciones evaluaciones) {
        String sql = "UPDATE evaluaciones SET id_materia=?,id_profesor=?,nombre=?,porcentaje=?,fecha=? WHERE id_evaluacion = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
    
           ps.setInt(1, evaluaciones.getIdMateria());
           ps.setInt(2, evaluaciones.getIdProfesor());
           ps.setString(3, evaluaciones.getNombre());
           ps.setDouble(4, evaluaciones.getPorcentaje());
           ps.setDate(5, evaluaciones.getFecha());
           ps.setInt(6, evaluaciones.getIdEvaluacion());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM evaluaciones WHERE id_evaluacion = ?";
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
