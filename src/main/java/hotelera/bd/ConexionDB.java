package hotelera.bd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
<<<<<<< HEAD

    // Valores por defecto para la aplicación real (MySQL en XAMPP)
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/sistema_hotel?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    // Variables configurables: permiten cambiar a la base H2 en memoria durante los tests
    private static String url = DEFAULT_URL;
    private static String user = DEFAULT_USER;
    private static String password = DEFAULT_PASSWORD;

    /**
     * Permite redirigir la conexión hacia otra base de datos (por ejemplo, H2 en memoria
     * durante la ejecución de tests automatizados) sin modificar el código de los DAOs.
     */
    public static void configurar(String nuevaUrl, String nuevoUser, String nuevaPassword) {
        url = nuevaUrl;
        user = nuevoUser;
        password = nuevaPassword;
    }

    /**
     * Restaura los parámetros originales de MySQL luego de terminar cada test.
     */
    public static void restaurarConfiguracionPorDefecto() {
        url = DEFAULT_URL;
        user = DEFAULT_USER;
        password = DEFAULT_PASSWORD;
    }

    public static Connection conectar() {
        try {
            // DriverManager detecta automáticamente el driver JDBC (MySQL o H2) según la URL
            Connection conn = DriverManager.getConnection(url, user, password);
            return conn;
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
            return null;
=======
    private static final String URL = "jdbc:mysql://localhost:3306/sistema_hotelera?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // mi contraseña
    
    public static Connection conectar() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el controlador JDBC de MySQL.", e);
>>>>>>> ecc70a1b49c1eef7085f5362dc5a3bd02a08e967
        }
    }
}