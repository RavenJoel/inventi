package com.joel.inventi.controlador;

import com.joel.inventi.dao.AsignacionDAO;
import com.joel.inventi.dao.EquipoDAO;
import com.joel.inventi.modelo.ReglasNegocio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * Tablero principal: totales por estado y sistema operativo, garantías por vencer y últimos movimientos (RF-01).
 */
@WebServlet("/tablero")
public class TableroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient EquipoDAO equipoDAO = new EquipoDAO();
    private final transient AsignacionDAO asignacionDAO = new AsignacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Map<String, Integer> porEstado = equipoDAO.contarPorEstado();
        request.setAttribute("porEstado", porEstado);
        request.setAttribute("total", porEstado.values().stream().mapToInt(Integer::intValue).sum());
        request.setAttribute("porSistema", equipoDAO.contarPorSistema());
        request.setAttribute("garantias", equipoDAO.garantiasPorVencer(ReglasNegocio.DIAS_AVISO_GARANTIA));
        request.setAttribute("diasAviso", ReglasNegocio.DIAS_AVISO_GARANTIA);
        request.setAttribute("recientes", asignacionDAO.recientes(5));
        Web.vista(request, response, "tablero", "tablero");
    }
}
