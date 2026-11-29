package com.joel.inventi.controlador;

import com.joel.inventi.dao.AsignacionDAO;
import com.joel.inventi.dao.BitacoraDAO;
import com.joel.inventi.dao.EquipoDAO;
import com.joel.inventi.modelo.Equipo;
import com.joel.inventi.modelo.EstadoEquipo;
import com.joel.inventi.modelo.ReglasNegocio;
import com.joel.inventi.modelo.TextoUtil;
import com.joel.inventi.modelo.Validador;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Alta, consulta, modificación y baja de equipos (RF-02, RF-06, RF-07).
 */
@WebServlet("/equipos")
public class EquipoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient EquipoDAO equipoDAO = new EquipoDAO();
    private final transient AsignacionDAO asignacionDAO = new AsignacionDAO();
    private final transient BitacoraDAO bitacora = new BitacoraDAO();
    private final transient Validador validador = new Validador();
    private final transient ReglasNegocio reglas = new ReglasNegocio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        request.setAttribute("estados", EstadoEquipo.values());
        if ("nuevo".equals(accion)) {
            request.setAttribute("equipo", new Equipo());
            Web.vista(request, response, "equipo-form", "equipos");
            return;
        }
        if ("editar".equals(accion) || "ver".equals(accion)) {
            Equipo equipo = equipoDAO.buscarPorId(Web.entero(request, "id"));
            if (equipo == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("equipo", equipo);
            request.setAttribute("historial", asignacionDAO.historialDeEquipo(equipo.getIdEquipo()));
            Web.vista(request, response, "equipo-form", "equipos");
            return;
        }
        String texto = request.getParameter("q");
        String estado = request.getParameter("estado");
        EstadoEquipo filtro = (estado == null || estado.isBlank()) ? null : EstadoEquipo.valueOf(estado);
        request.setAttribute("equipos", equipoDAO.listar(texto, filtro));
        request.setAttribute("q", texto);
        request.setAttribute("estadoFiltro", estado);
        Web.vista(request, response, "equipos", "equipos");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Equipo equipo = new Equipo();
        List<String> errores = new ArrayList<>();
        equipo.setIdEquipo(Web.entero(request, "idEquipo"));
        equipo.setEtiqueta(TextoUtil.vacioANulo(request.getParameter("etiqueta")));
        equipo.setTipo(TextoUtil.vacioANulo(request.getParameter("tipo")));
        equipo.setMarca(TextoUtil.vacioANulo(request.getParameter("marca")));
        equipo.setModelo(TextoUtil.vacioANulo(request.getParameter("modelo")));
        equipo.setNumeroSerie(Validador.normalizarSerie(request.getParameter("numeroSerie")));
        equipo.setSistemaOperativo(TextoUtil.vacioANulo(request.getParameter("sistemaOperativo")));
        equipo.setSolucionSeguridad(TextoUtil.vacioANulo(request.getParameter("solucionSeguridad")));
        equipo.setVersionSeguridad(TextoUtil.vacioANulo(request.getParameter("versionSeguridad")));
        equipo.setNotas(TextoUtil.vacioANulo(request.getParameter("notas")));
        try {
            equipo.setFechaCompra(TextoUtil.leerFecha(request.getParameter("fechaCompra")));
            equipo.setFinGarantia(TextoUtil.leerFecha(request.getParameter("finGarantia")));
        } catch (IllegalArgumentException e) {
            errores.add(e.getMessage());
        }
        boolean nuevo = equipo.getIdEquipo() == 0;
        Equipo anterior = nuevo ? null : equipoDAO.buscarPorId(equipo.getIdEquipo());
        if (!nuevo && anterior == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (!nuevo && !reglas.puedeModificarse(anterior)) {
            errores.add("Un equipo dado de baja ya no se puede modificar.");
        }
        // El estado ASIGNADO solo lo cambian las asignaciones, no el formulario
        String estado = request.getParameter("estado");
        EstadoEquipo solicitado = (estado == null || estado.isBlank()) ? EstadoEquipo.DISPONIBLE : EstadoEquipo.valueOf(estado);
        if (!nuevo && anterior.getEstado() == EstadoEquipo.ASIGNADO) {
            equipo.setEstado(EstadoEquipo.ASIGNADO);
        } else if (solicitado == EstadoEquipo.ASIGNADO) {
            errores.add("Para asignar un equipo usa la opción Asignar, así queda registrado en el historial.");
            equipo.setEstado(nuevo ? EstadoEquipo.DISPONIBLE : anterior.getEstado());
        } else {
            equipo.setEstado(solicitado);
        }
        errores.addAll(validador.validarEquipo(equipo));
        if (errores.isEmpty()) {
            boolean guardado = nuevo ? equipoDAO.insertar(equipo) : equipoDAO.actualizar(equipo);
            if (guardado) {
                bitacora.registrar(Web.nombreUsuario(request), nuevo ? "ALTA" : "MODIFICACION", "equipo",
                        equipo.getIdEquipo(), equipo.getEtiqueta() + " / " + equipo.getNumeroSerie()
                        + " / " + equipo.getEstado());
                Web.aviso(request, "Equipo " + equipo.getEtiqueta() + " guardado correctamente.");
                response.sendRedirect(request.getContextPath() + "/equipos");
                return;
            }
            errores.add("Ya existe un equipo con esa etiqueta o con ese número de serie.");
        }
        request.setAttribute("errores", errores);
        request.setAttribute("equipo", equipo);
        request.setAttribute("estados", EstadoEquipo.values());
        if (!nuevo) {
            request.setAttribute("historial", asignacionDAO.historialDeEquipo(equipo.getIdEquipo()));
        }
        Web.vista(request, response, "equipo-form", "equipos");
    }
}
