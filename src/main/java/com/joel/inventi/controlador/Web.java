package com.joel.inventi.controlador;

import com.joel.inventi.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Utilidades compartidas por los controladores.
 */
final class Web {

    private Web() {
    }

    static Usuario usuario(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
    }

    static String nombreUsuario(HttpServletRequest request) {
        Usuario u = usuario(request);
        return u == null ? "sistema" : u.getNombreUsuario();
    }

    /** Lee un parámetro entero; regresa 0 si no viene o no es un número. */
    static int entero(HttpServletRequest request, String nombre) {
        try {
            return Integer.parseInt(request.getParameter(nombre));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static void vista(HttpServletRequest request, HttpServletResponse response, String nombre, String activo)
            throws ServletException, IOException {
        request.setAttribute("activo", activo);
        request.getRequestDispatcher("/WEB-INF/vistas/" + nombre + ".jsp").forward(request, response);
    }

    /** Guarda un mensaje para mostrarlo después de una redirección. */
    static void aviso(HttpServletRequest request, String mensaje) {
        request.getSession().setAttribute("aviso", mensaje);
    }
}
