package capa_Datos.conexion;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

public class ConexionBDTest {

    @Test
    public void probarConexionAMySQL() {
        System.out.println("🔄 Iniciando prueba de conexión a BD:...");

        // Intentar obtener la conexión Singleton
        Connection conexion = ConexionBD.getConexion();

        // Verificaciones de ingeniería de software (Aserciones)
        assertNotNull(conexion, "La conexión no debería ser nula.");

        try {
            assertFalse(conexion.isClosed(), "La conexión debería estar abierta y activa.");
            System.out.println("✅ PRUEBA SUPERADA: Java se conectó exitosamente a MySQL en la unidad D.");
        } catch (SQLException e) {
            fail("Ocurrió un error al validar el estado de la conexión: " + e.getMessage());
        } finally {
            // Cerrar el canal al terminar el test
            ConexionBD.cerrarConexion();
        }
    }
}
