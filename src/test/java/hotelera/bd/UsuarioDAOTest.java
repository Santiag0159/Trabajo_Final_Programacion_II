package hotelera.bd;

import hotelera.modelos.Usuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración para UsuarioDAO usando base de datos H2 en memoria.
 * Verifica el alta de usuarios, la validación de login y la búsqueda por ID.
 */
public class UsuarioDAOTest {

    private UsuarioDAO dao;

    // Se ejecuta automáticamente ANTES de cada @Test para tener tablas limpias
    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.inicializarBD();
        dao = new UsuarioDAO();
    }

    // Se ejecuta automáticamente DESPUÉS de cada @Test para restaurar MySQL
    @AfterEach
    void tearDown() {
        TestDatabaseHelper.restaurarBD();
    }

    @Test
    void crearUsuarioYValidarLoginExitoso() {
        // Arrange (Preparar): creamos un usuario de prueba
        Usuario nuevo = new Usuario();
        nuevo.setNombreUsuario("admin");
        nuevo.setContrasena("1234");
        nuevo.setRol("administrador");

        // Act (Actuar): lo guardamos en H2 e intentamos iniciar sesión
        boolean creado = dao.crearUsuario(nuevo);
        Usuario logueado = dao.validarLogin("admin", "1234");

        // Assert (Verificar): comprobamos que se guardó y que el login devolvió los datos correctos
        assertTrue(creado, "El usuario debería haberse creado correctamente");
        assertNotNull(logueado, "El login con credenciales válidas no debe devolver null");
        assertEquals("admin", logueado.getNombreUsuario());
        assertEquals("administrador", logueado.getRol());
    }

    @Test
    void validarLoginConContrasenaIncorrectaDevuelveNull() {
        // Arrange: insertamos un usuario válido
        Usuario nuevo = new Usuario();
        nuevo.setNombreUsuario("recepcionista");
        nuevo.setContrasena("claveSegura");
        nuevo.setRol("recepcion");
        dao.crearUsuario(nuevo);

        // Act: intentamos loguear con una contraseña equivocada
        Usuario resultado = dao.validarLogin("recepcionista", "claveMala");

        // Assert: el DAO debe rechazar el acceso devolviendo null
        assertNull(resultado, "El login con contraseña incorrecta debe devolver null");
    }

    @Test
    void obtenerPorIdDevuelveUsuarioSiExisteYNullSiNoExiste() {
        // Arrange: creamos un usuario (en tablas limpias toma el id_usuario = 1)
        Usuario nuevo = new Usuario();
        nuevo.setNombreUsuario("nery");
        nuevo.setContrasena("pass123");
        nuevo.setRol("administrador");
        dao.crearUsuario(nuevo);

        // Act: buscamos un ID existente y uno inexistente
        Usuario encontrado = dao.obtenerPorId(1);
        Usuario inexistente = dao.obtenerPorId(999);

        // Assert: verificamos ambos casos
        assertNotNull(encontrado, "Debería encontrar al usuario con ID 1");
        assertEquals("nery", encontrado.getNombreUsuario());
        assertNull(inexistente, "Un ID inexistente debe devolver null");
    }
}