package capa_Logica.servicios;

import capa_Datos.entidades.Usuarios;
import capa_Datos.repositorios.UsuariosDAO;
import capa_Datos.repositorios.UsuarioRolesDAO;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

public class LoginService {
    private final UsuariosDAO usuariosDAO = new UsuariosDAO();
    private final UsuarioRolesDAO usuarioRolesDAO = new UsuarioRolesDAO();

    /**
     * Valida las credenciales de un usuario contra la base de datos.
     * @return El objeto Usuarios si es válido, o null si fallaron las credenciales o está inactivo.
     */
    public Usuarios autenticar(String correo, String password) {
        // 1. Intentar buscar el usuario por el correo ingresado
        Usuarios usuario = usuariosDAO.buscarPorCorreo(correo);

        if (usuario == null) {
            System.out.println("❌ Lógica Login: Correo no registrado.");
            return null;
        }

        // 2. Verificar si el usuario está activo en el sistema
        if (!usuario.getEstado()) {
            System.out.println("❌ Lógica Login: El usuario se encuentra inactivo/suspendido.");
            return null;
        }

        // 3. Verificar la contraseña con jBCrypt
        // Compara el texto plano ingresado contra el hash almacenado en la BD
        try {
            if (BCrypt.checkpw(password, usuario.getPasswordHash())) {
                System.out.println("✅ Lógica Login: Credenciales correctas para: " + usuario.getNombre());
                return usuario;
            } else {
                System.out.println("❌ Lógica Login: Contraseña incorrecta.");
            }
        } catch (Exception e) {
            // Por si acaso en tus pruebas insertaste claves en texto plano sin Hash directo en la BD
            if (password.equals(usuario.getPasswordHash())) {
                System.out.println("⚠️ Lógica Login: Contraseña válida (Advertencia: Detectada en texto plano sin Hash).");
                return usuario;
            }
            System.err.println("❌ Error al verificar hash BCrypt: " + e.getMessage());
        }

        return null;
    }

    /**
     * Obtiene los IDs de los roles que tiene asociados un usuario específico.
     */
    public List<Integer> obtenerRolesUsuario(int idUsuario) {
        // Consulta tu tabla intermedia 'usuario_roles' filtrando por el id_usuario
        return usuarioRolesDAO.obtenerRolesPorUsuario(idUsuario);
    }
}