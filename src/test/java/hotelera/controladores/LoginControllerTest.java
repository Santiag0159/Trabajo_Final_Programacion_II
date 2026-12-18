package hotelera.controladores;

import hotelera.bd.UsuarioDAO;
import hotelera.modelos.Usuario;
import hotelera.vistas.LoginFrame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.swing.JButton;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para LoginController usando Mockito.
 * Simula la vista (LoginFrame) y el DAO (UsuarioDAO) para probar la lógica
 * de autenticación sin abrir ventanas ni conectarse a la base de datos.
 */
@ExtendWith(MockitoExtension.class)
public class LoginControllerTest {

    @Mock
    private LoginFrame vistaMock;

    @Mock
    private UsuarioDAO daoMock;

    // Usamos un JButton real en memoria para poder disparar el clic con doClick()
    private JButton btnLoginReal;

    @BeforeEach
    void setUp() {
        btnLoginReal = new JButton();
        // Cuando LoginController pida el botón para agregarle el ActionListener, le damos este
        when(vistaMock.getBtnLogin()).thenReturn(btnLoginReal);

        // Creamos el controlador inyectando los mocks (constructor de testing)
        new LoginController(vistaMock, daoMock);
    }

    @Test
    void loginConCamposVaciosMuestraAvisoYNoConsultaBD() {
        // Arrange: simulamos que el usuario dejó los campos vacíos
        when(vistaMock.getUsuario()).thenReturn("   ");
        when(vistaMock.getPassword()).thenReturn("");

        // Act: simulamos el clic en el botón "Iniciar sesión"
        btnLoginReal.doClick();

        // Assert: debe mostrar el mensaje de campos vacíos y NUNCA llamar a la BD
        verify(vistaMock).mostrarMensaje("Por favor, completá el usuario y la contraseña.");
        verify(daoMock, never()).validarLogin(any(), any());
        verify(vistaMock, never()).abrirMainFrame(any());
    }

    @Test
    void loginExitosoMuestraBienvenidaYAbreMainFrame() {
        // Arrange: simulamos credenciales válidas y el usuario que devolvería el DAO
        Usuario usuarioValido = new Usuario(1, "admin", "1234", "administrador");
        when(vistaMock.getUsuario()).thenReturn("admin");
        when(vistaMock.getPassword()).thenReturn("1234");
        when(daoMock.validarLogin("admin", "1234")).thenReturn(usuarioValido);

        // Act
        btnLoginReal.doClick();

        // Assert: debe saludar al usuario y abrir la ventana principal con ese objeto
        verify(vistaMock).mostrarMensaje("Bienvenido admin");
        verify(vistaMock).abrirMainFrame(usuarioValido);
    }

    @Test
    void loginFallidoMuestraErrorYNoAbreMainFrame() {
        // Arrange: simulamos credenciales incorrectas (el DAO devuelve null)
        when(vistaMock.getUsuario()).thenReturn("admin");
        when(vistaMock.getPassword()).thenReturn("claveIncorrecta");
        when(daoMock.validarLogin("admin", "claveIncorrecta")).thenReturn(null);

        // Act
        btnLoginReal.doClick();

        // Assert: debe avisar el error y NO abrir el MainFrame
        verify(vistaMock).mostrarMensaje("Usuario o contraseña incorrectos.");
        verify(vistaMock, never()).abrirMainFrame(any());
    }
}