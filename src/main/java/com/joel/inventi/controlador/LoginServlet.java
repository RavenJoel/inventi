package com.joel.inventi.controlador;

import com.joel.inventi.dao.AccesoDatosException;
import com.joel.inventi.dao.UsuarioDAO;
import com.joel.inventi.modelo.ReglasNegocio;
import com.joel.inventi.modelo.SeguridadUtil;
import com.joel.inventi.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Inicio de sesión con contraseña cifrada (RF-03) y bloqueo tras intentos fallidos (RA-03).
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String MENSAJE_ERROR = "Usuario o contraseña incorrectos.";

    private final transient UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final transient SeguridadUtil seguridad = new SeguridadUtil();
    private final transient ReglasNegocio reglas = new ReglasNegocio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (Web.usuario(request) != null) {
            response.sendRedirect(request.getContextPath() + "/tablero");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombreUsuario = request.getParameter("nombreUsuario");
        String contrasena = request.getParameter("contrasena");
        try {
            Usuario usuario = (nombreUsuario == null) ? null
                    : usuarioDAO.buscarPorNombreUsuario(nombreUsuario.trim());
            LocalDateTime ahora = LocalDateTime.now();
            if (usuario != null && reglas.estaBloqueado(usuario, ahora)) {
                request.setAttribute("error", "La cuenta está bloqueada por intentos fallidos. Intenta en "
                        + ReglasNegocio.MINUTOS_BLOQUEO + " minutos.");
            } else if (usuario != null && seguridad.verificar(contrasena, usuario.getContrasenaHash())) {
                usuarioDAO.registrarIntentos(usuario.getIdUsuario(), 0, null);
                request.getSession(true);
                request.changeSessionId();          // evita la fijación de sesión
                usuario.setContrasenaHash(null);    // el hash no se guarda en la sesión
                request.getSession().setAttribute("usuario", usuario);
                response.sendRedirect(request.getContextPath() + "/tablero");
                return;
            } else {
                if (usuario != null) {
                    int intentos = usuario.getIntentosFallidos() + 1;
                    usuarioDAO.registrarIntentos(usuario.getIdUsuario(), intentos,
                            reglas.bloqueoTrasIntentoFallido(intentos, ahora));
                }
                request.setAttribute("error", MENSAJE_ERROR);
            }
        } catch (AccesoDatosException e) {
            request.setAttribute("error", "No fue posible conectar con la base de datos. Intenta más tarde.");
        }
        request.setAttribute("nombreUsuario", nombreUsuario);
        request.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(request, response);
    }
}
