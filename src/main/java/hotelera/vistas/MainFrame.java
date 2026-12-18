package hotelera.vistas;

import hotelera.bd.HabitacionDAO;
import hotelera.bd.ReservaDAO;
import hotelera.modelos.Reserva;
import hotelera.modelos.Usuario;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelContenido;
    private InicioPanel panelInicio;
    private Usuario usuarioActual;
    private SearchReservaPanel panelBusqueda;
    private HabitacionesPanel panelHabitaciones;
    private ReportesPanel panelReportes;
    private final List<JButton> botonesNav = new ArrayList<>();

    public MainFrame(Usuario usuario) {
        this.usuarioActual = usuario;
        setTitle("Hotelera - Sistema de Gestion");
        setSize(1260, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(960, 620));
        initUI();
    }

    private void initUI() {
        Color fondo = EstilosApp.color("bg.fondo", "#F6F4EF");
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(fondo);

        mainPanel.add(crearSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(fondo);

        panelInicio = new InicioPanel();
        panelContenido.add(panelInicio, "inicio");
        panelContenido.add(new ReservaPanel(), "reservas");
        panelBusqueda = new SearchReservaPanel();
        panelContenido.add(panelBusqueda, "busqueda");

        if (usuarioActual != null && "administrador".equalsIgnoreCase(usuarioActual.getRol())) {
            String operador = usuarioActual.getNombreUsuario();
            panelReportes = new ReportesPanel(operador);
            panelContenido.add(panelReportes, "reportes");
        }

        panelHabitaciones = new HabitacionesPanel();
        panelContenido.add(panelHabitaciones, "habitaciones");

        mainPanel.add(panelContenido, BorderLayout.CENTER);
        add(mainPanel);

        mostrarVista("inicio");
    }

    private void mostrarVista(String cardName) {
        Color sidebarBg = EstilosApp.color("sidebar.bg", "#11161D");
        Color activoBg = EstilosApp.color("sidebar.activo", "#2E3640");
        Color oro = EstilosApp.color("oro", "#B8965A");
        Color oroClaro = EstilosApp.color("oro.claro", "#D6BE8E");

        cardLayout.show(panelContenido, cardName);

        for (JButton btn : botonesNav) {
            boolean activo = cardName.equals(btn.getClientProperty("cardName"));
            btn.setBackground(activo ? activoBg : sidebarBg);
            btn.setForeground(activo ? oroClaro : new Color(226, 229, 233));
            btn.setBorder(activo
                ? new CompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, oro),
                    new EmptyBorder(10, 15, 10, 14))
                : new EmptyBorder(10, 18, 10, 14));
        }

        if ("inicio".equals(cardName)) {
            panelInicio.actualizarTabla();
        } else if ("busqueda".equals(cardName)) {
            panelBusqueda.realizarBusqueda();
        } else if ("habitaciones".equals(cardName)) {
            panelHabitaciones.cargarHabitaciones();
        } else if ("reportes".equals(cardName) && panelReportes != null) {
            panelReportes.refrescarResumen();
        }
    }

    private JPanel crearSidebar() {
        Color sidebarBg = EstilosApp.color("sidebar.bg", "#11161D");
        Color oro = EstilosApp.color("oro", "#B8965A");
        Color oroClaro = EstilosApp.color("oro.claro", "#D6BE8E");

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(sidebarBg);
        sidebar.setPreferredSize(new Dimension(255, getHeight()));
        sidebar.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(36, 44, 56)),
            new EmptyBorder(28, 16, 24, 16)));

        JLabel lblKicker = new JLabel("GRAND COLLECTION");
        lblKicker.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblKicker.setForeground(oro);
        lblKicker.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblKicker);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));

        JLabel lblTitulo = new JLabel("HOTELERA");
        lblTitulo.setFont(new Font("Georgia", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblTitulo);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(180, 1));
        sep.setForeground(new Color(55, 65, 78));
        sidebar.add(Box.createRigidArea(new Dimension(0, 18)));
        sidebar.add(sep);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        String[] opciones;
        String[] cardNames;
        if (usuarioActual != null && "administrador".equalsIgnoreCase(usuarioActual.getRol())) {
            opciones = new String[]{"Inicio", "Reservas", "Reportes", "Busqueda", "Habitaciones"};
            cardNames = new String[]{"inicio", "reservas", "reportes", "busqueda", "habitaciones"};
        } else {
            opciones = new String[]{"Inicio", "Reservas", "Busqueda", "Habitaciones"};
            cardNames = new String[]{"inicio", "reservas", "busqueda", "habitaciones"};
        }

        botonesNav.clear();
        for (int i = 0; i < opciones.length; i++) {
            JButton btn = crearBotonSidebar(opciones[i], cardNames[i]);
            final String cardName = cardNames[i];
            btn.addActionListener(e -> mostrarVista(cardName));
            botonesNav.add(btn);
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
        }

        sidebar.add(Box.createVerticalGlue());

        String nombreUser = (usuarioActual != null && usuarioActual.getNombreUsuario() != null)
            ? usuarioActual.getNombreUsuario()
            : "invitado";
        JLabel lblUser = new JLabel("USUARIO  |  " + nombreUser.toUpperCase());
        lblUser.setForeground(new Color(156, 163, 175));
        lblUser.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,11"));
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblUser);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        JButton btnLogout = new JButton("Cerrar sesion");
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(215, 38));
        btnLogout.setBackground(sidebarBg);
        btnLogout.setForeground(oroClaro);
        btnLogout.setFocusPainted(false);
        btnLogout.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setBorder(new CompoundBorder(
            new LineBorder(new Color(92, 81, 61), 1),
            new EmptyBorder(8, 14, 8, 14)));
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        sidebar.add(btnLogout);

        return sidebar;
    }

    private JButton crearBotonSidebar(String texto, String cardName) {
        Color sidebarBg = EstilosApp.color("sidebar.bg", "#11161D");
        Color hoverBg = EstilosApp.color("sidebar.hover", "#212A36");
        Color activoBg = EstilosApp.color("sidebar.activo", "#2E3640");

        JButton btn = new JButton(texto);
        btn.putClientProperty("cardName", cardName);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(215, 42));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBackground(sidebarBg);
        btn.setForeground(new Color(226, 229, 233));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 14));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                if (!cardName.equals(getCardActivo())) {
                    btn.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                boolean activo = cardName.equals(getCardActivo());
                btn.setBackground(activo ? activoBg : sidebarBg);
            }
        });
        return btn;
    }

    private String getCardActivo() {
        Color activoBg = EstilosApp.color("sidebar.activo", "#2E3640");
        for (JButton b : botonesNav) {
            if (activoBg.equals(b.getBackground())) {
                return (String) b.getClientProperty("cardName");
            }
        }
        return "inicio";
    }

    private JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(EstilosApp.color("sidebar.bg", "#11161D"));
        btn.setForeground(Color.WHITE);
        btn.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
            new LineBorder(EstilosApp.color("oro", "#B8965A"), 1),
            new EmptyBorder(10, 20, 10, 20)));
        return btn;
    }

    private JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(EstilosApp.color("bg.superficie", "#FFFFFF"));
        btn.setForeground(EstilosApp.color("texto.principal", "#181C22"));
        btn.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
            new LineBorder(EstilosApp.color("borde", "#E0DBD1"), 1),
            new EmptyBorder(10, 18, 10, 18)));
        return btn;
    }

    private void estilizarTabla(JTable tabla) {
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color fondo = EstilosApp.color("bg.fondo", "#F6F4EF");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color texto = EstilosApp.color("texto.principal", "#181C22");
        Color sec = EstilosApp.color("texto.secundario", "#6B7280");

        tabla.setBackground(superficie);
        tabla.setForeground(texto);
        tabla.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        tabla.setRowHeight(36);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(238, 235, 229));
        tabla.setSelectionBackground(EstilosApp.color("bg.resumen", "#F3EDE2"));
        tabla.setSelectionForeground(texto);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(fondo);
        header.setForeground(sec);
        header.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,11"));
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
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
        tabla.setDefaultRenderer(Object.class, renderer);
    }

    // ==================== PANELES ====================

    class InicioPanel extends JPanel {
        private JTable tablaInicio;
        private JLabel lblActivas;
        private JLabel lblOcupadas;
        private JLabel lblDisponibles;

        public InicioPanel() {
            Color fondo = EstilosApp.color("bg.fondo", "#F6F4EF");
            Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
            Color borde = EstilosApp.color("borde", "#E0DBD1");
            Color texto = EstilosApp.color("texto.principal", "#181C22");
            Color sec = EstilosApp.color("texto.secundario", "#6B7280");

            setLayout(new BorderLayout(0, 20));
            setBackground(fondo);
            setBorder(new EmptyBorder(28, 32, 28, 32));

            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(fondo);
            JLabel titulo = new JLabel("Panel Ejecutivo");
            titulo.setFont(EstilosApp.fuente("fuente.titulo", "Georgia,BOLD,24"));
            titulo.setForeground(texto);
            JLabel sub = new JLabel("Resumen de ocupacion y proximas reservas");
            sub.setFont(EstilosApp.fuente("fuente.subtitulo", "Georgia,PLAIN,13"));
            sub.setForeground(sec);
            JPanel titles = new JPanel();
            titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
            titles.setBackground(fondo);
            titles.add(titulo);
            titles.add(Box.createRigidArea(new Dimension(0, 3)));
            titles.add(sub);
            header.add(titles, BorderLayout.WEST);
            add(header, BorderLayout.NORTH);

            JPanel centro = new JPanel(new BorderLayout(0, 20));
            centro.setBackground(fondo);

            lblActivas = crearLabelNumero();
            lblOcupadas = crearLabelNumero();
            lblDisponibles = crearLabelNumero();

            JPanel kpis = new JPanel(new GridLayout(1, 3, 18, 0));
            kpis.setBackground(fondo);
            kpis.add(crearTarjeta("RESERVAS ACTIVAS", lblActivas, EstilosApp.color("oro", "#B8965A")));
            kpis.add(crearTarjeta("HABITACIONES OCUPADAS", lblOcupadas, EstilosApp.color("estado.ocupada", "#9E3434")));
            kpis.add(crearTarjeta("HABITACIONES DISPONIBLES", lblDisponibles, EstilosApp.color("estado.disponible", "#227858")));
            centro.add(kpis, BorderLayout.NORTH);

            JPanel tablaCard = EstilosApp.crearCard(superficie, borde, null, 18, 20);
            tablaCard.setLayout(new BorderLayout(0, 12));

            JLabel lblTabla = new JLabel("Proximas reservas");
            lblTabla.setFont(EstilosApp.fuente("fuente.seccion", "Georgia,BOLD,16"));
            lblTabla.setForeground(texto);
            tablaCard.add(lblTabla, BorderLayout.NORTH);
            tablaCard.add(crearTablaProximasReservas(), BorderLayout.CENTER);

            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            panelBotones.setBackground(superficie);
            JButton btnEditar = crearBotonSecundario("Editar Reserva");
            JButton btnCancelar = crearBotonPrimario("Cancelar Reserva");
            panelBotones.add(btnEditar);
            panelBotones.add(btnCancelar);
            tablaCard.add(panelBotones, BorderLayout.SOUTH);

            centro.add(tablaCard, BorderLayout.CENTER);
            add(centro, BorderLayout.CENTER);

            btnCancelar.addActionListener(e -> cancelarReserva());
            btnEditar.addActionListener(e -> editarReserva());

            actualizarEstadisticas();
        }

        private JLabel crearLabelNumero() {
            JLabel lbl = new JLabel("0");
            lbl.setForeground(EstilosApp.color("texto.principal", "#181C22"));
            lbl.setFont(EstilosApp.fuente("fuente.total", "Georgia,BOLD,30"));
            return lbl;
        }

        private JPanel crearTarjeta(String titulo, JLabel lblValor, Color acento) {
            Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
            Color borde = EstilosApp.color("borde", "#E0DBD1");
            JPanel card = EstilosApp.crearCard(superficie, borde, acento, 18, 20);
            card.setLayout(new BorderLayout(0, 8));
            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setForeground(EstilosApp.color("texto.secundario", "#6B7280"));
            lblTitulo.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,11"));
            card.add(lblTitulo, BorderLayout.NORTH);
            card.add(lblValor, BorderLayout.CENTER);
            return card;
        }

        private void actualizarEstadisticas() {
            ReservaDAO reservaDAO = new ReservaDAO();
            HabitacionDAO habDAO = new HabitacionDAO();

            List<Reserva> todas = reservaDAO.listarTodas();
            long activas = 0;
            for (Reserva r : todas) {
                if (r.getEstado() != null && "activa".equalsIgnoreCase(r.getEstado())) {
                    activas++;
                }
            }
            long daoActivas = reservaDAO.contarReservasActivas();
            if (daoActivas > 0) {
                activas = daoActivas;
            }

            List<Integer> ocupadasHoy = reservaDAO.getHabitacionesOcupadasHoy();
            long ocupadas = (ocupadasHoy != null && !ocupadasHoy.isEmpty())
                ? ocupadasHoy.size()
                : reservaDAO.contarHabitacionesOcupadas();

            long disponibles = habDAO.contarDisponiblesHoy();

            lblActivas.setText(String.valueOf(activas));
            lblOcupadas.setText(String.valueOf(ocupadas));
            lblDisponibles.setText(String.valueOf(disponibles));
        }

        private JScrollPane crearTablaProximasReservas() {
            String[] columnas = {"ID", "Cliente", "Habitacion", "Ingreso", "Salida", "Estado"};
            Object[][] datos = obtenerDatosReservas();
            DefaultTableModel modelo = new DefaultTableModel(datos, columnas) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            tablaInicio = new JTable(modelo);
            estilizarTabla(tablaInicio);
            JScrollPane scroll = new JScrollPane(tablaInicio);
            scroll.setBorder(new LineBorder(EstilosApp.color("borde", "#E0DBD1"), 1));
            return scroll;
        }

        private Object[][] obtenerDatosReservas() {
            ReservaDAO dao = new ReservaDAO();
            List<Reserva> todas = dao.listarTodas();
            List<Reserva> activas = new ArrayList<>();
            for (Reserva r : todas) {
                if (r.getEstado() != null && "activa".equalsIgnoreCase(r.getEstado())) {
                    activas.add(r);
                }
            }
            Object[][] data = new Object[activas.size()][6];
            for (int i = 0; i < activas.size(); i++) {
                Reserva r = activas.get(i);
                String cliente = (r.getCliente() != null)
                    ? r.getCliente().getNombre() + " " + r.getCliente().getApellido()
                    : "-";
                String hab = (r.getHabitacion() != null)
                    ? String.valueOf(r.getHabitacion().getNumero())
                    : "-";
                data[i][0] = r.getIdReserva();
                data[i][1] = cliente;
                data[i][2] = hab;
                data[i][3] = r.getFechaIngreso();
                data[i][4] = r.getFechaSalida();
                data[i][5] = r.getEstado();
            }
            return data;
        }

        private void cancelarReserva() {
            int filaSeleccionada = tablaInicio.getSelectedRow();
            if (filaSeleccionada == -1) {
                JOptionPane.showMessageDialog(this, "Selecciona una reserva de la tabla primero.");
                return;
            }
            int idReserva = (int) tablaInicio.getValueAt(filaSeleccionada, 0);
            ReservaDAO dao = new ReservaDAO();
            int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "Confirmas cancelar la reserva #" + idReserva + "?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

            if (confirmacion == JOptionPane.YES_OPTION) {
                if (dao.cancelar(idReserva)) {
                    JOptionPane.showMessageDialog(this, "Reserva cancelada con exito.");
                    actualizarTabla();
                } else {
                    JOptionPane.showMessageDialog(this, "Hubo un error al cancelar la reserva.");
                }
            }
        }

        private void editarReserva() {
            int filaSeleccionada = tablaInicio.getSelectedRow();
            if (filaSeleccionada == -1) {
                JOptionPane.showMessageDialog(this, "Selecciona una reserva para editar.");
                return;
            }
            int idReserva = (int) tablaInicio.getValueAt(filaSeleccionada, 0);
            ReservaDAO dao = new ReservaDAO();
            Reserva reservaAEditar = dao.obtenerPorId(idReserva);

            if (reservaAEditar != null) {
                EditarReservaFrame ventanaEdicion = new EditarReservaFrame(reservaAEditar);
                ventanaEdicion.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                ventanaEdicion.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent windowEvent) {
                        actualizarTabla();
                    }
                });
                ventanaEdicion.setVisible(true);
            }
        }

        public void actualizarTabla() {
            String[] columnas = {"ID", "Cliente", "Habitacion", "Ingreso", "Salida", "Estado"};
            Object[][] datos = obtenerDatosReservas();
            DefaultTableModel modelo = new DefaultTableModel(datos, columnas) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            tablaInicio.setModel(modelo);
            estilizarTabla(tablaInicio);
            actualizarEstadisticas();
        }
    }

    class ReservaPanel extends JPanel {
        public ReservaPanel() {
            setLayout(new BorderLayout());
            setBackground(EstilosApp.color("bg.fondo", "#F6F4EF"));
            add(new ReservaFormPanel(), BorderLayout.CENTER);
        }
    }
}