package hotelera.vistas;

import com.toedter.calendar.JDateChooser;
import hotelera.bd.ClienteDAO;
import hotelera.bd.HabitacionDAO;
import hotelera.bd.ReservaDAO;
import hotelera.modelos.Clientes;
import hotelera.modelos.Habitacion;
import hotelera.modelos.Reserva;
import hotelera.util.Calculadorprecio;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

public class EditarReservaFrame extends JFrame {
    private final JTextField txtDni = crearCampo();
    private final JTextField txtNombre = crearCampo();
    private final JTextField txtApellido = crearCampo();
    private final JTextField txtEmail = crearCampo();
    private final JTextField txtTelefono = crearCampo();
    private final JComboBox<String> cbHabitacion = new JComboBox<>();
    private final JDateChooser dcIngreso = new JDateChooser();
    private final JDateChooser dcSalida = new JDateChooser();
    private final JLabel lblTotalHero = new JLabel("$0.00");
    private final JLabel lblNoches = new JLabel("-");
    private final JLabel lblTarifa = new JLabel("-");

    private final HabitacionDAO habDao = new HabitacionDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();
    private final ReservaDAO reservaDao = new ReservaDAO();
    private final Reserva reservaActual;
    private List<Habitacion> habitacionesDisponibles;

    public EditarReservaFrame(Reserva reserva) {
        this.reservaActual = reserva;
        setTitle("Editar Reserva #" + reserva.getIdReserva());
        setSize(820, 560);
        setMinimumSize(new Dimension(680, 500));
        setLocationRelativeTo(null);

        iniciarComponentes();
        cargarDatosReserva();
    }

