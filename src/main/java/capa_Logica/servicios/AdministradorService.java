package capa_Logica.servicios;

import capa_Datos.entidades.Usuarios;
import capa_Datos.repositorios.UsuariosDAO; // Deberá expandir este DAO o crear uno por entidad
import java.util.List;


public class AdministradorService {

    private final UsuariosDAO usuariosDAO = new UsuariosDAO();

    /**
     * CRUD: Registrar un usuario nuevo en el sistema (Pestaña 1)
     */
    public boolean registrarNuevoUsuario(Usuarios nuevoUsuario, List<Integer> idRoles) {
        // REGLA DE NEGOCIO: El correo debe ser institucional y único
        if (!nuevoUsuario.getCorreo().contains("@universidad.edu.co")) {
            System.out.println("Lógica Admin: El correo debe pertenecer al dominio institucional.");
            return false;
        }

//  #TAREA : Mejorar logica seguridad
        // REGLA DE NEGOCIO: checkeo contraseña segura
        if (nuevoUsuario.getPasswordHash().length() < 6) {
            System.out.println("Lógica Admin: La contraseña temporal debe tener al menos 6 caracteres.");
            return false;
        }

        // Ordenar al repositorio insertar en la tabla 'usuarios'
        // boolean exito = usuarioDAO.insertar(nuevoUsuario);

        // REGLA DE NEGOCIO POST-INSERCIÓN: Asignar los roles en 'usuario_roles'
        // if (exito) { usuarioDAO.asignarRoles(nuevoUsuario.getIdUsuario(), idRoles); }

        System.out.println("Lógica Admin: Usuario registrado con éxito con " + idRoles.size() + " roles.");
        return true;
    }

    // =========================================================================
    // CRUD: Usuarios
    // =========================================================================

    public boolean registrarUsuarios(Usuarios usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El objeto Usuario no puede ser nulo.");
        }
        return usuariosDAO.insertar(usuario);
    }

    public Usuarios buscarUsuariosPorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a cero.");
        }
        return usuariosDAO.obtenerPorId(id);
    }

    public List<Usuarios> listarTodosLosUsuarioss() {
        return usuariosDAO.listar();
    }

    public boolean actualizarUsuarios(Usuarios usuarios) {
        if (usuarios == null) {
            throw new IllegalArgumentException("El objeto Usuarios a actualizar no puede ser nulo.");
        }
        return usuariosDAO.actualizar(usuarios);
    }

    public boolean eliminarUsuarios(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID a eliminar debe ser mayor a cero.");
        }
        return usuariosDAO.eliminar(id);
    }
}
