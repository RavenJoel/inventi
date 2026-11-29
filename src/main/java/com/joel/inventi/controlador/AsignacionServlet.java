package com.joel.inventi.controlador;

import com.joel.inventi.dao.AsignacionDAO;
import com.joel.inventi.dao.BitacoraDAO;
import com.joel.inventi.dao.ColaboradorDAO;
import com.joel.inventi.dao.EquipoDAO;
import com.joel.inventi.modelo.Asignacion;
import com.joel.inventi.modelo.Equipo;
import com.joel.inventi.modelo.EstadoEquipo;
import com.joel.inventi.modelo.ReglasNegocio;
import com.joel.inventi.modelo.TextoUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Asignación y devolución de equipos (RF-10) con su historial (RF-11).
 */
@WebServlet("/asignaciones")
public class AsignacionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient EquipoDAO equipoDAO = new EquipoDAO();
    private final transient ColaboradorDAO colaboradorDAO = new ColaboradorDAO();
    private final transient AsignacionDAO asignacionDAO = new AsignacionDAO();
    private final transient BitacoraDAO bitacora = new BitacoraDAO();
    private final transient ReglasNegocio reglas = new ReglasNegocio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Equipo equipo = equipoDAO.buscarPorId(Web.entero(request, "equipo"));
        if (equipo == null) {
            response.sendRedirect(request.getContextPath() + "/equipos");
            return;
        }
        mostrar(request, response, equipo);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        Equipo equipo = equipoDAO.buscarPorId(Web.entero(request, "idEquipo"));
        if (equipo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if ("asignar".equals(accion)) {
            int idColaborador = Web.entero(request, "idColaborador");
            if (!reglas.puedeAsignarse(equipo)) {
                request.setAttribute("error", "El equipo no está disponible para asignarse.");
            } else if (colaboradorDAO.buscarPorId(idColaborador) == null) {
                request.setAttribute("error", "Selecciona al colaborador que recibe el equipo.");
            } else {
                Asignacion a = new Asignacion();
                a.setIdEquipo(equipo.getIdEquipo());
                a.setIdColaborador(idColaborador);
                a.setEstadoEntrega(TextoUtil.vacioANulo(request.getParameter("estadoEntrega")));
                a.setEntregadoPor(Web.usuario(request).getNombre());
                if (asignacionDAO.asignar(a)) {
                    bitacora.registrar(Web.nombreUsuario(request), "ASIGNACION", "equipo", equipo.getIdEquipo(),
                            "Asignación " + a.getIdAsignacion() + " al colaborador " + idColaborador);
                    response.sendRedirect(request.getContextPath() + "/resguardo?id=" + a.getIdAsignacion());
                    return;
                }
                request.setAttribute("error", "El equipo ya tiene una asignación activa.");
            }
        } else if ("devolver".equals(accion)) {
            int idAsignacion = Web.entero(request, "idAsignacion");
            boolean reparacion = request.getParameter("requiereReparacion") != null;
            EstadoEquipo nuevoEstado = reglas.estadoDespuesDeDevolucion(reparacion);
            if (asignacionDAO.devolver(idAsignacion, TextoUtil.vacioANulo(request.getParameter("estadoDevolucion")),
                    nuevoEstado)) {
                bitacora.registrar(Web.nombreUsuario(request), "DEVOLUCION", "equipo", equipo.getIdEquipo(),
                        "Asignación " + idAsignacion + "; queda " + nuevoEstado);
                Web.aviso(request, "Se registró la devolución de " + equipo.getEtiqueta() + ".");
                response.sendRedirect(request.getContextPath() + "/asignaciones?equipo=" + equipo.getIdEquipo());
                return;
            }
            request.setAttribute("error", "La asignación ya estaba cerrada.");
        }
        mostrar(request, response, equipoDAO.buscarPorId(equipo.getIdEquipo()));
    }

    private void mostrar(HttpServletRequest request, HttpServletResponse response, Equipo equipo)
            throws ServletException, IOException {
        request.setAttribute("equipo", equipo);
        request.setAttribute("puedeAsignarse", reglas.puedeAsignarse(equipo));
        request.setAttribute("activa", asignacionDAO.activaDeEquipo(equipo.getIdEquipo()));
        request.setAttribute("historial", asignacionDAO.historialDeEquipo(equipo.getIdEquipo()));
        request.setAttribute("colaboradores", colaboradorDAO.listar(true));
        Web.vista(request, response, "asignacion", "equipos");
    }
}
