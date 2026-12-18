package hotelera.bd;

import hotelera.modelos.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {
    
    public boolean guardar(Reserva reserva) {
        String sql = "INSERT INTO reservas (id_cliente, id_habitacion, fecha_ingreso, fecha_salida, estado) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, reserva.getCliente().getIdCliente());
            ps.setInt(2, reserva.getHabitacion().getIdHabitacion());
            ps.setDate(3, Date.valueOf(reserva.getFechaIngreso()));
            ps.setDate(4, Date.valueOf(reserva.getFechaSalida()));
            ps.setString(5, reserva.getEstado());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    reserva.setIdReserva(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public Reserva obtenerPorId(int id) {
        String sql = "SELECT r.*, c.*, h.* FROM reservas r "
                   + "JOIN clientes c ON r.id_cliente = c.id_cliente "
                   + "JOIN habitaciones h ON r.id_habitacion = h.id_habitacion "
                   + "WHERE r.id_reserva = ?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapearReserva(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Reserva> listarTodas() {
        List<Reserva> list = new ArrayList<>();
        String sql = "SELECT r.*, c.*, h.* FROM reservas r "
                   + "JOIN clientes c ON r.id_cliente = c.id_cliente "
                   + "JOIN habitaciones h ON r.id_habitacion = h.id_habitacion";
        try (Connection conn = ConexionDB.conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapearReserva(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public boolean actualizar(Reserva reserva) {
        String sql = "UPDATE reservas SET id_cliente=?, id_habitacion=?, fecha_ingreso=?, fecha_salida=?, estado=? WHERE id_reserva=?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reserva.getCliente().getIdCliente());
            ps.setInt(2, reserva.getHabitacion().getIdHabitacion());
            ps.setDate(3, Date.valueOf(reserva.getFechaIngreso()));
            ps.setDate(4, Date.valueOf(reserva.getFechaSalida()));
            ps.setString(5, reserva.getEstado());
            ps.setInt(6, reserva.getIdReserva());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean cancelar(int idReserva) {
        String sql = "UPDATE reservas SET estado='cancelada' WHERE id_reserva=?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
// Mapea una fila del ResultSet a un objeto Reserva completo (con su Cliente y Habitación).
    // Se usan nombres de columna sin prefijo de tabla (ej. "id_cliente" en vez de "c.id_cliente")
    // para respetar el estándar JDBC y asegurar compatibilidad tanto con MySQL como con H2 en los tests.
    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        Clientes cliente = new Clientes();
        cliente.setIdCliente(rs.getInt("id_cliente"));
        cliente.setNombre(rs.getString("nombre"));
        cliente.setApellido(rs.getString("apellido"));
        cliente.setDni(rs.getString("dni"));
        cliente.setEmail(rs.getString("email"));
        cliente.setTelefono(rs.getString("telefono"));
        
        Habitacion habitacion = new Habitacion();
        habitacion.setIdHabitacion(rs.getInt("id_habitacion"));
        habitacion.setNumero(rs.getInt("numero"));
        habitacion.setTipo(rs.getString("tipo"));
        habitacion.setPrecio(rs.getDouble("precio"));
        
        Reserva reserva = new Reserva();
        reserva.setIdReserva(rs.getInt("id_reserva"));
        reserva.setCliente(cliente);
        reserva.setHabitacion(habitacion);
        reserva.setFechaIngreso(rs.getDate("fecha_ingreso").toLocalDate());
        reserva.setFechaSalida(rs.getDate("fecha_salida").toLocalDate());
        reserva.setEstado(rs.getString("estado"));
        return reserva;
    }

    public long contarReservasActivas() {
    String sql = "SELECT COUNT(*) FROM reservas WHERE estado = 'activa'";
    try (Connection conn = ConexionDB.conectar();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getLong(1);
    } catch (SQLException e) { e.printStackTrace(); }
    return 0;
}


    public long contarHabitacionesOcupadas() {
    String sql = "SELECT COUNT(DISTINCT id_habitacion) FROM reservas "
               + "WHERE estado = 'activa' "
               + "AND fecha_ingreso <= CURDATE() "
               + "AND fecha_salida >= CURDATE()";
    try (Connection conn = ConexionDB.conectar();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getLong(1);
    } catch (SQLException e) { e.printStackTrace(); }
    return 0;
    }
    public List<Integer> getHabitacionesOcupadasHoy(){
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT DISTINCT id_habitacion FROM reservas WHERE estado = 'activa' AND fecha_ingreso <= CURDATE() AND fecha_salida >= CURDATE()";
    try (Connection conn = ConexionDB.conectar();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            ids.add(rs.getInt("id_habitacion"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return ids;
    }
    
    // ============ MÉTODOS DE BÚSQUEDA CON LIKE ============
    
    public List<Reserva> buscarPorDni(String dni) {
        List<Reserva> list = new ArrayList<>();
        String sql = "SELECT r.*, c.*, h.* FROM reservas r "
                   + "JOIN clientes c ON r.id_cliente = c.id_cliente "
                   + "JOIN habitaciones h ON r.id_habitacion = h.id_habitacion "
                   + "WHERE c.dni LIKE ?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + dni + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapearReserva(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Reserva> buscarPorNombre(String nombre) {
        List<Reserva> list = new ArrayList<>();
        String sql = "SELECT r.*, c.*, h.* FROM reservas r "
                   + "JOIN clientes c ON r.id_cliente = c.id_cliente "
                   + "JOIN habitaciones h ON r.id_habitacion = h.id_habitacion "
                   + "WHERE CONCAT(c.nombre, ' ', c.apellido) LIKE ?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapearReserva(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Reserva> buscarPorHabitacion(int numeroHabitacion) {
        List<Reserva> list = new ArrayList<>();
        String sql = "SELECT r.*, c.*, h.* FROM reservas r "
                   + "JOIN clientes c ON r.id_cliente = c.id_cliente "
                   + "JOIN habitaciones h ON r.id_habitacion = h.id_habitacion "
                   + "WHERE h.numero = ?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numeroHabitacion);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapearReserva(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Reserva> buscarCombinado(String dni, String nombre, Integer numeroHabitacion) {
        List<Reserva> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT r.*, c.*, h.* FROM reservas r "
            + "JOIN clientes c ON r.id_cliente = c.id_cliente "
            + "JOIN habitaciones h ON r.id_habitacion = h.id_habitacion "
            + "WHERE 1=1"
        );
        
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(buildSearchQuery(sql, dni, nombre, numeroHabitacion))) {
            
            int index = 1;
            if (dni != null && !dni.isEmpty()) {
                ps.setString(index++, "%" + dni + "%");
            }
            if (nombre != null && !nombre.isEmpty()) {
                ps.setString(index++, "%" + nombre + "%");
            }
            if (numeroHabitacion != null) {
                ps.setInt(index++, numeroHabitacion);
            }
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapearReserva(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    private String buildSearchQuery(StringBuilder sql, String dni, String nombre, Integer numeroHabitacion) {
        if (dni != null && !dni.isEmpty()) {
            sql.append(" AND c.dni LIKE ?");
        }
        if (nombre != null && !nombre.isEmpty()) {
            sql.append(" AND CONCAT(c.nombre, ' ', c.apellido) LIKE ?");
        }
        if (numeroHabitacion != null) {
            sql.append(" AND h.numero = ?");
        }
        return sql.toString();
    }
}