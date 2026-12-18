package hotelera.vistas;

import hotelera.bd.ReservaDAO;
import hotelera.modelos.Reserva;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class SearchReservaPanel extends JPanel {
    private final JTextField txtDni = crearCampo();
    private final JTextField txtNombre = crearCampo();
    private final JTextField txtHabitacion = crearCampo();
    private final DefaultTableModel modelo;
    private final JTable tblResultados;
    private final ReservaDAO reservaDao = new ReservaDAO();
    private List<Reserva> resultados = new ArrayList<>();
    private Timer timerBusqueda;
    private final JCheckBox chkMostrarCanceladas = new JCheckBox("Mostrar canceladas", false);

    public SearchReservaPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(EstilosApp.color("bg.fondo", "#F6F4EF"));
        setBorder(new EmptyBorder(24, 28, 24, 28));

        String[] columnas = {
            "ID", "DNI", "Nombre", "Habitacion", "Tipo", "Fecha Ingreso", "Fecha Salida", "Estado"
        };
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblResultados = new JTable(modelo);
        tblResultados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(crearEncabezado(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(crearCardFiltros(), BorderLayout.NORTH);
        centro.add(crearCardResultados(), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        configurarListeners();
        cargarTodasLasReservas();
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel titulo = new JLabel("Busqueda de Reservas");
        titulo.setFont(EstilosApp.fuente("fuente.titulo", "Georgia,BOLD,24"));
        titulo.setForeground(EstilosApp.color("texto.principal", "#181C22"));

        JLabel sub = new JLabel("Buscador avanzado y gestion de registros");
        sub.setFont(EstilosApp.fuente("fuente.subtitulo", "Georgia,PLAIN,13"));
        sub.setForeground(EstilosApp.color("texto.secundario", "#6B7280"));

        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 3)));
        panel.add(sub);
        return panel;
    }

    private JPanel crearCardFiltros() {
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color oro = EstilosApp.color("oro", "#B8965A");
        Color texto = EstilosApp.color("texto.principal", "#181C22");

        JPanel card = EstilosApp.crearCard(superficie, borde, oro, 18, 22);
        card.setLayout(new BorderLayout(0, 12));

        JLabel lblTitulo = new JLabel("Filtros de Busqueda");
        lblTitulo.setFont(EstilosApp.fuente("fuente.seccion", "Georgia,BOLD,16"));
        lblTitulo.setForeground(texto);
        card.add(lblTitulo, BorderLayout.NORTH);

        JPanel fila = new JPanel(new GridBagLayout());
        fila.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0; gbc.weightx = 0;
        fila.add(crearLabel("DNI Cliente:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.2;
        fila.add(txtDni, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        fila.add(crearLabel("Nombre/Apellido:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.4;
        fila.add(txtNombre, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        fila.add(crearLabel("N Habitacion:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.7;
        fila.add(txtHabitacion, gbc);

        gbc.gridx = 6; gbc.weightx = 0; gbc.insets = new Insets(4, 4, 4, 0);
        JButton btnLimpiar = crearBotonSecundario("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarFiltros());
        fila.add(btnLimpiar, gbc);

        chkMostrarCanceladas.setOpaque(false);
        chkMostrarCanceladas.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,12"));
        chkMostrarCanceladas.setForeground(texto);
        chkMostrarCanceladas.addActionListener(e -> realizarBusqueda());
        gbc.gridx = 7;
        gbc.insets = new Insets(4, 8, 4, 0);
        fila.add(chkMostrarCanceladas, gbc);

        card.add(fila, BorderLayout.CENTER);
        return card;
    }

    private JPanel crearCardResultados() {
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color texto = EstilosApp.color("texto.principal", "#181C22");
        Color sec = EstilosApp.color("texto.secundario", "#6B7280");

        JPanel card = EstilosApp.crearCard(superficie, borde, null, 18, 22);
        card.setLayout(new BorderLayout(0, 12));

        JPanel head = new JPanel();
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setOpaque(false);
        JLabel lblTitulo = new JLabel("Resultados");
        lblTitulo.setFont(EstilosApp.fuente("fuente.seccion", "Georgia,BOLD,16"));
        lblTitulo.setForeground(texto);
        JLabel lblSub = new JLabel("Listado de reservas que coinciden con los criterios");
        lblSub.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,12"));
        lblSub.setForeground(sec);
        head.add(lblTitulo);
        head.add(lblSub);
        card.add(head, BorderLayout.NORTH);

        estilizarTabla();
        JScrollPane scrollPane = new JScrollPane(tblResultados);
        scrollPane.setBorder(new LineBorder(borde, 1));
        scrollPane.getViewport().setBackground(superficie);
        card.add(scrollPane, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotones.setOpaque(false);
        JButton btnEditar = crearBotonSecundario("Editar");
        JButton btnCancelar = crearBotonPrimario("Cancelar Reserva");
        btnEditar.addActionListener(e -> editarReserva());
        btnCancelar.addActionListener(e -> cancelarReserva());
        panelBotones.add(btnEditar);
        panelBotones.add(btnCancelar);
        card.add(panelBotones, BorderLayout.SOUTH);

        return card;
    }

    private void estilizarTabla() {
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color fondo = EstilosApp.color("bg.fondo", "#F6F4EF");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color texto = EstilosApp.color("texto.principal", "#181C22");
        Color sec = EstilosApp.color("texto.secundario", "#6B7280");

        tblResultados.setBackground(superficie);
        tblResultados.setForeground(texto);
        tblResultados.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        tblResultados.setRowHeight(34);
        tblResultados.setShowVerticalLines(false);
        tblResultados.setGridColor(new Color(238, 235, 229));
        tblResultados.setSelectionBackground(EstilosApp.color("bg.resumen", "#F3EDE2"));
        tblResultados.setSelectionForeground(texto);
        tblResultados.setFillsViewportHeight(true);

        tblResultados.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblResultados.getColumnModel().getColumn(1).setPreferredWidth(95);
        tblResultados.getColumnModel().getColumn(2).setPreferredWidth(150);

        JTableHeader header = tblResultados.getTableHeader();
        header.setBackground(fondo);
        header.setForeground(sec);
        header.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,11"));
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borde));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? superficie : new Color(251, 250, 247));
                    c.setForeground(texto);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        tblResultados.setDefaultRenderer(Object.class, renderer);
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

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,12"));
        lbl.setForeground(EstilosApp.color("texto.principal", "#181C22"));
        return lbl;
    }

    private JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btn.setBackground(EstilosApp.color("bg.superficie", "#FFFFFF"));
        btn.setForeground(EstilosApp.color("texto.principal", "#181C22"));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
            new LineBorder(EstilosApp.color("oro", "#B8965A"), 1),
            new EmptyBorder(9, 18, 9, 18)));
        return btn;
    }

    private JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btn.setBackground(EstilosApp.color("sidebar.bg", "#11161D"));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
            new LineBorder(EstilosApp.color("oro", "#B8965A"), 1),
            new EmptyBorder(9, 20, 9, 20)));
        return btn;
    }

    private void configurarListeners() {
        BuscadorListener listener = new BuscadorListener();
        txtDni.getDocument().addDocumentListener(listener);
        txtNombre.getDocument().addDocumentListener(listener);
        txtHabitacion.getDocument().addDocumentListener(listener);
    }

    private void cargarTodasLasReservas() {
        resultados = filtrarCanceladas(reservaDao.listarTodas());
        actualizarTabla(resultados);
    }

    private void actualizarTabla(List<Reserva> reservas) {
        modelo.setRowCount(0);
        for (Reserva r : reservas) {
            modelo.addRow(new Object[]{
                r.getIdReserva(),
                r.getCliente().getDni(),
                r.getCliente().getNombre() + " " + r.getCliente().getApellido(),
                r.getHabitacion().getNumero(),
                r.getHabitacion().getTipo(),
                r.getFechaIngreso(),
                r.getFechaSalida(),
                r.getEstado()
            });
        }
    }

    public void realizarBusqueda() {
        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String habitacionStr = txtHabitacion.getText().trim();

        Integer habitacion = null;
        if (!habitacionStr.isEmpty()) {
            try {
                habitacion = Integer.parseInt(habitacionStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "El numero de habitacion debe ser numerico");
                return;
            }
        }

        List<Reserva> resultadosBusqueda = filtrarCanceladas(reservaDao.buscarCombinado(dni, nombre, habitacion));
        actualizarTabla(resultadosBusqueda);
        resultados = resultadosBusqueda;
    }

    private List<Reserva> filtrarCanceladas(List<Reserva> reservas) {
        if (chkMostrarCanceladas.isSelected()) {
            return reservas;
        }
        List<Reserva> visibles = new ArrayList<>();
        for (Reserva reserva : reservas) {
            if (reserva.getEstado() == null || !"cancelada".equalsIgnoreCase(reserva.getEstado())) {
                visibles.add(reserva);
            }
        }
        return visibles;
    }

    private void limpiarFiltros() {
        txtDni.setText("");
        txtNombre.setText("");
        txtHabitacion.setText("");
        cargarTodasLasReservas();
    }

    private void editarReserva() {
        int selectedRow = tblResultados.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una reserva para editar");
            return;
        }
        int idReserva = (int) modelo.getValueAt(selectedRow, 0);
        Reserva reserva = reservaDao.obtenerPorId(idReserva);

        if (reserva != null) {
            EditarReservaFrame editFrame = new EditarReservaFrame(reserva);
            editFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            editFrame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent windowEvent) {
                    realizarBusqueda();
                }
            });
            editFrame.setVisible(true);
        }
    }

    private void cancelarReserva() {
        int selectedRow = tblResultados.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una reserva para cancelar");
            return;
        }
        int idReserva = (int) modelo.getValueAt(selectedRow, 0);
        String estado = (String) modelo.getValueAt(selectedRow, 7);

        if ("cancelada".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this, "Esta reserva ya esta cancelada");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
            this,
            "Confirma que desea cancelar esta reserva?",
            "Confirmar cancelacion",
            JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            if (reservaDao.cancelar(idReserva)) {
                JOptionPane.showMessageDialog(this, "Reserva cancelada exitosamente");
                realizarBusqueda();
            } else {
                JOptionPane.showMessageDialog(this, "Error al cancelar la reserva");
            }
        }
    }

    private class BuscadorListener implements DocumentListener {
        @Override
        public void insertUpdate(DocumentEvent e) {
            buscarConDelay();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            buscarConDelay();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            buscarConDelay();
        }

        private void buscarConDelay() {
            if (timerBusqueda != null) {
                timerBusqueda.stop();
            }
            timerBusqueda = new Timer(300, e -> SwingUtilities.invokeLater(() -> realizarBusqueda()));
            timerBusqueda.setRepeats(false);
            timerBusqueda.start();
        }
    }
}