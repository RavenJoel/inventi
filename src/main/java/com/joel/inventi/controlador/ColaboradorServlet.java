package com.joel.inventi.controlador;

import com.joel.inventi.dao.AsignacionDAO;
import com.joel.inventi.dao.BitacoraDAO;
import com.joel.inventi.dao.ColaboradorDAO;
import com.joel.inventi.modelo.Colaborador;
import com.joel.inventi.modelo.TextoUtil;
import com.joel.inventi.modelo.Validador;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Registro de colaboradores (RF-09) y su historial de equipos (RF-11).
 */
@WebServlet("/colaboradores")
public class ColaboradorServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient ColaboradorDAO colaboradorDAO = new ColaboradorDAO();
    private final transient AsignacionDAO asignacionDAO = new AsignacionDAO();
    private final transient BitacoraDAO bitacora = new BitacoraDAO();
    private final transient Validador validador = new Validador();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Web.entero(request, "id");
        if (id > 0) {
            Colaborador c = colaboradorDAO.buscarPorId(id);
            if (c == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("colaborador", c);
            request.setAttribute("historial", asignacionDAO.historialDeColaborador(id));
        } else {
            request.setAttribute("colaborador", new Colaborador());
        }
        request.setAttribute("colaboradores", colaboradorDAO.listar(false));
        Web.vista(request, response, "colaboradores", "colaboradores");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Colaborador c = new Colaborador();
        c.setIdColaborador(Web.entero(request, "idColaborador"));
        c.setNombre(TextoUtil.vacioANulo(request.getParameter("nombre")));
        c.setArea(TextoUtil.vacioANulo(request.getParameter("area")));
        c.setPuesto(TextoUtil.vacioANulo(request.getParameter("puesto")));
        c.setCorreo(TextoUtil.vacioANulo(request.getParameter("correo")));
        c.setActivo(request.getParameter("activo") != null);
        List<String> errores = validador.validarColaborador(c);
        if (errores.isEmpty()) {
            boolean nuevo = c.getIdColaborador() == 0;
            if (colaboradorDAO.guardar(c)) {
                bitacora.registrar(Web.nombreUsuario(request), nuevo ? "ALTA" : "MODIFICACION", "colaborador",
                        c.getIdColaborador(), c.getNombre() + " / " + c.getArea());
                Web.aviso(request, "Colaborador " + c.getNombre() + " guardado correctamente.");
                response.sendRedirect(request.getContextPath() + "/colaboradores");
                return;
            }
            errores.add("Ya existe un colaborador con ese correo.");
        }
        request.setAttribute("errores", errores);
        request.setAttribute("colaborador", c);
        request.setAttribute("colaboradores", colaboradorDAO.listar(false));
        Web.vista(request, response, "colaboradores", "colaboradores");
    }
}
