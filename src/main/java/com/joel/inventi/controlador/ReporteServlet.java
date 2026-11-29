package com.joel.inventi.controlador;

import com.joel.inventi.dao.AsignacionDAO;
import com.joel.inventi.dao.EquipoDAO;
import com.joel.inventi.modelo.Equipo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Reportes por sistema operativo, área y solución de seguridad, con exportación a Excel (RF-13).
 */
@WebServlet("/reportes")
public class ReporteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient EquipoDAO equipoDAO = new EquipoDAO();
    private final transient AsignacionDAO asignacionDAO = new AsignacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("csv".equals(request.getParameter("exportar"))) {
            exportar(response, equipoDAO.listar(null, null));
            return;
        }
        request.setAttribute("porSistema", equipoDAO.contarPorSistema());
        request.setAttribute("porSeguridad", equipoDAO.contarPorSeguridad());
        request.setAttribute("porArea", asignacionDAO.contarActivasPorArea());
        request.setAttribute("porEstado", equipoDAO.contarPorEstado());
        Web.vista(request, response, "reportes", "reportes");
    }

    /** CSV con BOM y separador de coma para que Excel lo abra con acentos correctos. */
    private void exportar(HttpServletResponse response, List<Equipo> equipos) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"inventario-ti.csv\"");
        PrintWriter out = response.getWriter();
        out.write('﻿');
        out.println("Etiqueta,Tipo,Marca,Modelo,Numero de serie,Sistema operativo,Estado,Asignado a,"
                + "Fin de garantia,Solucion de seguridad");
        for (Equipo e : equipos) {
            out.println(String.join(",", csv(e.getEtiqueta()), csv(e.getTipo()), csv(e.getMarca()),
                    csv(e.getModelo()), csv(e.getNumeroSerie()), csv(e.getSistemaOperativo()),
                    csv(e.getEstado().getEtiqueta()), csv(e.getColaboradorActual()), csv(e.getFinGarantiaTexto()),
                    csv(e.getSolucionSeguridad())));
        }
    }

    private static String csv(String valor) {
        if (valor == null) {
            return "";
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
