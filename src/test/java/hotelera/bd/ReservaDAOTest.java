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
 * Tests de integración para ReservaDAO usando H2 en memoria.
 * Cubre CRUD de reservas, cancelación, contadores y filtros de búsqueda.
 */
public class ReservaDAOTest {

    private ReservaDAO reservaDAO;
    private Clientes clientePrueba;
    private Habitacion habitacionPrueba;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.inicializarBD();
        reservaDAO = new ReservaDAO();

        // 1. Creamos un cliente base para asociar a las reservas
        ClienteDAO clienteDAO = new ClienteDAO();
        clientePrueba = new Clientes();
        clientePrueba.setNombre("Martín");
        clientePrueba.setApellido("Sosa");
        clientePrueba.setDni("40111222");
        clientePrueba.setEmail("martin@mail.com");
        clientePrueba.setTelefono("2657998877");
        clienteDAO.guardar(clientePrueba);

        // 2. Insertamos una habitación base en H2
        try (Connection conn = ConexionDB.conectar();
             Statement st = conn.createStatement()) {
            st.execute("INSERT INTO habitaciones (numero, tipo, precio) VALUES (201, 'Suite', 40000.0)");
        }
        habitacionPrueba = new HabitacionDAO().listarTodas().get(0);
    }

    @AfterEach
    void tearDown() {
        TestDatabaseHelper.restaurarBD();
    }

    // Método auxiliar para no repetir la creación de una reserva en cada test
    private Reserva crearReservaDePrueba(LocalDate ingreso, LocalDate salida, String estado) {
        Reserva r = new Reserva();
        r.setCliente(clientePrueba);
        r.setHabitacion(habitacionPrueba);
        r.setFechaIngreso(ingreso);
        r.setFechaSalida(salida);
        r.setEstado(estado);
        reservaDAO.guardar(r);
        return r;
    }

    @Test
    void guardarObtenerPorIdYListarTodas() {
        Reserva r = crearReservaDePrueba(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 5), "activa");

        Reserva encontrada = reservaDAO.obtenerPorId(r.getIdReserva());
        List<Reserva> todas = reservaDAO.listarTodas();

        assertTrue(r.getIdReserva() > 0);
        assertNotNull(encontrada, "Debería encontrar la reserva por su ID");
        assertEquals("Martín", encontrada.getCliente().getNombre());
        assertEquals(201, encontrada.getHabitacion().getNumero());
        assertEquals(1, todas.size());
    }

    @Test
    void actualizarYCancelarReserva() {
        Reserva r = crearReservaDePrueba(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 5), "activa");

        // Actualizamos la fecha de salida
        r.setFechaSalida(LocalDate.of(2026, 9, 8));
        assertTrue(reservaDAO.actualizar(r));
        assertEquals(LocalDate.of(2026, 9, 8), reservaDAO.obtenerPorId(r.getIdReserva()).getFechaSalida());

        // Cancelamos la reserva
        assertTrue(reservaDAO.cancelar(r.getIdReserva()));
        assertEquals("cancelada", reservaDAO.obtenerPorId(r.getIdReserva()).getEstado());
    }

    @Test
    void contadoresYHabitacionesOcupadasHoy() {
        // Creamos una reserva activa que incluye el día de hoy
        LocalDate hoy = LocalDate.now();
        crearReservaDePrueba(hoy.minusDays(1), hoy.plusDays(2), "activa");

        assertEquals(1, reservaDAO.contarReservasActivas());
        assertEquals(1, reservaDAO.contarHabitacionesOcupadas());
        List<Integer> ocupadasHoy = reservaDAO.getHabitacionesOcupadasHoy();
        assertTrue(ocupadasHoy.contains(habitacionPrueba.getIdHabitacion()));
    }

@Test
    void busquedaCombinadaPorDniNombreYHabitacion() {
        crearReservaDePrueba(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 3), "activa");

        assertEquals(1, reservaDAO.buscarCombinado("40111", null, null).size());
        assertEquals(1, reservaDAO.buscarCombinado(null, "Martín", null).size());
        assertEquals(1, reservaDAO.buscarCombinado(null, null, 201).size());
        assertEquals(1, reservaDAO.buscarCombinado("40111", "Sosa", 201).size());
        assertEquals(0, reservaDAO.buscarCombinado("99999", null, null).size());
    }
}
