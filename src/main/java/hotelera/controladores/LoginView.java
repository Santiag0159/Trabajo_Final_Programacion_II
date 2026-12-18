package hotelera.controladores;

import hotelera.modelos.Usuario;
import javax.swing.JButton;

public interface LoginView {
    String getUsuario();
    String getPassword();
    JButton getBtnLogin();
    void mostrarMensaje(String mensaje);
    void abrirMainFrame(Usuario usuario);
}
