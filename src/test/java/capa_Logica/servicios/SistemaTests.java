package capa_Logica.servicios;

import capa_Datos.entidades.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SistemaTests {

    private AdministradorService adminService;
    private LoginService loginService;
    private DocenteService docenteService;
    private EstudianteService estudianteService;

    @BeforeEach
    void setUp() {
        // Inicializamos los servicios reales con sus DAOs inyectados
        adminService = new AdministradorService();
        loginService = new LoginService();
        docenteService = new DocenteService();
        estudianteService = new EstudianteService();
    }

    // =========================================================
    // CU-01: Inicio de sesión (Login)
    // =========================================================
    @Test
    @Order(1)
    @DisplayName("CU-01: Validar autenticación de usuarios y jBCrypt")
    void testInicioSesion() {
        // Escenario Exitoso
        Usuarios usuarioValido = loginService.autenticar("admin@universidad.edu.co", "123");
        assertNotNull(usuarioValido, "El usuario debe autenticarse exitosamente si las credenciales coinciden y está activo.");

        // Validar que se puedan recuperar los roles del usuario autenticado
        List<Integer> roles = loginService.obtenerRolesUsuario(usuarioValido.getIdUsuario());
        assertNotNull(roles, "El usuario debe tener roles asignados.");
        assertFalse(roles.isEmpty(), "La lista de roles no debe estar vacía.");

        // Escenario Fallido
        Usuarios usuarioInvalido = loginService.autenticar("admin@universidad.edu.co", "claveFalsa");
        assertNull(usuarioInvalido, "El login debe fallar (retornar null) con contraseña incorrecta.");
    }

    // =========================================================
    // CU-02: Gestión de estudiantes (CRUD)
    // =========================================================
    @Test
    @Order(2)
    @DisplayName("CU-02: Creación y baja de estudiantes por el Administrador")
    void testCrudEstudiantes() {
        Usuarios nuevoUsuario = new Usuarios();
        nuevoUsuario.setNombre("Estudiante");
        nuevoUsuario.setApellido("Prueba");
        nuevoUsuario.setCorreo("estudiantePRUEBA@universidad.edu.co");
        nuevoUsuario.setPasswordHash("claveSegura123");

        Estudiantes nuevoEstudiante = new Estudiantes();
        nuevoEstudiante.setCodigoEstudiantil("EST-TEST");
        nuevoEstudiante.setSemestre(1);

        // CREATE
        boolean creado = adminService.registrarYVincularEstudiante(nuevoUsuario, nuevoEstudiante, List.of(3));
        assertTrue(creado, "El estudiante debe crearse correctamente en la base de datos.");

        // READ
        List<Estudiantes> todos = adminService.listarEstudiantes();
        Estudiantes estudianteEnBD = todos.stream()
                .filter(e -> "EST-TEST".equals(e.getCodigoEstudiantil()))
                .findFirst()
                .orElse(null);

        assertNotNull(estudianteEnBD, "Se debe encontrar al estudiante recién registrado.");

        // DELETE (Limpieza para no ensuciar la base de datos demostrativa)
        boolean dadoDeBaja = adminService.darDeBajaEstudiante(estudianteEnBD.getIdEstudiante());
        assertTrue(dadoDeBaja, "El sistema debe permitir eliminar el registro de estudiante.");
        adminService.eliminarUsuario(estudianteEnBD.getIdUsuario());
    }

    // =========================================================
    // CU-03: Registro de Calificaciones (Flujo Completo Docente)
    // =========================================================
    @Test
    @Order(3)
    @DisplayName("CU-03: Docente crea evaluación y asienta notas")
    void testRegistroCalificaciones() {
        // 1. Creamos la Evaluación en la BD
        Evaluaciones nuevaEval = new Evaluaciones();
        nuevaEval.setIdMateria(8);
        nuevaEval.setIdProfesor(7);
        nuevaEval.setNombre("Pruebas Unitarias");
        nuevaEval.setPorcentaje(15.0);
        nuevaEval.setFecha(new java.sql.Date(System.currentTimeMillis()));

        //  Usa el met-odo de pruebas
        int idEvaluacionGenerada = docenteService.crearEvaluacionParaPruebas(nuevaEval);

        // Verificamos que el ID devuelto sea válido
        assertTrue(idEvaluacionGenerada > 0, "La evaluación debe crearse y retornar un ID válido de MySQL.");

        int idEstudiantePrueba = 38;

        // 2. Asentamos la nota usando el ID dinámico que acabamos de crear
        boolean notaGuardada = docenteService.guardarCalificacionEstudiante(idEstudiantePrueba, idEvaluacionGenerada, 4.5);
        assertTrue(notaGuardada, "El sistema debe permitir asentar una nota entre 0.0 y 5.0.");

        // 3. Regla de negocio (Notas fuera de rango)
        boolean notaInvalida = docenteService.guardarCalificacionEstudiante(idEstudiantePrueba, idEvaluacionGenerada, 6.0);
        assertFalse(notaInvalida, "El sistema NO debe permitir registrar notas superiores a 5.0.");
    }

    // =========================================================
    // CU-04: Consulta Académica (Estudiante)
    // =========================================================
    @Test
    @Order(4)
    @DisplayName("CU-04: Estudiante consulta sus notas y su historial")
    void testConsultaAcademica() {
        int idEstudiante = 28; //  ID de estudiante inicial = 28

        // Validamos el mét-odo de notas parciales de EstudianteService
        List<Notas> notasParciales = estudianteService.verMisNotasParciales(idEstudiante);
        assertNotNull(notasParciales, "La lista de notas parciales no debe ser nula.");

        // Validamos el méto-do del historial académico
        List<HistorialAcademico> historial = estudianteService.verMiHistorialAcademico(idEstudiante);
        assertNotNull(historial, "El historial académico no debe ser nulo.");
    }
}