package capa_Logica.servicios;

import capa_Datos.entidades.*;
import capa_Datos.repositorios.*;

import java.util.ArrayList;
import java.util.List;

public class EstudianteService {

    // Repositorios
    private final EstudiantesDAO estudiantesDAO = new EstudiantesDAO();
    private final MateriasDAO materiasDAO = new MateriasDAO();
    private final MateriaPrerrequisitoDAO materiaPrerrequisitoDAO = new MateriaPrerrequisitoDAO();
    private final MatriculasDAO matriculasDAO = new MatriculasDAO();
    private final NotasDAO notasDAO = new NotasDAO();
    private final HistorialAcademicoDAO historialAcademicoDAO = new HistorialAcademicoDAO();

    // =========================================================================
    // <editor-fold desc="Perfil y Datos Personales">
    // =========================================================================

    /**
     * Permite al estudiante consultar su información académica consolidada (Semestre, Código, Promedio).
     */
    public Estudiantes verPerfilAcademico(int idEstudiante) {
        if (idEstudiante <= 0) {
            throw new IllegalArgumentException("ID de estudiante no válido.");
        }
        return estudiantesDAO.obtenerPorId(idEstudiante);
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Planificación y Plan de Estudios">
    // =========================================================================

    /**
     * Lista todas las materias ofertadas por la institución para que el estudiante planifique su ruta.
     */
    public List<Materias> verMateriasOfertadas() {
        return materiasDAO.listar();
    }

    /**
     * Permite al estudiante verificar qué materias necesita haber aprobado antes de cursar una asignatura.
     */
    public List<MateriaPrerrequisito> verPrerrequisitosMateria(int idMateria) {
        if (idMateria <= 0) return new ArrayList<>();

        List<MateriaPrerrequisito> todos = materiaPrerrequisitoDAO.listar();
        List<MateriaPrerrequisito> filtrados = new ArrayList<>();

        for (MateriaPrerrequisito mp : todos) {
            if (mp.getIdMateria() == idMateria) {
                filtrados.add(mp);
            }
        }
        return filtrados;
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión de Clases (Asignaturas Matriculadas)">
    // =========================================================================

    /**
     * Lista las asignaturas que el estudiante tiene actualmente inscritas en el periodo.
     */
    public List<Matriculas> verMisMateriasMatriculadas(int idEstudiante) {
        List<Matriculas> todas = matriculasDAO.listar();
        List<Matriculas> misMatriculas = new ArrayList<>();

        for (Matriculas m : todas) {
            if (m.getIdEstudiante() == idEstudiante) {
                misMatriculas.add(m);
            }
        }
        return misMatriculas;
    }

    /**
     * REGLA DE NEGOCIO: El estudiante puede cancelar una materia por sí mismo
     * SIEMPRE Y CUANDO la matrícula se encuentre en estado 'ACTIVA'.
     */
    public boolean cancelarMateria(int idMatricula) {
        Matriculas matricula = matriculasDAO.obtenerPorId(idMatricula);

        if (matricula == null) {
            System.out.println("❌ Lógica Estudiante: El registro de matrícula no existe.");
            return false;
        }

        // Validar que no haya sido finalizada o cancelada previamente
        if (!"ACTIVA".equalsIgnoreCase(matricula.getEstado())) {
            System.out.println("❌ Lógica Estudiante: No se puede cancelar una materia con estado: " + matricula.getEstado());
            return false;
        }

        // Cambiar estado a CANCELADA en lugar de eliminar físicamente de la base de datos
        matricula.setEstado("CANCELADA");
        return matriculasDAO.actualizar(matricula);
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Seguimiento de Calificaciones Parciales">
    // =========================================================================

    /**
     * Permite al estudiante ver sus notas parciales acumuladas en el periodo vigente.
     */
    public List<Notas> verMisNotasParciales(int idEstudiante) {
        List<Notas> todasLasNotas = notasDAO.listar();
        List<Notas> misNotas = new ArrayList<>();

        for (Notas n : todasLasNotas) {
            if (n.getIdEstudiante() == idEstudiante) {
                misNotas.add(n);
            }
        }
        return misNotas;
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Historial Académico y Rendimiento">
    // =========================================================================

    /**
     * Permite al estudiante revisar su sábana de notas histórica (materias aprobadas y reprobadas).
     */
    public List<HistorialAcademico> verMiHistorialAcademico(int idEstudiante) {
        List<HistorialAcademico> todoElHistorial = historialAcademicoDAO.listar();
        List<HistorialAcademico> miHistorial = new ArrayList<>();

        for (HistorialAcademico ha : todoElHistorial) {
            if (ha.getIdEstudiante() == idEstudiante) {
                miHistorial.add(ha);
            }
        }
        return miHistorial;
    }
    // </editor-fold>
}