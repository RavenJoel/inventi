package com.joel.inventi.controlador;

import com.joel.inventi.dao.BitacoraDAO;
import com.joel.inventi.dao.EquipoDAO;
import com.joel.inventi.modelo.Equipo;
import com.joel.inventi.modelo.ImportadorCSV;
import com.joel.inventi.modelo.ResultadoImportacion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

/**
 * Importación inicial de equipos desde el CSV exportado del tablero de Monday (RF-08).
 */
@WebServlet("/importar")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024)
public class ImportarServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient EquipoDAO equipoDAO = new EquipoDAO();
    private final transient BitacoraDAO bitacora = new BitacoraDAO();
    private final transient ImportadorCSV importador = new ImportadorCSV();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Web.vista(request, response, "importar", "importar");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Part archivo = request.getPart("archivo");
        if (archivo == null || archivo.getSize() == 0) {
            request.setAttribute("error", "Selecciona el archivo CSV exportado del tablero.");
            Web.vista(request, response, "importar", "importar");
            return;
        }
        ResultadoImportacion resultado;
        try (Reader lector = new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8)) {
            resultado = importador.importar(lector);
        }
        // Los renglones válidos se guardan; si chocan con un equipo que ya existe, se reportan
        Iterator<Equipo> it = resultado.getEquipos().iterator();
        while (it.hasNext()) {
            Equipo e = it.next();
            if (!equipoDAO.insertar(e)) {
                resultado.getRechazados().add(e.getEtiqueta() + " (" + e.getNumeroSerie()
                        + "): ya existe en InvenTI.");
                it.remove();
            }
        }
        bitacora.registrar(Web.nombreUsuario(request), "IMPORTACION", "equipo", 0,
                resultado.getTotalCargados() + " cargados, " + resultado.getTotalRechazados() + " rechazados");
        request.setAttribute("resultado", resultado);
        Web.vista(request, response, "importar", "importar");
    }
}
