package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.MateriaPrerrequisito;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MateriaPrerrequisitoDAO {

    // =========================================================================
    // MÉTODOS CRUD: MateriaPrerrequisito
    // =========================================================================

    public boolean insertar(MateriaPrerrequisito mp) {
        String sql = "INSERT INTO materia_prerrequisito (id_materia, id_prerrequisito) VALUES (?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, mp.getIdMateria());
            ps.setInt(2, mp.getIdPrerrequisito());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public MateriaPrerrequisito obtenerPorId(int idMateria, int idPrerrequisito) {
        String sql = "SELECT * FROM materia_prerrequisito WHERE id_materia = ? AND id_prerrequisito = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idMateria);
            ps.setInt(2, idPrerrequisito);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    MateriaPrerrequisito obj = new MateriaPrerrequisito();
                    obj.setIdMateria(rs.getInt("id_materia"));
                    obj.setIdPrerrequisito(rs.getInt("id_prerrequisito"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }

    public List<MateriaPrerrequisito> listar() {
        List<MateriaPrerrequisito> lista = new ArrayList<>();
        String sql = "SELECT * FROM materia_prerrequisito";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                MateriaPrerrequisito obj = new MateriaPrerrequisito();
                obj.setIdMateria(rs.getInt("id_materia"));
                obj.setIdPrerrequisito(rs.getInt("id_prerrequisito"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean eliminar(int idMateria, int idPrerrequisito) {
        String sql = "DELETE FROM materia_prerrequisito WHERE id_materia = ? AND id_prerrequisito = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idMateria);
            ps.setInt(2, idPrerrequisito);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".eliminar: " + e.getMessage());
            return false;
        }
    }
}