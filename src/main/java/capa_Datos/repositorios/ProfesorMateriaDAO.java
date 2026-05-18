package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.ProfesorMateria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProfesorMateriaDAO {

    // =========================================================================
    // MÉTODOS CRUD: ProfesorMateria
    // =========================================================================

    public boolean insertar(ProfesorMateria pm) {
        String sql = "INSERT INTO profesor_materia (id_profesor, id_materia, periodo, grupo) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, pm.getIdProfesor());
            ps.setInt(2, pm.getIdMateria());
            ps.setString(3, pm.getPeriodo());
            ps.setString(4, pm.getGrupo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public ProfesorMateria obtenerPorId(int id) {
        String sql = "SELECT * FROM profesor_materia WHERE id_profesor_materia = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ProfesorMateria obj = new ProfesorMateria();
                    obj.setIdProfesorMateria(rs.getInt("id_profesor_materia"));
                    obj.setIdProfesor(rs.getInt("id_profesor"));
                    obj.setIdMateria(rs.getInt("id_materia"));
                    obj.setPeriodo(rs.getString("periodo"));
                    obj.setGrupo(rs.getString("grupo"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }

    public List<ProfesorMateria> listar() {
        List<ProfesorMateria> lista = new ArrayList<>();
        String sql = "SELECT * FROM profesor_materia";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ProfesorMateria obj = new ProfesorMateria();
                obj.setIdProfesorMateria(rs.getInt("id_profesor_materia"));
                obj.setIdProfesor(rs.getInt("id_profesor"));
                obj.setIdMateria(rs.getInt("id_materia"));
                obj.setPeriodo(rs.getString("periodo"));
                obj.setGrupo(rs.getString("grupo"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(ProfesorMateria pm) {
        String sql = "UPDATE profesor_materia SET id_profesor = ?, id_materia = ?, periodo = ?, grupo = ? WHERE id_profesor_materia = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, pm.getIdProfesor());
            ps.setInt(2, pm.getIdMateria());
            ps.setString(3, pm.getPeriodo());
            ps.setString(4, pm.getGrupo());
            ps.setInt(5, pm.getIdProfesorMateria());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM profesor_materia WHERE id_profesor_materia = ?";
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