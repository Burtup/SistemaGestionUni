package capa_Datos.repositorios;

import capa_Datos.conexion.ConexionBD;
import capa_Datos.entidades.Estudiantes;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EstudiantesDAO {
    // =========================================================================
    // MÉTODOS CRUD: Estudiantes
    // =========================================================================

    public boolean insertar(Estudiantes estudiantes) {
        String sql = "INSERT INTO Estudiantes (id_usuario,codigo_estudiantil, semestre, promedio_general) VALUES (?, ?, ?,?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, estudiantes.getIdUsuario());
            ps.setString(2, estudiantes.getCodigoEstudiantil());
            ps.setInt(3, estudiantes.getSemestre());
            ps.setDouble(4, estudiantes.getPromedioGeneral());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
            return false;
        }
    }

    public Estudiantes obtenerPorId(int id) {
        String sql = "SELECT * FROM Estudiantes WHERE id_estudiante  = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Estudiantes obj = new Estudiantes();
                    obj.setIdEstudiante(rs.getInt("id_estudiante"));
                    obj.setCodigoEstudiantil(rs.getString("codigo_estudiantil"));
                    obj.setSemestre(rs.getInt("semestre"));
                    obj.setPromedioGeneral(rs.getDouble("promedio_general"));
                    obj.setIdUsuario(rs.getInt("id_usuario"));
                    return obj;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
        }
        return null;
    }

    public List<Estudiantes> listar() {
        List<Estudiantes> lista = new ArrayList<>();
        String sql = "SELECT * FROM Estudiantes";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Estudiantes obj = new Estudiantes();
                obj.setIdUsuario(rs.getInt("id_usuario"));
                obj.setIdEstudiante(rs.getInt("id_estudiante"));
                obj.setCodigoEstudiantil(rs.getString("codigo_estudiantil"));
                obj.setSemestre(rs.getInt("semestre"));
                obj.setPromedioGeneral(rs.getDouble("promedio_general"));
                lista.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Estudiantes estudiantes) {
        String sql = "UPDATE Estudiantes SET  id_usuario = ?, codigo_estudiantil=?,semestre=?,promedio_general=? WHERE id_estudiante  = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, estudiantes.getIdUsuario());
            ps.setString(2, estudiantes.getCodigoEstudiantil());
            ps.setInt(3, estudiantes.getSemestre());
            ps.setDouble(4, estudiantes.getPromedioGeneral());
            ps.setInt(5, estudiantes.getIdEstudiante());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM Estudiantes WHERE id_estudiante = ?";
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
