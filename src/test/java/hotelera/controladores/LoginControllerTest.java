package hotelera.controladores;

import hotelera.bd.UsuarioDAO;
import hotelera.modelos.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.swing.JButton;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    @Mock
    private LoginView vistaMock;

    @Mock
    private UsuarioDAO daoMock;

    private JButton btnLoginReal;

    @BeforeEach
    void setUp() {
        btnLoginReal = new JButton();
        when(vistaMock.getBtnLogin()).thenReturn(btnLoginReal);
        new LoginController(vistaMock, daoMock);
    }

    @Test
    void loginConCamposVaciosMuestraAvisoYNoConsultaBD() {
        when(vistaMock.getUsuario()).thenReturn("   ");
        when(vistaMock.getPassword()).thenReturn("");

        btnLoginReal.doClick();

        verify(vistaMock).mostrarMensaje("Por favor, completá el usuario y la contraseña.");
        verify(daoMock, never()).validarLogin(any(), any());
        verify(vistaMock, never()).abrirMainFrame(any());
    }

    @Test
    void loginExitosoMuestraBienvenidaYAbreMainFrame() {
        Usuario usuarioValido = new Usuario(1, "admin", "1234", "administrador");
        when(vistaMock.getUsuario()).thenReturn("admin");
        when(vistaMock.getPassword()).thenReturn("1234");
        when(daoMock.validarLogin("admin", "1234")).thenReturn(usuarioValido);

        btnLoginReal.doClick();

        verify(vistaMock).mostrarMensaje("Bienvenido admin");
        verify(vistaMock).abrirMainFrame(usuarioValido);
    }

    @Test
    void loginFallidoMuestraErrorYNoAbreMainFrame() {
        when(vistaMock.getUsuario()).thenReturn("admin");
        when(vistaMock.getPassword()).thenReturn("claveIncorrecta");
        when(daoMock.validarLogin("admin", "claveIncorrecta")).thenReturn(null);

        btnLoginReal.doClick();

        verify(vistaMock).mostrarMensaje("Usuario o contraseña incorrectos.");
        verify(vistaMock, never()).abrirMainFrame(any());
    }
}
