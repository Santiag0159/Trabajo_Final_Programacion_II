package hotelera.modelos;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests unitarios para las clases de modelo (Usuario, Clientes, Habitacion y Reserva).
 * Comprueba que los constructores, getters y setters guarden y devuelvan bien los datos.
 */
public class ModelosTest {

    @Test
    void probarUsuarioConstructorYGettersSetters() {
        // Probamos el constructor con parámetros
        Usuario u1 = new Usuario(1, "admin", "1234", "administrador");
        assertEquals(1, u1.getIdUsuario());
        assertEquals("admin", u1.getNombreUsuario());
        assertEquals("1234", u1.getContrasena());
        assertEquals("administrador", u1.getRol());

        // Probamos el constructor vacío + setters
        Usuario u2 = new Usuario();
        u2.setIdUsuario(2);
        u2.setNombreUsuario("recep");
        u2.setContrasena("abcd");
        u2.setRol("recepcion");

        assertEquals(2, u2.getIdUsuario());
        assertEquals("recep", u2.getNombreUsuario());
        assertEquals("abcd", u2.getContrasena());
        assertEquals("recepcion", u2.getRol());
    }

    @Test
    void probarClientesGettersSetters() {
        Clientes c = new Clientes();
        c.setIdCliente(10);
        c.setNombre("Juan");
        c.setApellido("Pérez");
        c.setDni("35123456");
        c.setEmail("juan@mail.com");
        c.setTelefono("2657123456");

        assertEquals(10, c.getIdCliente());
        assertEquals("Juan", c.getNombre());
        assertEquals("Pérez", c.getApellido());
        assertEquals("35123456", c.getDni());
        assertEquals("juan@mail.com", c.getEmail());
        assertEquals("2657123456", c.getTelefono());
    }

    @Test
    void probarHabitacionGettersSetters() {
        Habitacion h = new Habitacion();
        h.setIdHabitacion(5);
        h.setNumero(204);
        h.setTipo("Doble");
        h.setPrecio(32500.0);

        assertEquals(5, h.getIdHabitacion());
        assertEquals(204, h.getNumero());
        assertEquals("Doble", h.getTipo());
        assertEquals(32500.0, h.getPrecio(), 0.001);
    }

    @Test
    void probarReservaGettersSetters() {
        Clientes cliente = new Clientes();
        cliente.setIdCliente(1);

        Habitacion habitacion = new Habitacion();
        habitacion.setIdHabitacion(2);

        LocalDate ingreso = LocalDate.of(2026, 8, 1);
        LocalDate salida = LocalDate.of(2026, 8, 5);

        Reserva r = new Reserva();
        r.setIdReserva(99);
        r.setCliente(cliente);
        r.setHabitacion(habitacion);
        r.setFechaIngreso(ingreso);
        r.setFechaSalida(salida);
        r.setEstado("Confirmada");

        assertEquals(99, r.getIdReserva());
        assertSame(cliente, r.getCliente());
        assertSame(habitacion, r.getHabitacion());
        assertEquals(ingreso, r.getFechaIngreso());
        assertEquals(salida, r.getFechaSalida());
        assertEquals("Confirmada", r.getEstado());
    }
}