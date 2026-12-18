package hotelera.vistas;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.InputStream;
import java.util.Properties;

public final class EstilosApp {
    private static final Properties PROPS = cargarPropiedades();

    private EstilosApp() {}

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream in = EstilosApp.class.getResourceAsStream("/tema.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception ignored) {
        }
        return props;
    }

    public static Color color(String clave, String fallbackHex) {
        return Color.decode(PROPS.getProperty(clave, fallbackHex));
    }

    public static Font fuente(String clave, String fallback) {
        String[] partes = PROPS.getProperty(clave, fallback).split(",");
        int estilo = "BOLD".equalsIgnoreCase(partes[1].trim()) ? Font.BOLD : Font.PLAIN;
        return new Font(partes[0].trim(), estilo, Integer.parseInt(partes[2].trim()));
    }

    public static JPanel crearCard(Color fondo, Color borde, Color acentoSuperior, int padV, int padH) {
        JPanel card = new JPanel();
        card.setBackground(fondo);
        var interior = new EmptyBorder(padV, padH, padV, padH);
        var marco = new LineBorder(borde, 1);
        if (acentoSuperior != null) {
            card.setBorder(new CompoundBorder(
                new CompoundBorder(
                    BorderFactory.createMatteBorder(3, 0, 0, 0, acentoSuperior),
                    marco),
                interior));
        } else {
            card.setBorder(new CompoundBorder(marco, interior));
        }
        return card;
    }
}