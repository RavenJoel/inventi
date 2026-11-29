package com.joel.inventi.controlador;

import com.joel.inventi.dao.AsignacionDAO;
import com.joel.inventi.modelo.Asignacion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Resguardo de entrega listo para imprimir o guardar como PDF desde el navegador (RF-12).
 */
@WebServlet("/resguardo")
public class ResguardoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient AsignacionDAO asignacionDAO = new AsignacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Asignacion a = asignacionDAO.buscarPorId(Web.entero(request, "id"));
        if (a == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("a", a);
        request.getRequestDispatcher("/WEB-INF/vistas/resguardo.jsp").forward(request, response);
    }
}
