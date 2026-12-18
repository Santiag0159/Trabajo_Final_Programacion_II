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

public class ReservaFormPanel extends JPanel {
    private final JTextField txtDni = crearCampo();
    private final JTextField txtNombre = crearCampo();
    private final JTextField txtApellido = crearCampo();
    private final JTextField txtEmail = crearCampo();
    private final JTextField txtTelefono = crearCampo();
    private final JComboBox<String> cbHabitacion = new JComboBox<>();
    private final JDateChooser dcIngreso = new JDateChooser();
    private final JDateChooser dcSalida = new JDateChooser();
    private final JLabel lblTotalHero = new JLabel("$0.00");
    private final JLabel lblTotalResumen = new JLabel("$0.00");
    private final JLabel lblNoches = new JLabel("-");
    private final JLabel lblTarifa = new JLabel("-");

    private final HabitacionDAO habDao = new HabitacionDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();
    private final ReservaDAO reservaDao = new ReservaDAO();
    private List<Habitacion> habitacionesDisponibles;

    public ReservaFormPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(EstilosApp.color("bg.fondo", "#F6F4EF"));
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(crearEncabezado(), BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridLayout(1, 2, 22, 0));
        columnas.setOpaque(false);
        columnas.add(crearCardFormulario());
        columnas.add(crearCardResumen());
        add(columnas, BorderLayout.CENTER);

        cargarHabitacionesDisponibles();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel titulo = new JLabel("Nueva Reserva");
        titulo.setFont(EstilosApp.fuente("fuente.titulo", "Georgia,BOLD,24"));
        titulo.setForeground(EstilosApp.color("texto.principal", "#181C22"));

