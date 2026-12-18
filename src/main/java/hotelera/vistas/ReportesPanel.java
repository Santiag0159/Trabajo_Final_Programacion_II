package hotelera.vistas;

import hotelera.bd.HabitacionDAO;
import hotelera.bd.ReservaDAO;
import hotelera.modelos.Reserva;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReportesPanel extends JPanel {
    private final String operador;
    private final JTextArea areaVistaPrevia = new JTextArea();
    private final JCheckBox chkMostrarCanceladas = new JCheckBox("Mostrar canceladas", false);

    public ReportesPanel(String operador) {
        this.operador = (operador != null && !operador.isBlank()) ? operador : "admin";

        Color fondo = EstilosApp.color("bg.fondo", "#F6F4EF");
        Color superficie = EstilosApp.color("bg.superficie", "#FFFFFF");
        Color borde = EstilosApp.color("borde", "#E0DBD1");
        Color oro = EstilosApp.color("oro", "#B8965A");
        Color oscuro = EstilosApp.color("sidebar.bg", "#11161D");
        Color texto = EstilosApp.color("texto.principal", "#181C22");
        Color sec = EstilosApp.color("texto.secundario", "#6B7280");

        setLayout(new BorderLayout(0, 20));
        setBackground(fondo);
        setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(fondo);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setBackground(fondo);

        JLabel titulo = new JLabel("Reportes y Auditoria");
        titulo.setFont(EstilosApp.fuente("fuente.titulo", "Georgia,BOLD,24"));
        titulo.setForeground(texto);

        JLabel sub = new JLabel("Exportacion de resumen operativo en TXT o PDF");
        sub.setFont(EstilosApp.fuente("fuente.subtitulo", "Georgia,PLAIN,13"));
        sub.setForeground(sec);

        titles.add(titulo);
        titles.add(Box.createRigidArea(new Dimension(0, 3)));
        titles.add(sub);
        header.add(titles, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setBackground(fondo);

        JButton btnRefrescar = crearBoton("Actualizar", superficie, texto, borde);
        JButton btnLimpiar = crearBoton("Limpiar reporte", superficie, texto, borde);
        JButton btnTxt = crearBoton("Exportar .TXT", superficie, texto, oro);
        JButton btnPdf = crearBoton("Exportar .PDF", oscuro, Color.WHITE, oro);

        btnRefrescar.addActionListener(e -> refrescarResumen());
        btnLimpiar.addActionListener(e -> {
            areaVistaPrevia.setText("");
            areaVistaPrevia.setCaretPosition(0);
        });
        btnTxt.addActionListener(e -> exportarTxt());
        btnPdf.addActionListener(e -> exportarPdf());

        chkMostrarCanceladas.setOpaque(false);
        chkMostrarCanceladas.setFont(EstilosApp.fuente("fuente.ui", "Segoe UI,PLAIN,12"));
        chkMostrarCanceladas.setForeground(texto);
        chkMostrarCanceladas.addActionListener(e -> refrescarResumen());
        acciones.add(btnRefrescar);
        acciones.add(btnLimpiar);
        acciones.add(chkMostrarCanceladas);
        acciones.add(btnTxt);
        acciones.add(btnPdf);
        header.add(acciones, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        areaVistaPrevia.setEditable(false);
        areaVistaPrevia.setBackground(superficie);
        areaVistaPrevia.setForeground(texto);
        areaVistaPrevia.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaVistaPrevia.setBorder(new EmptyBorder(20, 22, 20, 22));

        JScrollPane scroll = new JScrollPane(areaVistaPrevia);
        scroll.setBorder(new LineBorder(borde, 1));
        add(scroll, BorderLayout.CENTER);

        refrescarResumen();
    }

    private JButton crearBoton(String texto, Color bg, Color fg, Color bordeColor) {
        JButton btn = new JButton(texto);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(EstilosApp.fuente("fuente.ui.bold", "Segoe UI,BOLD,13"));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(new LineBorder(bordeColor, 1), new EmptyBorder(9, 16, 9, 16)));
        return btn;
    }

    public void refrescarResumen() {
        ReservaDAO reservaDAO = new ReservaDAO();
        HabitacionDAO habDAO = new HabitacionDAO();

        List<Reserva> reservas = new ArrayList<>(reservaDAO.listarTodas());
        if (!chkMostrarCanceladas.isSelected()) {
            reservas.removeIf(r -> r.getEstado() != null && "cancelada".equalsIgnoreCase(r.getEstado()));
        }
        long activas = 0;
        for (Reserva r : reservas) {
            if (r.getEstado() != null && "activa".equalsIgnoreCase(r.getEstado())) {
                activas++;
            }
        }
        long daoActivas = reservaDAO.contarReservasActivas();
        if (daoActivas > 0 || reservas.isEmpty()) {
            activas = daoActivas;
        }

        long ocupadas = reservaDAO.contarHabitacionesOcupadas();
        long totales = habDAO.contarTotalHabitaciones();
        long disponibles = habDAO.contarDisponiblesHoy();

        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("            HOTELERA - REPORTE OPERATIVO EJECUTIVO          \n");
        sb.append("============================================================\n");
        sb.append("Generado : ").append(fechaHora).append("\n");
        sb.append("Operador : ").append(operador).append("\n\n");
        sb.append("Total habitaciones      : ").append(totales).append("\n");
        sb.append("Ocupadas hoy            : ").append(ocupadas).append("\n");
        sb.append("Disponibles hoy         : ").append(disponibles).append("\n");
        sb.append("Reservas activas        : ").append(activas).append("\n\n");
        sb.append("DETALLE DE RESERVAS\n");
        sb.append("-------------------\n");

        for (Reserva r : reservas) {
            String cliente = (r.getCliente() != null)
                ? r.getCliente().getNombre() + " " + r.getCliente().getApellido()
                : "-";
            String hab = (r.getHabitacion() != null)
                ? String.valueOf(r.getHabitacion().getNumero())
                : "-";
            sb.append(String.format("#%-4d | %-22s | Hab %-5s | %s -> %s | %s%n",
                r.getIdReserva(), cliente, hab, r.getFechaIngreso(), r.getFechaSalida(), r.getEstado()));
        }

        areaVistaPrevia.setText(sb.toString());
        areaVistaPrevia.setCaretPosition(0);
    }

    private void exportarTxt() {
        File destino = elegirArchivo(".txt", "reporte_hotelera_");
        if (destino == null) return;
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            writer.write(areaVistaPrevia.getText());
            JOptionPane.showMessageDialog(this, "TXT guardado en:\n" + destino.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al exportar TXT: " + ex.getMessage());
        }
    }

    private void exportarPdf() {
        File destino = elegirArchivo(".pdf", "reporte_hotelera_");
        if (destino == null) return;
        try (FileOutputStream out = new FileOutputStream(destino)) {
            out.write(construirPdfSimple(areaVistaPrevia.getText()));
            JOptionPane.showMessageDialog(this, "PDF guardado en:\n" + destino.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al exportar PDF: " + ex.getMessage());
        }
    }

    private File elegirArchivo(String ext, String prefijo) {
        JFileChooser chooser = new JFileChooser();
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
        chooser.setSelectedFile(new File(prefijo + stamp + ext));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = chooser.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(ext)) {
            f = new File(f.getAbsolutePath() + ext);
        }
        return f;
    }

    private byte[] construirPdfSimple(String texto) throws Exception {
        String[] lineas = texto.replace("\r", "").split("\n");
        List<String> paginas = new ArrayList<>();
        int porPagina = 48;

        for (int i = 0; i < lineas.length; i += porPagina) {
            StringBuilder stream = new StringBuilder();
            stream.append("BT\n/F1 9 Tf\n40 755 Td\n13 TL\n");
            int fin = Math.min(i + porPagina, lineas.length);
            for (int j = i; j < fin; j++) {
                String escapada = escaparPdf(lineas[j]);
                stream.append("(").append(escapada).append(") Tj T*\n");
            }
            stream.append("ET\n");
            paginas.add(stream.toString());
        }
        if (paginas.isEmpty()) {
            paginas.add("BT\n/F1 9 Tf\n40 755 Td\n(Sin datos) Tj\nET\n");
        }

        int totalObjs = 3 + paginas.size() * 2;
        int[] offsets = new int[totalObjs + 1];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write("%PDF-1.4\n".getBytes(StandardCharsets.US_ASCII));

        escribirObjeto(out, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");

        StringBuilder kids = new StringBuilder("[");
        for (int p = 0; p < paginas.size(); p++) {
            kids.append(4 + p * 2).append(" 0 R ");
        }
        kids.append("]");
        escribirObjeto(out, offsets, 2, "<< /Type /Pages /Kids " + kids + " /Count " + paginas.size() + " >>");
        escribirObjeto(out, offsets, 3, "<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>");

        for (int p = 0; p < paginas.size(); p++) {
            int pageObj = 4 + p * 2;
            int contentObj = pageObj + 1;
            byte[] contentBytes = paginas.get(p).getBytes(StandardCharsets.ISO_8859_1);

            escribirObjeto(out, offsets, pageObj,
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
                + "/Resources << /Font << /F1 3 0 R >> >> /Contents " + contentObj + " 0 R >>");

            ByteArrayOutputStream streamObj = new ByteArrayOutputStream();
            streamObj.write(("<< /Length " + contentBytes.length + " >>\nstream\n").getBytes(StandardCharsets.US_ASCII));
            streamObj.write(contentBytes);
            streamObj.write("endstream".getBytes(StandardCharsets.US_ASCII));
            escribirObjeto(out, offsets, contentObj, streamObj.toString("ISO-8859-1"));
        }

        int xrefOffset = out.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(totalObjs + 1).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int i = 1; i <= totalObjs; i++) {
            xref.append(String.format("%010d 00000 n %n", offsets[i]));
        }
        xref.append("trailer\n<< /Size ").append(totalObjs + 1).append(" /Root 1 0 R >>\n");
        xref.append("startxref\n").append(xrefOffset).append("\n%%EOF\n");
        out.write(xref.toString().getBytes(StandardCharsets.US_ASCII));
        return out.toByteArray();
    }

    private void escribirObjeto(ByteArrayOutputStream out, int[] offsets, int id, String cuerpo) throws Exception {
        offsets[id] = out.size();
        String obj = id + " 0 obj\n" + cuerpo + "\nendobj\n";
        out.write(obj.getBytes(StandardCharsets.ISO_8859_1));
    }

    private String escaparPdf(String s) {
        return s.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replace("ñ", "n")
                .replace("Ñ", "N");
    }
}