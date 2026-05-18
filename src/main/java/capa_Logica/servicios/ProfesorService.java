package capa_Logica.servicios;

import capa_Datos.entidades.*;
import capa_Datos.repositorios.*;

import java.util.ArrayList;
import java.util.List;

public class ProfesorService {

    // Repositorios requeridos para la gestión del docente
    private final ProfesorMateriaDAO profesorMateriaDAO = new ProfesorMateriaDAO();
    private final MatriculasDAO matriculasDAO = new MatriculasDAO();
    private final EstudiantesDAO estudiantesDAO = new EstudiantesDAO();
    private final EvaluacionesDAO evaluacionesDAO = new EvaluacionesDAO();
    private final NotasDAO notasDAO = new NotasDAO();

    // =========================================================================
    // <editor-fold desc="Asignaciones y Listas de Clase">
    // =========================================================================

    /**
     * Permite al profesor ver qué materias y grupos tiene asignados en el periodo actual.
     */
    public List<ProfesorMateria> verMisMateriasAsignadas(int idProfesor) {
        List<ProfesorMateria> todas = profesorMateriaDAO.listar();
        List<ProfesorMateria> misMaterias = new ArrayList<>();

        for (ProfesorMateria pm : todas) {
            if (pm.getIdProfesor() == idProfesor) {
                misMaterias.add(pm);
            }
        }
        return misMaterias;
    }

    /**
     * Permite al profesor consultar la lista de estudiantes inscritos en una materia específica.
     */
    public List<Estudiantes> verListaEstudiantes(int idMateria) {
        List<Matriculas> todasLasMatriculas = matriculasDAO.listar();
        List<Estudiantes> listaEstudiantes = new ArrayList<>();

        for (Matriculas m : todasLasMatriculas) {
            // Filtrar solo estudiantes con matrícula 'ACTIVA' en la materia solicitada
            if (m.getIdMateria() == idMateria && "ACTIVA".equalsIgnoreCase(m.getEstado())) {
                Estudiantes est = estudiantesDAO.obtenerPorId(m.getIdEstudiante());
                if (est != null) {
                    listaEstudiantes.add(est);
                }
            }
        }
        return listaEstudiantes;
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión de Evaluaciones">
    // =========================================================================

    /**
     * REGLA DE NEGOCIO: Permite al profesor diseñar las actividades evaluativas (Parcial 1, Taller, etc.)
     * asegurándose de que el porcentaje ingresado sea lógico.
     */
    public boolean crearEvaluacion(Evaluaciones nuevaEvaluacion) {
        if (nuevaEvaluacion == null) return false;

        if (nuevaEvaluacion.getPorcentaje() <= 0 || nuevaEvaluacion.getPorcentaje() > 100) {
            System.out.println("❌ Lógica Profesor: El porcentaje de la evaluación debe estar entre 1% y 100%.");
            return false;
        }

        return evaluacionesDAO.insertar(nuevaEvaluacion);
    }

    /**
     * Lista las evaluaciones creadas por el docente para una asignatura específica.
     */
    public List<Evaluaciones> verEvaluacionesPorMateria(int idMateria) {
        List<Evaluaciones> todas = evaluacionesDAO.listar();
        List<Evaluaciones> filtradas = new ArrayList<>();

        for (Evaluaciones e : todas) {
            if (e.getIdMateria() == idMateria) {
                filtradas.add(e);
            }
        }
        return filtradas;
    }

    public boolean modificarEvaluacion(Evaluaciones evaluacion) {
        if (evaluacion == null || evaluacion.getPorcentaje() <= 0) return false;
        return evaluacionesDAO.actualizar(evaluacion);
    }

    public boolean eliminarEvaluacion(int idEvaluacion) {
        if (idEvaluacion <= 0) return false;
        return evaluacionesDAO.eliminar(idEvaluacion);
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Calificaciones (Control de Notas)">
    // =========================================================================

    /**
     * REGLA DE NEGOCIO: Permite registrar la nota de un estudiante en una evaluación particular,
     * validando estrictamente que el rango de calificación de la escala de la universidad se cumpla.
     */
    public boolean registrarNotaEstudiante(Notas nuevaNota) {
        if (nuevaNota == null) return false;

        // Validación del rango de notas estándar (0.0 a 5.0)
        if (nuevaNota.getNota() < 0.0 || nuevaNota.getNota() > 5.0) {
            System.out.println("❌ Lógica Profesor: La calificación debe estar en el rango de 0.0 a 5.0");
            return false;
        }

        return notasDAO.insertar(nuevaNota);
    }

    /**
     * Permite modificar una nota ya registrada en caso de reclamos o errores de digitación.
     */
    public boolean modificarNotaEstudiante(Notas notaExistente) {
        if (notaExistente == null) return false;

        if (notaExistente.getNota() < 0.0 || notaExistente.getNota() > 5.0) {
            System.out.println("❌ Lógica Profesor: Rango de calificación inválido (0.0 - 5.0).");
            return false;
        }

        return notasDAO.actualizar(notaExistente);
    }

    /**
     * Devuelve todas las notas asignadas a una evaluación específica para facilitar la edición en una cuadrícula o tabla.
     */
    public List<Notas> verNotasPorEvaluacion(int idEvaluacion) {
        List<Notas> todasLasNotas = notasDAO.listar();
        List<Notas> notasFiltradas = new ArrayList<>();

        for (Notas n : todasLasNotas) {
            if (n.getIdEvaluacion() == idEvaluacion) {
                notasFiltradas.add(n);
            }
        }
        return notasFiltradas;
    }
    // </editor-fold>
}