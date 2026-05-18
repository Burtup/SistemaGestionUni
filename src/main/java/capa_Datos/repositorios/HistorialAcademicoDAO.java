    package capa_Datos.repositorios;

    import capa_Datos.conexion.ConexionBD;
    import capa_Datos.entidades.HistorialAcademico;
    import java.sql.*;
    import java.util.ArrayList;
    import java.util.List;

    public class HistorialAcademicoDAO {

        // =========================================================================
        // MÉTODOS CRUD: Historial Academico
        // =========================================================================
        public boolean insertar(HistorialAcademico historialAcademico) {
            String sql = "INSERT INTO historial_academico (id_estudiante, id_materia, nota_final, periodo, estado) VALUES (?, ?, ?, ?, ?)";
            try (Connection cn = ConexionBD.getConexion();
                 PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setInt(1, historialAcademico.getIdEstudiante());
                ps.setInt(2, historialAcademico.getIdMateria());

                // ✨ Control de nulos al insertar
                if (historialAcademico.getNotaFinal() == null) {
                    ps.setNull(3, Types.DECIMAL);
                } else {
                    ps.setDouble(3, historialAcademico.getNotaFinal());
                }

                ps.setString(4, historialAcademico.getPeriodo());
                ps.setString(5, historialAcademico.getEstado());

                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                System.err.println("❌ Error en " + getClass().getSimpleName() + ".insertar: " + e.getMessage());
                return false;
            }
        }

        public HistorialAcademico obtenerPorId(int id) {
            String sql = "SELECT * FROM historial_academico WHERE id_historial = ?";
            try (Connection cn = ConexionBD.getConexion();
                 PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        HistorialAcademico obj = new HistorialAcademico();
                        obj.setIdHistorial(rs.getInt("id_historial"));
                        obj.setIdMateria(rs.getInt("id_materia"));
                        obj.setIdEstudiante(rs.getInt("id_estudiante"));

                        // ✨ Corregido rs.getInt por rs.getDouble y control de nulos
                        double nf = rs.getDouble("nota_final");
                        obj.setNotaFinal(rs.wasNull() ? null : nf);

                        obj.setEstado(rs.getString("estado"));
                        obj.setPeriodo(rs.getString("periodo"));
                        return obj;
                    }
                }
            } catch (SQLException e) {
                System.err.println("❌ Error en " + getClass().getSimpleName() + ".obtenerPorId: " + e.getMessage());
            }
            return null;
        }

        public List<HistorialAcademico> listar() {
            List<HistorialAcademico> lista = new ArrayList<>();
            String sql = "SELECT * FROM historial_academico";
            try (Connection cn = ConexionBD.getConexion();
                 PreparedStatement ps = cn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    HistorialAcademico obj = new HistorialAcademico();
                    obj.setIdHistorial(rs.getInt("id_historial"));
                    obj.setIdMateria(rs.getInt("id_materia"));
                    obj.setIdEstudiante(rs.getInt("id_estudiante"));

                    // ✨ Corregido rs.getInt por rs.getDouble y control de nulos
                    double nf = rs.getDouble("nota_final");
                    obj.setNotaFinal(rs.wasNull() ? null : nf);

                    obj.setPeriodo(rs.getString("periodo"));
                    obj.setEstado(rs.getString("estado"));

                    lista.add(obj);
                }
            } catch (SQLException e) {
                System.err.println("❌ Error en " + getClass().getSimpleName() + ".listar: " + e.getMessage());
            }
            return lista;
        }

        public boolean actualizar(HistorialAcademico historialAcademico) {
            String sql = "UPDATE historial_academico SET id_estudiante=?, id_materia=?, nota_final=?, periodo=?, estado=? WHERE id_historial = ?";
            try (Connection cn = ConexionBD.getConexion();
                 PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setInt(1, historialAcademico.getIdEstudiante());
                ps.setInt(2, historialAcademico.getIdMateria());

                // ✨ Control de nulos al actualizar
                if (historialAcademico.getNotaFinal() == null) {
                    ps.setNull(3, Types.DECIMAL);
                } else {
                    ps.setDouble(3, historialAcademico.getNotaFinal());
                }

                ps.setString(4, historialAcademico.getPeriodo());
                ps.setString(5, historialAcademico.getEstado());
                ps.setInt(6, historialAcademico.getIdHistorial());

                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                System.err.println("❌ Error en " + getClass().getSimpleName() + ".actualizar: " + e.getMessage());
                return false;
            }
        }

        public boolean eliminar(int id) {
            String sql = "DELETE FROM historial_academico WHERE id_historial = ?";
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