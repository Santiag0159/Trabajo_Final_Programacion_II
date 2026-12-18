package hotelera.controladores;

import hotelera.bd.UsuarioDAO;
import hotelera.modelos.Usuario;

public class LoginController {
    private final LoginView vista;
    private final UsuarioDAO dao;

    // Constructor usado por la aplicación real (crea su propio UsuarioDAO)
    public LoginController(LoginView vista) {
        this(vista, new UsuarioDAO());
    }

    // Constructor sobrecargado para testing: permite inyectar un mock de UsuarioDAO
    public LoginController(LoginView vista, UsuarioDAO dao) {
        this.vista = vista;
        this.dao = dao;
        this.vista.getBtnLogin().addActionListener(e -> autenticar());
    }

    private void autenticar() {
        String user = vista.getUsuario().trim();
        String pass = vista.getPassword();

        if (user.isEmpty() || pass.isEmpty()) {
            vista.mostrarMensaje("Por favor, completá el usuario y la contraseña.");
            return;
        }

        Usuario u = dao.validarLogin(user, pass);
        if (u != null) {
            vista.mostrarMensaje("Bienvenido " + u.getNombreUsuario());
            vista.abrirMainFrame(u);
        } else {
            if (dao.getUltimoError() != null) {
                vista.mostrarMensaje("Error de conexión con la base de datos:\n" + dao.getUltimoError());
            } else {
                vista.mostrarMensaje("Usuario o contraseña incorrectos.");
            }
        }
    }
}