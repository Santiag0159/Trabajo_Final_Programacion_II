package hotelera.bd;

import hotelera.modelos.Clientes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración para ClienteDAO usando H2 en memoria.
 * Verifica el alta de clientes, la búsqueda por DNI y la actualización de datos.
 */
public class ClienteDAOTest {

    private ClienteDAO dao;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.inicializarBD();
        dao = new ClienteDAO();
    }

    @AfterEach
    void tearDown() {
        TestDatabaseHelper.restaurarBD();
    }

    @Test
    void guardarYBuscarPorDniExitoso() {
        // Arrange: creamos un cliente de prueba
        Clientes c = new Clientes();
        c.setNombre("Laura");
        c.setApellido("Gómez");
        c.setDni("34567890");
        c.setEmail("laura@mail.com");
        c.setTelefono("2657001122");

        // Act: lo guardamos y lo volvemos a buscar por DNI
        boolean guardado = dao.guardar(c);
        Clientes encontrado = dao.buscarPorDni("34567890");

        // Assert: verificamos que se guardó, recibió ID autogenerado y coinciden sus datos
        assertTrue(guardado, "El cliente debería haberse guardado");
        assertTrue(c.getIdCliente() > 0, "Debería haberse asignado un ID autogenerado");
        assertNotNull(encontrado, "Debería encontrar el cliente por DNI");
        assertEquals("Laura", encontrado.getNombre());
        assertEquals("Gómez", encontrado.getApellido());
        assertEquals("laura@mail.com", encontrado.getEmail());
    }

    @Test
    void buscarPorDniInexistenteDevuelveNull() {
        Clientes resultado = dao.buscarPorDni("99999999");
        assertNull(resultado, "Un DNI inexistente debe devolver null");
    }

    @Test
    void actualizarClienteModificaDatosCorrectamente() {
        // Arrange: insertamos el cliente original
        Clientes c = new Clientes();
        c.setNombre("Carlos");
        c.setApellido("López");
        c.setDni("28111222");
        c.setEmail("carlos@viejo.com");
        c.setTelefono("111111");
        dao.guardar(c);

        // Act: modificamos sus datos y actualizamos en la BD
        c.setNombre("Carlos Alberto");
        c.setEmail("carlos@nuevo.com");
        c.setTelefono("222222");
        boolean actualizado = dao.actualizar(c);
        Clientes desdeBD = dao.buscarPorDni("28111222");

        // Assert
        assertTrue(actualizado, "La actualización debería devolver true");
        assertEquals("Carlos Alberto", desdeBD.getNombre());
        assertEquals("carlos@nuevo.com", desdeBD.getEmail());
        assertEquals("222222", desdeBD.getTelefono());
    }
}