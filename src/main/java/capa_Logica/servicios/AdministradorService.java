package capa_Logica.servicios;

import capa_Datos.entidades.*;
import capa_Datos.repositorios.*;

import java.util.ArrayList;
import java.util.List;

public class AdministradorService {

    // Repositorios requeridos para la gestión global del sistema
    private final UsuariosDAO usuariosDAO = new UsuariosDAO();
    private final RolesDAO rolesDAO = new RolesDAO();
    private final UsuarioRolesDAO usuarioRolesDAO = new UsuarioRolesDAO();
    private final ProfesoresDAO profesoresDAO = new ProfesoresDAO();
    private final EstudiantesDAO estudiantesDAO = new EstudiantesDAO();
    private final MateriasDAO materiasDAO = new MateriasDAO();
    private final MateriaPrerrequisitoDAO materiaPrerrequisitoDAO = new MateriaPrerrequisitoDAO();
    private final ProfesorMateriaDAO profesorMateriaDAO = new ProfesorMateriaDAO();
    private final MatriculasDAO matriculasDAO = new MatriculasDAO();
    private final EvaluacionesDAO evaluacionesDAO = new EvaluacionesDAO();
    private final NotasDAO notasDAO = new NotasDAO();
    private final HistorialAcademicoDAO historialAcademicoDAO = new HistorialAcademicoDAO();

    // =========================================================================
    // <editor-fold desc="Gestión Usuarios">
    // =========================================================================

    public boolean registrarNuevoUsuario(Usuarios nuevoUsuario, List<Integer> idRoles) {
        // REGLA DE NEGOCIO: El correo debe ser institucional y único
        if (nuevoUsuario == null || nuevoUsuario.getCorreo() == null) {
            System.out.println("❌ Lógica Admin: Datos de usuario inválidos.");
            return false;
        }

        if (!nuevoUsuario.getCorreo().contains("@universidad.edu.co")) {
            System.out.println("❌ Lógica Admin: El correo debe pertenecer al dominio institucional.");
            return false;
        }

        // REGLA DE NEGOCIO: Chequeo contraseña segura
        if (nuevoUsuario.getPasswordHash() == null || nuevoUsuario.getPasswordHash().length() < 6) {
            System.out.println("❌ Lógica Admin: La contraseña temporal debe tener al menos 6 caracteres.");
            return false;
        }

        // 1. Insertar el usuario base
        boolean insertado = usuariosDAO.insertar(nuevoUsuario);
        if (!insertado) {
            return false;
        }

        // 2. Recuperar el ID generado buscando por su correo único
        Usuarios usuarioRegistrado = usuariosDAO.buscarPorCorreo(nuevoUsuario.getCorreo());
        if (usuarioRegistrado == null) {
            return false;
        }

        // 3. REGLA DE NEGOCIO POST-INSERCIÓN: Asignar los roles correspondientes
        if (idRoles != null && !idRoles.isEmpty()) {
            for (int idRol : idRoles) {
                UsuarioRoles ur = new UsuarioRoles();
                ur.setId_Usuario(usuarioRegistrado.getIdUsuario());
                ur.setId_Rol(idRol);
                usuarioRolesDAO.insertar(ur);
            }
        }

        System.out.println("Lógica Admin: Usuario registrado con éxito con " + (idRoles != null ? idRoles.size() : 0) + " roles.");
        return true;
    }

    public Usuarios buscarUsuarioPorId(int id) {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser mayor a cero.");
        return usuariosDAO.obtenerPorId(id);
    }

    public List<Usuarios> listarTodosLosUsuarios() {
        return usuariosDAO.listar();
    }

    public boolean actualizarUsuario(Usuarios usuario) {
        if (usuario == null) throw new IllegalArgumentException("El objeto Usuario no puede ser nulo.");
        return usuariosDAO.actualizar(usuario);
    }

    public boolean eliminarUsuario(int id) {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser mayor a cero.");
        return usuariosDAO.eliminar(id);
    }

