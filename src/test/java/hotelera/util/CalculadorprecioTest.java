package hotelera.util;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests unitarios para Calculadorprecio.
 * Verifica que el cálculo de noches y el monto total funcionen correctamente
 * tanto en casos normales como en casos borde (mismo día, 0 noches, decimales).
 */
public class CalculadorprecioTest {

    @Test
    void calcularDiasEntreDosFechas() {
        // Arrange: estadía de 5 noches dentro del mismo mes
        LocalDate ingreso = LocalDate.of(2026, 7, 10);
        LocalDate salida = LocalDate.of(2026, 7, 15);

        // Act
        long dias = Calculadorprecio.calcularDias(ingreso, salida);

        // Assert
        assertEquals(5, dias, "Del 10 al 15 de julio deben ser 5 días");
    }

    @Test
    void calcularDiasCambiandoDeMes() {
        // Arrange: estadía que cruza de fin de mes al mes siguiente
        LocalDate ingreso = LocalDate.of(2026, 1, 30);
        LocalDate salida = LocalDate.of(2026, 2, 2);

        // Act
        long dias = Calculadorprecio.calcularDias(ingreso, salida);

        // Assert
        assertEquals(3, dias, "Del 30 de enero al 2 de febrero deben ser 3 días");
    }

    @Test
    void calcularDiasMismaFechaDevuelveCero() {
        LocalDate fecha = LocalDate.of(2026, 5, 1);

        long dias = Calculadorprecio.calcularDias(fecha, fecha);

        assertEquals(0, dias, "Si el ingreso y la salida son el mismo día debe devolver 0");
    }

    @Test
    void calcularTotalConPrecioNormalYDecimales() {
        // 4 noches a $15000.50 la noche = $60002.00
        double total = Calculadorprecio.calcularTotal(4, 15000.50);

        // El tercer parámetro (0.001) es el margen de tolerancia para comparar números double
        assertEquals(60002.0, total, 0.001);
    }

    @Test
    void calcularTotalConCeroDiasDevuelveCero() {
        double total = Calculadorprecio.calcularTotal(0, 25000.0);

        assertEquals(0.0, total, 0.001);
    }
}