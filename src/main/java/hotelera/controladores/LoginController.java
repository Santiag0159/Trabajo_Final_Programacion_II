package hotelera.controladores;

import hotelera.bd.UsuarioDAO;
import hotelera.modelos.Usuario;
import hotelera.vistas.LoginFrame;

public class LoginController {
    private LoginFrame vista;
    private UsuarioDAO dao;

    // Constructor usado por la aplicación real (crea su propio UsuarioDAO)
    public LoginController(LoginFrame vista) {
        this(vista, new UsuarioDAO());
    }

    // Constructor sobrecargado para testing: permite inyectar un mock de UsuarioDAO
    public LoginController(LoginFrame vista, UsuarioDAO dao) {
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
<<<<<<< HEAD
            vista.mostrarMensaje("Usuario o contraseña incorrectos.");
=======
            if (dao.getUltimoError() != null) {
                vista.mostrarMensaje("Error de conexión con la base de datos:\n" + dao.getUltimoError());
            } else {
                vista.mostrarMensaje("Usuario o contraseña incorrectos");
            }
>>>>>>> ecc70a1b49c1eef7085f5362dc5a3bd02a08e967
        }
    }
}