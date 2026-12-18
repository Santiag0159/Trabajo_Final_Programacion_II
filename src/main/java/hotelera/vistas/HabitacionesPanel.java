package hotelera.vistas;

import hotelera.bd.HabitacionDAO;
import hotelera.bd.ReservaDAO;
import hotelera.modelos.Habitacion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class HabitacionesPanel extends JPanel {
    private final JPanel gridPanel = new JPanel(new GridLayout(0, 4, 16, 16));

    public HabitacionesPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(EstilosApp.color("bg.fondo", "#F6F4EF"));
        setBorder(new EmptyBorder(28, 32, 28, 32));

        add(crearEncabezado(), BorderLayout.NORTH);

        gridPanel.setBackground(EstilosApp.color("bg.fondo", "#F6F4EF"));
        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(EstilosApp.color("bg.fondo", "#F6F4EF"));
        add(scroll, BorderLayout.CENTER);

        cargarHabitaciones();
    }

    private JPanel crearEncabezado() {
        Color fondo = EstilosApp.color("bg.fondo", "#F6F4EF");
        Color texto = EstilosApp.color("texto.principal", "#181C22");
        Color sec = EstilosApp.color("texto.secundario", "#6B7280");

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(fondo);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setBackground(fondo);

        JLabel titulo = new JLabel("Planta de Habitaciones");
        titulo.setFont(EstilosApp.fuente("fuente.titulo", "Georgia,BOLD,24"));
        titulo.setForeground(texto);

        JLabel sub = new JLabel("Disponibilidad en tiempo real por categoria");
        sub.setFont(EstilosApp.fuente("fuente.subtitulo", "Georgia,PLAIN,13"));
        sub.setForeground(sec);

        titles.add(titulo);
        titles.add(Box.createRigidArea(new Dimension(0, 3)));
        titles.add(sub);
        topPanel.add(titles, BorderLayout.WEST);

        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        leyenda.setBackground(fondo);
        leyenda.add(crearLeyenda("Disponible", EstilosApp.color("estado.disponible", "#227858")));
        leyenda.add(crearLeyenda("Ocupada", EstilosApp.color("estado.ocupada", "#9E3434")));
        topPanel.add(leyenda, BorderLayout.EAST);

        return topPanel;
    }

    private JPanel crearLeyenda(String texto, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        item.setBackground(EstilosApp.color("bg.fondo", "#F6F4EF"));

        JLabel box = new JLabel();
        box.setOpaque(true);
        box.setBackground(color);
        box.setPreferredSize(new Dimension(12, 12));

        JLabel label = new JLabel(texto);
        label.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,13"));
        label.setForeground(EstilosApp.color("texto.principal", "#181C22"));

        item.add(box);
        item.add(label);
        return item;
    }

    public void cargarHabitaciones() {
        gridPanel.removeAll();
        HabitacionDAO habDao = new HabitacionDAO();
        ReservaDAO reservaDao = new ReservaDAO();
        List<Habitacion> habitaciones = habDao.listarTodas();
        List<Integer> ocupadasHoy = reservaDao.getHabitacionesOcupadasHoy();

        for (Habitacion hab : habitaciones) {
            boolean ocupada = ocupadasHoy.contains(hab.getIdHabitacion());
            gridPanel.add(crearCard(hab, ocupada));
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel crearCard(Habitacion hab, boolean ocupada) {
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color oro = EstilosApp.color("oro", "#B8965A");
        Color texto = EstilosApp.color("texto.principal", "#181C22");
        Color sec = EstilosApp.color("texto.secundario", "#6B7280");
        Color acento = ocupada
            ? EstilosApp.color("estado.ocupada", "#9E3434")
            : EstilosApp.color("estado.disponible", "#227858");

        JPanel card = EstilosApp.crearCard(superficie, borde, acento, 18, 18);
        card.setLayout(new BorderLayout(0, 8));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblEstado = new JLabel(ocupada ? "OCUPADA" : "DISPONIBLE");
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblEstado.setForeground(acento);
        card.add(lblEstado, BorderLayout.NORTH);

        JLabel numero = new JLabel("Habitacion " + hab.getNumero());
        numero.setFont(EstilosApp.fuente("fuente.seccion", "Georgia,BOLD,16"));
        numero.setForeground(texto);
        card.add(numero, BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout());
        foot.setBackground(superficie);

        JLabel tipo = new JLabel(hab.getTipo());
        tipo.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,12"));
        tipo.setForeground(sec);

        JLabel precio = new JLabel("$" + hab.getPrecio() + " / noche");
        precio.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,12"));
        precio.setForeground(oro);

        foot.add(tipo, BorderLayout.WEST);
        foot.add(precio, BorderLayout.EAST);
        card.add(foot, BorderLayout.SOUTH);

        String estadoTexto = ocupada ? "Ocupada" : "Disponible";
        card.setToolTipText("Habitacion " + hab.getNumero() + " - " + hab.getTipo() + " - " + estadoTexto);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(
                    HabitacionesPanel.this,
                    "Habitacion " + hab.getNumero()
                        + "\nTipo: " + hab.getTipo()
                        + "\nPrecio: $" + hab.getPrecio()
                        + "\nEstado: " + estadoTexto);
            }
        });

        return card;
    }
}