    public List<Roles> obtenerRolesDeUsuario(int idUsuario) {
        List<Roles> rolesAsignados = new ArrayList<>();
        List<UsuarioRoles> relaciones = usuarioRolesDAO.listar();
        List<Roles> todosRoles = rolesDAO.listar();

        for (UsuarioRoles rel : relaciones) {
            if (rel.getId_Usuario() == idUsuario) {
                for (Roles r : todosRoles) {
                    if (r.getId_Rol() == rel.getId_Rol()) {
                        rolesAsignados.add(r);
                        break;
                    }
                }
            }
        }
        return rolesAsignados;
    }




    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión Roles">
    // =========================================================================

    public boolean crearRol(Roles rol) {
        if (rol == null || rol.getNombreRol() == null || rol.getNombreRol().isEmpty()) return false;
        return rolesDAO.insertar(rol);
    }

    public Roles obtenerRolPorId(int id) {
        return rolesDAO.obtenerPorId(id);
    }

    public List<Roles> listarRoles() {
        return rolesDAO.listar();
    }

    public boolean asignarRolAUsuario(int idUsuario, int idRol) {
        UsuarioRoles ur = new UsuarioRoles();
        ur.setId_Usuario(idUsuario);
        ur.setId_Rol(idRol);
        return usuarioRolesDAO.insertar(ur);
    }

