package com.joel.inventi.controlador;

import com.joel.inventi.modelo.Usuario;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Seguridad de la aplicación (RF-04):
 * - sin sesión, todas las páginas redirigen al login;
 * - solo el rol Administrador puede enviar formularios (POST) o importar;
 * - el rol Consulta solo puede ver información y reportes.
 */
@WebFilter("/*")
public class FiltroSesion extends HttpFilter {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        if (ruta.equals("/login") || ruta.startsWith("/css/") || ruta.equals("/favicon.ico")) {
            chain.doFilter(request, response);
            return;
        }
        Usuario usuario = Web.usuario(request);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        boolean soloAdmin = "POST".equalsIgnoreCase(request.getMethod()) || ruta.startsWith("/importar");
        if (soloAdmin && !usuario.isAdmin() && !ruta.equals("/logout")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Tu rol solo permite consultar información.");
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }
}
