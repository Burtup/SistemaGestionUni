package capa_Logica.servicios;

import capa_Datos.entidades.*;
import capa_Datos.repositorios.*;

import java.util.ArrayList;
import java.util.List;

public class DocenteService {

    private final ProfesoresDAO profesoresDAO = new ProfesoresDAO();
    private final MateriasDAO materiasDAO = new MateriasDAO();
    private final ProfesorMateriaDAO profesorMateriaDAO = new ProfesorMateriaDAO();
    private final EvaluacionesDAO evaluacionesDAO = new EvaluacionesDAO();
    private final NotasDAO notasDAO = new NotasDAO();

    // =========================================================================
    // 1. GESTIÓN DEL PERFIL
    // =========================================================================

    /**
     * El login nos da el ID del Usuario, pero necesitamos saber cuál es su ID de Profesor
     * para poder buscar sus materias y alumnos.
     */
    public Profesores obtenerPerfilProfesor(int idUsuario) {
        if (idUsuario <= 0) return null;
        // Asume que agregaremos este mét-odo de filtrado al DAO (te lo paso más abajo)
        return profesoresDAO.buscarPorIdUsuario(idUsuario);
    }

    // =========================================================================
    // 2. GESTIÓN DE CURSOS ASIGNADOS
    // =========================================================================

    /**
     * Retorna la lista de materias que el profesor tiene asignadas para dictar.
     */
    public List<Materias> listarMisCursos(int idProfesor) {
        List<Materias> misMaterias = new ArrayList<>();

        if (idProfesor <= 0) return misMaterias;

        // 1. Buscamos en la tabla intermedia qué IDs de materia tiene asignados
        List<ProfesorMateria> asignaciones = profesorMateriaDAO.listar();

        for (ProfesorMateria pm : asignaciones) {
            if (pm.getIdProfesor() == idProfesor) {
                // 2. Por cada asignación, buscamos el objeto Materia completo
                Materias materia = materiasDAO.obtenerPorId(pm.getIdMateria());
                if (materia != null) {
                    misMaterias.add(materia);
                }
            }
        }
        return misMaterias;
    }

    // =========================================================================
    // 3. GESTIÓN DE EVALUACIONES (EXÁMENES, TALLERES)
    // =========================================================================

    public boolean crearEvaluacion(Evaluaciones nuevaEvaluacion) {
        if (nuevaEvaluacion == null || nuevaEvaluacion.getNombre() == null || nuevaEvaluacion.getNombre().trim().isEmpty()) {
            System.out.println("❌ Lógica Docente: Faltan datos para crear la evaluación.");
            return false;
        }

        // Regla de Negocio: El porcentaje debe tener sentido (mayor a 0)
        if (nuevaEvaluacion.getPorcentaje() <= 0.0 || nuevaEvaluacion.getPorcentaje() > 100.0) {
            System.out.println("❌ Lógica Docente: El porcentaje debe estar entre 0.1 y 100.0");
            return false;
        }

        return evaluacionesDAO.insertar(nuevaEvaluacion);
    }

    public int crearEvaluacionParaPruebas(Evaluaciones nuevaEvaluacion) {
        if (nuevaEvaluacion == null || nuevaEvaluacion.getNombre() == null || nuevaEvaluacion.getNombre().trim().isEmpty()) {
            return -1;
        }
        if (nuevaEvaluacion.getPorcentaje() <= 0.0 || nuevaEvaluacion.getPorcentaje() > 100.0) {
            return -1;
        }

        return evaluacionesDAO.insertarYRetornarId(nuevaEvaluacion);
    }

    public List<Evaluaciones> listarEvaluacionesPorCurso(int idMateria) {
        List<Evaluaciones> evaluacionesDelCurso = new ArrayList<>();
        // Filtramos en memoria (o idealmente con un mét-odo SQL en el DAO)
        for (Evaluaciones eval : evaluacionesDAO.listar()) {
            if (eval.getIdMateria() == idMateria) {
                evaluacionesDelCurso.add(eval);
            }
        }
        return evaluacionesDelCurso;
    }

    // =========================================================================
    // 4. GESTIÓN DE CALIFICACIONES
    // =========================================================================

    public boolean asentarNota(Notas calificacion) {
        if (calificacion == null) return false;

        // Regla de Negocio Crítica: Las notas universitarias van de 0.0 a 5.0
        if (calificacion.getNota() < 0.0 || calificacion.getNota() > 5.0) {
            System.out.println("❌ Lógica Docente: La nota ingresada es inválida (" + calificacion.getNota() + "). Debe ser entre 0.0 y 5.0");
            return false;
        }

        return notasDAO.insertar(calificacion);
    }

    /**
     * Obtiene la lista de estudiantes inscritos en una materia junto con la nota
     * que tienen en una evaluación específica (si ya fue asignada).
     */
    public List<Object[]> listarEstudiantesConNotas(int idMateria, int idEvaluacion) {
        List<Object[]> lista = new ArrayList<>();
        // Consulta SQL sugerida para tu repositorio/DAO:
        // SELECT u.id_usuario, e.id_estudiante, u.nombre, u.apellido, n.nota
        // FROM matriculas m
        // INNER JOIN estudiantes e ON m.id_estudiante = e.id_estudiante
        // INNER JOIN usuarios u ON e.id_usuario = u.id_usuario
        // LEFT JOIN notas n ON n.id_estudiante = e.id_estudiante AND n.id_evaluacion = ?
        // WHERE m.id_materia = ?

        // NOTA: Por ahora simulamos la estructura que tu DAO debe retornar:
        // Cada Object[] contiene: [idEstudiante (int), NombreCompleto (String), NotaActual (Double o String)]

        // Aquí llamarías a tu MatriculasDAO o NotasDAO. Ejemplo simplificado de mapeo:
        try {
            // Reemplazar este bloque por la consulta real a tu DAO
            // lista = notasDAO.obtenerPlanillaNotas(idMateria, idEvaluacion);
        } catch (Exception e) {
            System.err.println("❌ Error al recuperar planilla: " + e.getMessage());
        }

        return lista;
    }

    /**
     * Guarda o actualiza la calificación de un estudiante.
     */
    public boolean guardarCalificacionEstudiante(int idEstudiante, int idEvaluacion, double valorNota) {
        if (valorNota < 0.0 || valorNota > 5.0) return false;

        Notas notaEntidad = new Notas();
        notaEntidad.setIdEstudiante(idEstudiante);
        notaEntidad.setIdEvaluacion(idEvaluacion);
        notaEntidad.setNota(valorNota);

        // Si la nota ya existe en la BD se hace un UPDATE, si no, un INSERT.
        // Tu repositorio 'notasDAO' puede gestionar esto con un méto-do 'guardarOActualizar'
        return notasDAO.insertar(notaEntidad);
    }
}