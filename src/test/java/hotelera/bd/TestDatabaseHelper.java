package hotelera.bd;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Clase auxiliar para los tests de integración con la base de datos.
 * Configura una base H2 en memoria RAM (compatible con MySQL) y carga
 * las tablas desde sql/bd-hotel.sql antes de cada prueba.
 */
public class TestDatabaseHelper {

    // URL de H2 en memoria configurada en modo compatibilidad MySQL
    private static final String H2_URL = "jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE";
    private static final String H2_USER = "sa";
    private static final String H2_PASS = "";

    /**
     * Redirige ConexionDB hacia H2, limpia cualquier dato previo y
     * crea las 4 tablas ejecutando el script real del proyecto.
     */
    public static void inicializarBD() throws Exception {
        // 1. Apuntamos ConexionDB a la base en memoria H2
        ConexionDB.configurar(H2_URL, H2_USER, H2_PASS);

        try (Connection conn = ConexionDB.conectar();
             Statement st = conn.createStatement()) {

            // 2. Limpiamos cualquier tabla o dato de pruebas anteriores
            st.execute("DROP ALL OBJECTS");

            // 3. Leemos sql/bd-hotel.sql y quitamos los comentarios de bloque (/* ... */)
            String scriptSql = Files.readString(Path.of("sql/bd-hotel.sql"))
                    .replaceAll("/\\*[\\s\\S]*?\\*/", "");

            // 4. Ejecutamos cada sentencia SQL, salteando las que H2 no usa o que cargan datos fijos
            for (String sentencia : scriptSql.split(";")) {
                String sqlLimpia = sentencia.trim();
                String sqlMayus = sqlLimpia.toUpperCase();
                if (!sqlLimpia.isEmpty()
                        && !sqlMayus.startsWith("USE ")
                        && !sqlMayus.startsWith("CREATE DATABASE")
                        && !sqlMayus.startsWith("INSERT ")) {
                    st.execute(sqlLimpia);
                }
            }
        }
    }

    /**
     * Restaura la configuración original de MySQL al finalizar cada test.
     */
    public static void restaurarBD() {
        ConexionDB.restaurarConfiguracionPorDefecto();
    }
}