    public boolean removerRolDeUsuario(int idUsuario, int idRol) {
        return usuarioRolesDAO.eliminar(idUsuario, idRol);
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión Profesores">
    // =========================================================================

    public boolean vincularProfesor(Profesores profesor) {
        if (profesor == null || profesor.getCodigoDocente() == null) return false;
        // Valida que exista el usuario base primero
        if (usuariosDAO.obtenerPorId(profesor.getIdUsuario()) == null) {
            System.out.println("❌ Lógica Admin: No existe un usuario vinculado para este profesor.");
            return false;
        }
        return profesoresDAO.insertar(profesor);
    }

    public Profesores buscarProfesorPorId(int id) {
        return profesoresDAO.obtenerPorId(id);
    }

    public List<Profesores> listarProfesores() {
        return profesoresDAO.listar();
    }

    public boolean actualizarProfesor(Profesores profesor) {
        if (profesor == null) return false;
        return profesoresDAO.actualizar(profesor);
    }

    public boolean desvincularProfesor(int idProfesor) {
        return profesoresDAO.eliminar(idProfesor);
    }
    public boolean registrarYVincularProfesor(Usuarios usuario, Profesores profesor, List<Integer> idRoles) {
        // 1. Insertar el usuario base y sus roles usando las reglas existentes
        boolean usuarioCreado = registrarNuevoUsuario(usuario, idRoles);
        if (!usuarioCreado) return false;

        // 2. Recuperar el usuario recién creado por su correo único
        Usuarios usuarioRegistrado = usuariosDAO.buscarPorCorreo(usuario.getCorreo());
        if (usuarioRegistrado == null) return false;

        // 3. Inyectar el ID generado al objeto profesor y guardarlo en la tabla profesores
        profesor.setIdUsuario(usuarioRegistrado.getIdUsuario());
        return profesoresDAO.insertar(profesor);
    }


    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión Estudiantes">
    // =========================================================================

    public boolean vincularEstudiante(Estudiantes estudiante) {
        if (estudiante == null || estudiante.getCodigoEstudiantil() == null) return false;
        if (usuariosDAO.obtenerPorId(estudiante.getIdUsuario()) == null) {
            System.out.println("❌ Lógica Admin: No existe un usuario vinculado para este estudiante.");
            return false;
        }
        return estudiantesDAO.insertar(estudiante);
    }

    public Estudiantes buscarEstudiantePorId(int id) {
        return estudiantesDAO.obtenerPorId(id);
    }

    public List<Estudiantes> listarEstudiantes() {
        return estudiantesDAO.listar();
    }

    public boolean actualizarEstudiante(Estudiantes estudiante) {
        if (estudiante == null) return false;
        return estudiantesDAO.actualizar(estudiante);
    }

    public boolean darDeBajaEstudiante(int idEstudiante) {
        return estudiantesDAO.eliminar(idEstudiante);
    }

    public boolean registrarYVincularEstudiante(Usuarios usuario, Estudiantes estudiante, List<Integer> idRoles) {
        // 1. INgresa el usuario base y sus roles
        boolean usuarioCreado = registrarNuevoUsuario(usuario, idRoles);
        if (!usuarioCreado) return false;

        // 2. Recupera el usuario recién creado
        Usuarios usuarioRegistrado = usuariosDAO.buscarPorCorreo(usuario.getCorreo());
        if (usuarioRegistrado == null) return false;

        // 3. Le inyecta el ID generado al estudiante y lo vincula
        estudiante.setIdUsuario(usuarioRegistrado.getIdUsuario());
        return estudiantesDAO.insertar(estudiante);
    }

    // TODO: Revisar logica de esta funcion
    public List<Materias> obtenerMateriasCursadasPorEstudiante(int idEstudiante) {
        List<Materias> cursando = new ArrayList<>();
        List<Matriculas> todasMatriculas = matriculasDAO.listar();
        List<Materias> todasMaterias = materiasDAO.listar();

        for (Matriculas mat : todasMatriculas) {
            if (mat.getIdEstudiante() == idEstudiante && "ACTIVA".equalsIgnoreCase(mat.getEstado())) {
                for (Materias m : todasMaterias) {
                    if (m.getIdMateria() == mat.getIdMateria()) {
                        cursando.add(m);
                        break;
                    }
                }
            }
        }
        return cursando;
    }

    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión Materias y Prerrequisitos">
    // =========================================================================

    public boolean crearMateria(Materias materia) {
        if (materia == null || materia.getCodigo() == null) return false;
        return materiasDAO.insertar(materia);
    }

    public Materias buscarMateriaPorId(int id) {
        return materiasDAO.obtenerPorId(id);
    }

    public List<Materias> listarMaterias() {
        return materiasDAO.listar();
    }

    public boolean actualizarMateria(Materias materia) {
        return materiasDAO.actualizar(materia);
    }

    public boolean eliminarMateria(int id) {
        return materiasDAO.eliminar(id);
    }

    public boolean establecerPrerrequisito(int idMateria, int idPrerrequisito) {
        if (idMateria == idPrerrequisito) {
            System.out.println("❌ Lógica Admin: Una materia no puede ser prerrequisito de sí misma.");
            return false;
        }
        MateriaPrerrequisito mp = new MateriaPrerrequisito();
        mp.setIdMateria(idMateria);
        mp.setIdPrerrequisito(idPrerrequisito);
        return materiaPrerrequisitoDAO.insertar(mp);
    }

    public boolean eliminarPrerrequisito(int idMateria, int idPrerrequisito) {
        return materiaPrerrequisitoDAO.eliminar(idMateria, idPrerrequisito);
    }

    public boolean asignarMateriaAProfesor(ProfesorMateria pm) {
        if (pm == null) return false;
        return profesorMateriaDAO.insertar(pm);
    }

    public List<Materias> obtenerPrerrequisitosDeMateria(int idMateria) {
        List<Materias> requisitos = new ArrayList<>();
        List<MateriaPrerrequisito> relaciones = materiaPrerrequisitoDAO.listar();
        List<Materias> todasMaterias = materiasDAO.listar();

        for (MateriaPrerrequisito mp : relaciones) {
            if (mp.getIdMateria() == idMateria) {
                for (Materias m : todasMaterias) {
                    if (m.getIdMateria() == mp.getIdPrerrequisito()) {
                        requisitos.add(m);
                        break;
                    }
                }
            }
        }
        return requisitos;
    }

    public List<Materias> buscarMateriasPorFiltro(String criterio) {
        List<Materias> filtradas = new ArrayList<>();
        List<Materias> todas = materiasDAO.listar();
        String busqueda = criterio.toLowerCase().trim();

        for (Materias m : todas) {
            if (m.getCodigo().toLowerCase().contains(busqueda) ||
                    m.getNombre().toLowerCase().contains(busqueda)) {
                filtradas.add(m);
            }
        }
        return filtradas;
    }

    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión Matrículas">
    // =========================================================================

    public boolean matricularEstudianteEnMateria(Matriculas matricula) {
        if (matricula == null) return false;
        // REGLA DE NEGOCIO: El estado inicial por defecto debe ser ACTIVA
        if (matricula.getEstado() == null) {
            matricula.setEstado("ACTIVA");
        }
        return matriculasDAO.insertar(matricula);
    }

    public List<Matriculas> listarTodasLasMatriculas() {
        return matriculasDAO.listar();
    }

    public boolean cambiarEstadoMatricula(int idMatricula, String nuevoEstado) {
        Matriculas m = matriculasDAO.obtenerPorId(idMatricula);
        if (m == null) return false;

        m.setEstado(nuevoEstado); // 'ACTIVA', 'CANCELADA', 'FINALIZADA'
        return matriculasDAO.actualizar(m);
    }

    public boolean eliminarMatriculaCompleta(int idMatricula) {
        return matriculasDAO.eliminar(idMatricula);
    }

    public List<Estudiantes> obtenerEstudiantesInscritosEnMateria(int idMateria) {
        List<Estudiantes> inscritos = new ArrayList<>();
        List<Matriculas> todasMatriculas = matriculasDAO.listar();
        List<Estudiantes> todosEstudiantes = estudiantesDAO.listar();

        for (Matriculas m : todasMatriculas) {
            if (m.getIdMateria() == idMateria && "ACTIVA".equalsIgnoreCase(m.getEstado())) {
                for (Estudiantes e : todosEstudiantes) {
                    if (e.getIdEstudiante() == m.getIdEstudiante()) {
                        inscritos.add(e);
                        break;
                    }
                }
            }
        }
        return inscritos;
    }

    public List<Profesores> obtenerProfesoresDeMateria(int idMateria) {
        List<Profesores> asignados = new ArrayList<>();
        List<ProfesorMateria> relaciones = profesorMateriaDAO.listar();
        List<Profesores> todosProfesores = profesoresDAO.listar();

        for (ProfesorMateria pm : relaciones) {
            if (pm.getIdMateria() == idMateria) {
                for (Profesores p : todosProfesores) {
                    if (p.getIdProfesor() == pm.getIdProfesor()) {
                        asignados.add(p);
                        break;
                    }
                }
            }
        }
        return asignados;
    }

    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión Evaluaciones">
    // =========================================================================

    // Aunque los profesores configuran sus evaluaciones, el Administrador audita y puede gestionarlas
    public boolean registrarEvaluacionAuditor(Evaluaciones evaluacion) {
        if (evaluacion == null) return false;
        return evaluacionesDAO.insertar(evaluacion);
    }

    public List<Evaluaciones> listarEvaluacionesGlobales() {
        return evaluacionesDAO.listar();
    }

    public boolean modificarEvaluacion(Evaluaciones evaluacion) {
        return evaluacionesDAO.actualizar(evaluacion);
    }

    public boolean eliminarEvaluacion(int idEvaluacion) {
        return evaluacionesDAO.eliminar(idEvaluacion);
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión Notas">
    // =========================================================================

    public List<Notas> listarTodasLasNotas() {
        return notasDAO.listar();
    }

    public boolean rectificarNotaEstudiante(Notas nota) {
        if (nota == null || nota.getNota() < 0.0 || nota.getNota() > 5.0) {
            System.out.println("❌ Lógica Admin: Rango de calificación fuera de los parámetros permitidos.");
            return false;
        }
        return notasDAO.actualizar(nota);
    }

    public boolean eliminarNotaRegistro(int idNota) {
        return notasDAO.eliminar(idNota);
    }
    // </editor-fold>

    // =========================================================================
    // <editor-fold desc="Gestión Historial Académico">
    // =========================================================================

    public boolean asentarNotaFinalHistorial(HistorialAcademico historial) {
        if (historial == null) return false;

        // REGLA DE NEGOCIO: Automatizar estado aprobatoria según la nota asimilada
        if (historial.getNotaFinal() != null) {
            if (historial.getNotaFinal() >= 3.0) {
                historial.setEstado("APROBADA");
            } else {
                historial.setEstado("REPROBADA");
            }
        }
        return historialAcademicoDAO.insertar(historial);
    }

    public List<HistorialAcademico> obtenerHistorialCompleto() {
        return historialAcademicoDAO.listar();
    }

    public boolean modificarRegistroHistorial(HistorialAcademico historial) {
        return historialAcademicoDAO.actualizar(historial);
    }
    // </editor-fold>
}