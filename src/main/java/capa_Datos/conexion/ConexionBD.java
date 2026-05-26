package capa_Datos.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Parámetros de configuración
    private static final String URL = "jdbc:mysql://localhost:3306/gestion_estudiantil?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Combates321529combat321529!";

    private static Connection conexion = null;

    // El constructor privado evita que otras clases creen instancias con 'new'
    private ConexionBD() {}

    public static Connection getConexion() {
        try {
            // Si no existe una conexión previa o fue cerrada, se crea una nueva
            if (conexion == null || conexion.isClosed()) {
                // Registra de forma explícita el driver descargado por Maven
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, USER, PASSWORD);
                //System.out.println("Conexión exitosa con MySQL.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Error: No se encontró el driver de MySQL en el proyecto. Verifique el pom.xml.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Error de conexión: Verifique que el motor MySQL esté ENCENDIDO.");
            e.printStackTrace();
        }
        return conexion;
    }

    public static void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("Conexión cerrada...");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
