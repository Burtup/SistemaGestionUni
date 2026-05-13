package capa_Logica.servicios;

import capa_Datos.entidades.Usuarios;
import capa_Datos.repositorios.UsuariosDAO;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class AutenticacionService {

    private final UsuariosDAO usuariosDAO = new UsuariosDAO();

    public boolean iniciarSesion(String correo, String passwordPlanos) {

        //  #TAREA mejorar hardtype
        if (correo == null || correo.trim().isEmpty() || passwordPlanos == null || passwordPlanos.trim().isEmpty()) {
            System.out.println("Lógica Login: Campos obligatorios vacíos.");
            return false;
        }

        // Busca el Usuario
        Usuarios usuario = usuariosDAO.buscarPorCorreo(correo);
        if (usuario == null) {
            System.out.println("Lógica Login: Usuario no registrado.");
            return false;
        }

        // BCrypt compara password plano VS hash almacenado
        if (!BCrypt.checkpw(passwordPlanos, usuario.getPasswordHash())) {
            System.out.println("Lógica Login: Contraseña incorrecta.");
            return false;
        }

        // Validación de la columna estado
        if (!usuario.getEstado()) {
            System.out.println("Lógica Login: El usuario se encuentra inactivo.");
            return false;
        }

        // Recuperación de roles desde la tabla intermedia
        List<String> roles = usuariosDAO.obtenerRolesPorUsuario(usuario.getIdUsuario());
        System.out.println("Lógica Login: ¡Acceso concedido!\nBienvenido " + usuario.getNombre());
        System.out.println("Roles detectados: " + roles.toString());

        return true;
    }
}