        JLabel sub = new JLabel("Formulario de registro y asignacion de estadias");
        sub.setFont(EstilosApp.fuente("fuente.subtitulo", "Georgia,PLAIN,13"));
        sub.setForeground(EstilosApp.color("texto.secundario", "#6B7280"));

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 3)));
        panel.add(sub);
        return panel;
    }

    private JPanel crearCardFormulario() {
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color oro = EstilosApp.color("oro", "#B8965A");

        JPanel card = EstilosApp.crearCard(superficie, borde, oro, 24, 26);
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 0, 7, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        JLabel seccion = new JLabel("Datos del Huesped y Estadia");
        seccion.setFont(EstilosApp.fuente("fuente.seccion", "Georgia,BOLD,16"));
        seccion.setForeground(EstilosApp.color("texto.principal", "#181C22"));
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(seccion, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(7, 0, 7, 12);

        agregarFila(card, gbc, "DNI:", txtDni);
        agregarFila(card, gbc, "Nombre:", txtNombre);
        agregarFila(card, gbc, "Apellido:", txtApellido);
        agregarFila(card, gbc, "Email:", txtEmail);
        agregarFila(card, gbc, "Telefono:", txtTelefono);

        cbHabitacion.setPreferredSize(new Dimension(0, 36));
        cbHabitacion.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        cbHabitacion.setBackground(superficie);
        cbHabitacion.setBorder(new LineBorder(borde, 1));
        agregarFila(card, gbc, "Habitacion:", cbHabitacion);

        configurarChooser(dcIngreso, superficie, borde);
        agregarFila(card, gbc, "Fecha ingreso:", dcIngreso);

        configurarChooser(dcSalida, superficie, borde);
        dcSalida.setMinSelectableDate(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        agregarFila(card, gbc, "Fecha salida:", dcSalida);

        return card;
    }

    private JPanel crearCardResumen() {
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color fondoResumen = EstilosApp.color("bg.resumen", "#F3EDE2");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color oro = EstilosApp.color("oro", "#B8965A");
        Color oscuro = EstilosApp.color("sidebar.bg", "#11161D");
        Color texto = EstilosApp.color("texto.principal", "#181C22");
        Color sec = EstilosApp.color("texto.secundario", "#6B7280");

        JPanel card = EstilosApp.crearCard(superficie, borde, oro, 24, 26);
        card.setLayout(new BorderLayout(0, 18));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JLabel titulo = new JLabel("Resumen de Reserva");
        titulo.setFont(EstilosApp.fuente("fuente.seccion", "Georgia,BOLD,16"));
        titulo.setForeground(texto);

        JLabel kicker = new JLabel("CALCULO Y CONFIRMACION");
        kicker.setFont(new Font("Segoe UI", Font.BOLD, 10));
        kicker.setForeground(oro);

        JButton btnCalcular = new JButton("Calcular total");
        btnCalcular.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btnCalcular.setBackground(superficie);
        btnCalcular.setForeground(texto);
        btnCalcular.setFocusPainted(false);
        btnCalcular.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCalcular.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnCalcular.setBorder(new CompoundBorder(new LineBorder(oro, 1), new EmptyBorder(10, 14, 10, 14)));
        btnCalcular.addActionListener(e -> calcular());

        JPanel cajaTotal = EstilosApp.crearCard(fondoResumen, borde, null, 18, 18);
        cajaTotal.setLayout(new BoxLayout(cajaTotal, BoxLayout.Y_AXIS));

        JLabel lblCaption = new JLabel("Total:");
        lblCaption.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblCaption.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        lblCaption.setForeground(sec);

        lblTotalHero.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTotalHero.setFont(EstilosApp.fuente("fuente.total", "Georgia,BOLD,30"));
        lblTotalHero.setForeground(texto);

        cajaTotal.add(lblCaption);
        cajaTotal.add(Box.createRigidArea(new Dimension(0, 4)));
        cajaTotal.add(lblTotalHero);

        top.add(titulo);
        top.add(Box.createRigidArea(new Dimension(0, 2)));
        top.add(kicker);
        top.add(Box.createRigidArea(new Dimension(0, 16)));
        top.add(btnCalcular);
        top.add(Box.createRigidArea(new Dimension(0, 14)));
        top.add(cajaTotal);

        JPanel detalle = new JPanel(new GridLayout(3, 2, 8, 8));
        detalle.setOpaque(false);
        detalle.add(crearEtiqueta("Noches:", sec, false));
        detalle.add(alinearDerecha(lblNoches, texto));
        detalle.add(crearEtiqueta("Tarifa por noche:", sec, false));
        detalle.add(alinearDerecha(lblTarifa, texto));
        detalle.add(crearEtiqueta("Total:", texto, true));
        detalle.add(alinearDerecha(lblTotalResumen, texto));

        JButton btnGuardar = new JButton("Guardar reserva");
        btnGuardar.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btnGuardar.setBackground(oscuro);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.setPreferredSize(new Dimension(0, 46));
        btnGuardar.setBorder(new CompoundBorder(new LineBorder(oro, 1), new EmptyBorder(10, 18, 10, 18)));
        btnGuardar.addActionListener(e -> guardar());

        JPanel bottom = new JPanel(new BorderLayout(0, 16));
        bottom.setOpaque(false);
        bottom.add(detalle, BorderLayout.CENTER);
        bottom.add(btnGuardar, BorderLayout.SOUTH);

        card.add(top, BorderLayout.NORTH);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void configurarChooser(JDateChooser chooser, Color fondo, Color borde) {
        chooser.setPreferredSize(new Dimension(0, 36));
        chooser.setDateFormatString("yyyy-MM-dd");
        chooser.setBackground(fondo);
        chooser.setBorder(new LineBorder(borde, 1));
    }

    private void agregarFila(JPanel card, GridBagConstraints gbc, String etiqueta, JComponent campo) {
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        lbl.setForeground(EstilosApp.color("texto.principal", "#181C22"));
        card.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(7, 0, 7, 0);
        card.add(campo, gbc);
        gbc.insets = new Insets(7, 0, 7, 12);
    }

    private JTextField crearCampo() {
        JTextField txt = new JTextField();
        txt.setPreferredSize(new Dimension(0, 36));
        txt.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        txt.setBackground(EstilosApp.color("bg.superficie", "#FFFFFF"));
        txt.setForeground(EstilosApp.color("texto.principal", "#181C22"));
        txt.setBorder(new CompoundBorder(
            new LineBorder(EstilosApp.color("borde", "#E0DBD1"), 1),
            new EmptyBorder(6, 10, 6, 10)));
        return txt;
    }

    private JLabel crearEtiqueta(String texto, Color color, boolean bold) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(EstilosApp.fuente(bold ? "fuente.ui.bold" : "fuente.ui", bold ? "Segoe UI,BOLD,13" : "Segoe UI,PLAIN,13"));
        lbl.setForeground(color);
        return lbl;
    }

    private JLabel alinearDerecha(JLabel lbl, Color color) {
        lbl.setHorizontalAlignment(SwingConstants.RIGHT);
        lbl.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        lbl.setForeground(color);
        return lbl;
    }

    private void cargarHabitacionesDisponibles() {
        LocalDate ingreso = LocalDate.now().plusDays(1);
        LocalDate salida = ingreso.plusDays(2);
        habitacionesDisponibles = habDao.listarDisponibles(ingreso, salida);
        cbHabitacion.removeAllItems();
        for (Habitacion h : habitacionesDisponibles) {
            cbHabitacion.addItem(h.getNumero() + " - " + h.getTipo() + " ($" + h.getPrecio() + ")");
        }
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
        int idx = cbHabitacion.getSelectedIndex();
        if (idx < 0 || habitacionesDisponibles == null || habitacionesDisponibles.isEmpty()) return;

        Habitacion h = habitacionesDisponibles.get(idx);
        long dias = Calculadorprecio.calcularDias(ingreso, salida);
        double total = Calculadorprecio.calcularTotal(dias, h.getPrecio());
        String formatted = String.format("$%.2f", total);

        lblNoches.setText(String.valueOf(ChronoUnit.DAYS.between(ingreso, salida)));
        lblTarifa.setText("$" + h.getPrecio());
        lblTotalHero.setText(formatted);
        lblTotalResumen.setText(formatted);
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
                if (!clienteDao.guardar(cliente)) throw new Exception("Error al guardar cliente");
            }

            int idx = cbHabitacion.getSelectedIndex();
            if (idx < 0 || habitacionesDisponibles == null || habitacionesDisponibles.isEmpty()) {
                throw new Exception("Seleccione una habitacion");
            }
            if (dcIngreso.getDate() == null || dcSalida.getDate() == null) {
                throw new Exception("Seleccione ambas fechas");
            }

            Habitacion hab = habitacionesDisponibles.get(idx);
            LocalDate ingreso = dcIngreso.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate salida = dcSalida.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (salida.isBefore(LocalDate.now())) {
                throw new Exception("La fecha de salida no puede ser anterior a hoy");
            }
            if (!salida.isAfter(ingreso)) {
                throw new Exception("Fecha de salida debe ser posterior a ingreso");
            }

            Reserva reserva = new Reserva();
            reserva.setCliente(cliente);
            reserva.setHabitacion(hab);
            reserva.setFechaIngreso(ingreso);
            reserva.setFechaSalida(salida);
            reserva.setEstado("activa");

            if (reservaDao.guardar(reserva)) {
                JOptionPane.showMessageDialog(this, "Reserva guardada con ID " + reserva.getIdReserva());
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar reserva (posible conflicto de disponibilidad)");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtDni.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtEmail.setText("");
        txtTelefono.setText("");
        dcIngreso.setDate(null);
        dcSalida.setDate(null);
        lblNoches.setText("-");
        lblTarifa.setText("-");
        lblTotalHero.setText("$0.00");
        lblTotalResumen.setText("$0.00");
        cargarHabitacionesDisponibles();
    }
}