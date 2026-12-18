package hotelera.bd;

import hotelera.modelos.Clientes;
import hotelera.modelos.Habitacion;
import hotelera.modelos.Reserva;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración para HabitacionDAO usando H2 en memoria.
 * Verifica el listado general, el conteo total y el filtro de disponibilidad por fechas.
 */
public class HabitacionDAOTest {

    private HabitacionDAO habitacionDAO;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.inicializarBD();
        habitacionDAO = new HabitacionDAO();

        // Cargamos 2 habitaciones de prueba directamente en H2
        try (Connection conn = ConexionDB.conectar();
             Statement st = conn.createStatement()) {
            st.execute("INSERT INTO habitaciones (numero, tipo, precio) VALUES (101, 'Simple', 15000.0)");
            st.execute("INSERT INTO habitaciones (numero, tipo, precio) VALUES (102, 'Doble', 25000.0)");
        }
    }

    @AfterEach
    void tearDown() {
        TestDatabaseHelper.restaurarBD();
    }

    @Test
    void listarTodasYContarTotalHabitaciones() {
        List<Habitacion> todas = habitacionDAO.listarTodas();
        long total = habitacionDAO.contarTotalHabitaciones();

        assertEquals(2, todas.size(), "Debería listar las 2 habitaciones cargadas");
        assertEquals(2, total, "El conteo total debe ser 2");
    }

    @Test
    void listarDisponiblesExcluyeHabitacionConReservaActivaSuperpuesta() {
        // Arrange: creamos un cliente y una reserva activa en la habitación 101 del 10 al 15 de julio
        ClienteDAO clienteDAO = new ClienteDAO();
        Clientes c = new Clientes();
        c.setNombre("Ana");
        c.setApellido("Ruiz");
        c.setDni("30123456");
        c.setEmail("ana@mail.com");
        c.setTelefono("123456");
        clienteDAO.guardar(c);

        Habitacion hab101 = habitacionDAO.listarTodas().get(0);

        Reserva r = new Reserva();
        r.setCliente(c);
        r.setHabitacion(hab101);
        r.setFechaIngreso(LocalDate.of(2026, 7, 10));
        r.setFechaSalida(LocalDate.of(2026, 7, 15));
        r.setEstado("activa");
        new ReservaDAO().guardar(r);

        // Act: consultamos disponibilidad del 12 al 14 de julio (se superpone con la reserva)
        List<Habitacion> disponibles = habitacionDAO.listarDisponibles(
                LocalDate.of(2026, 7, 12),
                LocalDate.of(2026, 7, 14)
        );

        // Assert: solo debe quedar disponible la habitación 102
        assertEquals(1, disponibles.size(), "Solo debería haber 1 habitación disponible");
        assertEquals(102, disponibles.get(0).getNumero());
    }
}