    private void iniciarComponentes() {
        Color fondo = EstilosApp.color("bg.fondo", "#F6F4EF");
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color fondoResumen = EstilosApp.color("bg.resumen", "#F3EDE2");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color oro = EstilosApp.color("oro", "#B8965A");
        Color oscuro = EstilosApp.color("sidebar.bg", "#11161D");
        Color texto = EstilosApp.color("texto.principal", "#181C22");
        Color sec = EstilosApp.color("texto.secundario", "#6B7280");

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(fondo);
        root.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel titulo = new JLabel("Editar Reserva #" + reservaActual.getIdReserva());
        titulo.setFont(EstilosApp.fuente("fuente.titulo", "Georgia,BOLD,22"));
        titulo.setForeground(texto);
        JLabel sub = new JLabel("Actualizacion de huesped, habitacion y fechas");
        sub.setFont(EstilosApp.fuente("fuente.subtitulo", "Georgia,PLAIN,13"));
        sub.setForeground(sec);
        header.add(titulo);
        header.add(sub);
        root.add(header, BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridLayout(1, 2, 18, 0));
        columnas.setOpaque(false);

        JPanel cardForm = EstilosApp.crearCard(superficie, borde, oro, 20, 22);
        cardForm.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        agregarFila(cardForm, gbc, "DNI:", txtDni);
        agregarFila(cardForm, gbc, "Nombre:", txtNombre);
        agregarFila(cardForm, gbc, "Apellido:", txtApellido);
        agregarFila(cardForm, gbc, "Email:", txtEmail);
        agregarFila(cardForm, gbc, "Telefono:", txtTelefono);

        cbHabitacion.setPreferredSize(new Dimension(0, 34));
        cbHabitacion.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        cbHabitacion.setBackground(superficie);
        cbHabitacion.setBorder(new LineBorder(borde, 1));
        agregarFila(cardForm, gbc, "Habitacion:", cbHabitacion);

        configurarChooser(dcIngreso, superficie, borde);
        agregarFila(cardForm, gbc, "Fecha ingreso:", dcIngreso);

        configurarChooser(dcSalida, superficie, borde);
        dcSalida.setMinSelectableDate(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        agregarFila(cardForm, gbc, "Fecha salida:", dcSalida);

        JPanel cardResumen = EstilosApp.crearCard(superficie, borde, oro, 20, 22);
        cardResumen.setLayout(new BorderLayout(0, 16));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JButton btnCalcular = new JButton("Calcular total");
        btnCalcular.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btnCalcular.setBackground(superficie);
        btnCalcular.setForeground(texto);
        btnCalcular.setFocusPainted(false);
        btnCalcular.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCalcular.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnCalcular.setBorder(new CompoundBorder(new LineBorder(oro, 1), new EmptyBorder(9, 14, 9, 14)));
        btnCalcular.addActionListener(e -> calcular());

        JPanel cajaTotal = EstilosApp.crearCard(fondoResumen, borde, null, 16, 16);
        cajaTotal.setLayout(new BoxLayout(cajaTotal, BoxLayout.Y_AXIS));
        JLabel lblCap = new JLabel("Total:");
        lblCap.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblCap.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,12"));
        lblCap.setForeground(sec);
        lblTotalHero.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTotalHero.setFont(EstilosApp.fuente("fuente.total", "Georgia,BOLD,28"));
        lblTotalHero.setForeground(texto);
        cajaTotal.add(lblCap);
        cajaTotal.add(lblTotalHero);

        top.add(btnCalcular);
        top.add(Box.createRigidArea(new Dimension(0, 14)));
        top.add(cajaTotal);

        JPanel detalle = new JPanel(new GridLayout(2, 2, 8, 8));
        detalle.setOpaque(false);
        detalle.add(crearEtiqueta("Noches:", sec));
        detalle.add(alinearDerecha(lblNoches, texto));
        detalle.add(crearEtiqueta("Tarifa por noche:", sec));
        detalle.add(alinearDerecha(lblTarifa, texto));

        JButton btnGuardar = new JButton("Guardar reserva");
        btnGuardar.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btnGuardar.setBackground(oscuro);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.setPreferredSize(new Dimension(0, 44));
        btnGuardar.setBorder(new CompoundBorder(new LineBorder(oro, 1), new EmptyBorder(10, 16, 10, 16)));
        btnGuardar.addActionListener(e -> guardar());

        JPanel bottom = new JPanel(new BorderLayout(0, 14));
        bottom.setOpaque(false);
        bottom.add(detalle, BorderLayout.CENTER);
        bottom.add(btnGuardar, BorderLayout.SOUTH);

        cardResumen.add(top, BorderLayout.NORTH);
        cardResumen.add(bottom, BorderLayout.SOUTH);

        columnas.add(cardForm);
        columnas.add(cardResumen);
        root.add(columnas, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void cargarDatosReserva() {
        LocalDate hoy = LocalDate.now().plusDays(1);
        habitacionesDisponibles = habDao.listarDisponibles(hoy, hoy.plusDays(2));
        cbHabitacion.removeAllItems();
        for (Habitacion h : habitacionesDisponibles) {
            cbHabitacion.addItem(h.getNumero() + " - " + h.getTipo() + " ($" + h.getPrecio() + ")");
        }

        Habitacion actual = reservaActual.getHabitacion();
        cbHabitacion.addItem(actual.getNumero() + " - " + actual.getTipo() + " ($" + actual.getPrecio() + ")");
        cbHabitacion.setSelectedIndex(cbHabitacion.getItemCount() - 1);

        txtDni.setText(reservaActual.getCliente().getDni());
        txtNombre.setText(reservaActual.getCliente().getNombre());
        txtApellido.setText(reservaActual.getCliente().getApellido());
        txtEmail.setText(reservaActual.getCliente().getEmail());
        txtTelefono.setText(reservaActual.getCliente().getTelefono());

        dcIngreso.setDate(Date.from(reservaActual.getFechaIngreso().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        dcSalida.setDate(Date.from(reservaActual.getFechaSalida().atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    private Habitacion obtenerHabitacionSeleccionada() {
        int idx = cbHabitacion.getSelectedIndex();
        if (idx < 0) return null;
        if (idx == cbHabitacion.getItemCount() - 1) {
            return reservaActual.getHabitacion();
        }
        return habitacionesDisponibles.get(idx);
    }

    private void calcular() {
        if (dcIngreso.getDate() == null || dcSalida.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione ambas fechas");
            return;
        }
        LocalDate ingreso = dcIngreso.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate salida = dcSalida.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        if (salida.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "La fecha de salida no puede ser anterior a hoy");
            return;
        }
        if (!salida.isAfter(ingreso)) {
            JOptionPane.showMessageDialog(this, "Fecha de salida debe ser posterior a ingreso");
            return;
        }
        Habitacion h = obtenerHabitacionSeleccionada();
        if (h == null) return;

        long dias = Calculadorprecio.calcularDias(ingreso, salida);
        double total = Calculadorprecio.calcularTotal(dias, h.getPrecio());
        lblNoches.setText(String.valueOf(ChronoUnit.DAYS.between(ingreso, salida)));
        lblTarifa.setText("$" + h.getPrecio());
        lblTotalHero.setText(String.format("$%.2f", total));
    }

    private void guardar() {
        try {
            String dni = txtDni.getText().trim();
            if (dni.isEmpty()) throw new Exception("DNI obligatorio");

            Clientes cliente = clienteDao.buscarPorDni(dni);
            if (cliente == null) {
                cliente = new Clientes();
                cliente.setDni(dni);
                cliente.setNombre(txtNombre.getText().trim());
                cliente.setApellido(txtApellido.getText().trim());
                cliente.setEmail(txtEmail.getText().trim());
                cliente.setTelefono(txtTelefono.getText().trim());
                if (!clienteDao.guardar(cliente)) throw new Exception("Error al guardar el nuevo cliente");
            } else {
                cliente.setNombre(txtNombre.getText().trim());
                cliente.setApellido(txtApellido.getText().trim());
                cliente.setEmail(txtEmail.getText().trim());
                cliente.setTelefono(txtTelefono.getText().trim());
                clienteDao.actualizar(cliente);
            }

            Habitacion hab = obtenerHabitacionSeleccionada();
            if (hab == null) throw new Exception("Seleccione una habitacion");

            LocalDate ingreso = dcIngreso.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate salida = dcSalida.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (salida.isBefore(LocalDate.now())) {
                throw new Exception("La fecha de salida no puede ser anterior a hoy");
            }
            if (!salida.isAfter(ingreso)) {
                throw new Exception("Fecha de salida debe ser posterior a ingreso");
            }

            reservaActual.setCliente(cliente);
            reservaActual.setHabitacion(hab);
            reservaActual.setFechaIngreso(ingreso);
            reservaActual.setFechaSalida(salida);

            if (reservaDao.actualizar(reservaActual)) {
                JOptionPane.showMessageDialog(this, "Reserva actualizada con exito.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar la reserva.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void agregarFila(JPanel card, GridBagConstraints gbc, String etiqueta, JComponent campo) {
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        lbl.setForeground(EstilosApp.color("texto.principal", "#181C22"));
        card.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        gbc.insets = new Insets(6, 0, 6, 0);
        card.add(campo, gbc);
        gbc.insets = new Insets(6, 0, 6, 10);
    }

    private void configurarChooser(JDateChooser chooser, Color fondo, Color borde) {
        chooser.setPreferredSize(new Dimension(0, 34));
        chooser.setDateFormatString("yyyy-MM-dd");
        chooser.setBackground(fondo);
        chooser.setBorder(new LineBorder(borde, 1));
    }

    private JTextField crearCampo() {
        JTextField txt = new JTextField();
        txt.setPreferredSize(new Dimension(0, 34));
        txt.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        txt.setBackground(EstilosApp.color("bg.superficie", "#FFFFFF"));
        txt.setForeground(EstilosApp.color("texto.principal", "#181C22"));
        txt.setBorder(new CompoundBorder(
            new LineBorder(EstilosApp.color("borde", "#E0DBD1"), 1),
            new EmptyBorder(5, 10, 5, 10)));
        return txt;
    }

    private JLabel crearEtiqueta(String texto, Color color) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        lbl.setForeground(color);
        return lbl;
    }

    private JLabel alinearDerecha(JLabel lbl, Color color) {
        lbl.setHorizontalAlignment(SwingConstants.RIGHT);
        lbl.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        lbl.setForeground(color);
        return lbl;
    }
}