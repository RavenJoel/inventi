package com.joel.inventi.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ImportadorCSVTest {

    private final ImportadorCSV importador = new ImportadorCSV();

    @Test
    @DisplayName("Importa un CSV de Monday con encabezados en desorden y acentos")
    void importaCsvDeMonday() throws IOException {
        String csv = "﻿Name,Número de serie,Sistema Operativo,Tipo,Marca,Estado,Fin de garantía,Antivirus\n"
                + "EA-LAP-001,abc 1234,Windows 11,Laptop,Dell,Disponible,31/12/2027,Kaspersky\n"
                + "EA-MAC-002,C02XYZ99,macOS 15,Laptop,Apple,En reparación,2027-06-30,Kaspersky\n";
        ResultadoImportacion r = importador.importar(new StringReader(csv));
        assertEquals(2, r.getTotalCargados());
        assertEquals(0, r.getTotalRechazados());
        Equipo primero = r.getEquipos().get(0);
        assertEquals("ABC1234", primero.getNumeroSerie());
        assertEquals(LocalDate.of(2027, 12, 31), primero.getFinGarantia());
        assertEquals(EstadoEquipo.EN_REPARACION, r.getEquipos().get(1).getEstado());
    }

    @Test
    @DisplayName("Rechaza renglones sin serie y series repetidas")
    void rechazaRenglonesInvalidos() throws IOException {
        String csv = "Etiqueta,Serie,SO,Tipo\n"
                + "EA-001,SERIE01,Windows 11,Laptop\n"
                + "EA-002,,Windows 11,Laptop\n"
                + "EA-003,SERIE01,iOS 18,Celular\n";
        ResultadoImportacion r = importador.importar(new StringReader(csv));
        assertEquals(1, r.getTotalCargados());
        assertEquals(2, r.getTotalRechazados());
        assertTrue(r.getRechazados().get(1).contains("repetido"));
    }

    @Test
    @DisplayName("Respeta comas dentro de comillas y separador de punto y coma")
    void comillasYPuntoYComa() throws IOException {
        String csv = "Etiqueta;Serie;SO;Tipo;Notas\n"
                + "EA-010;XYZ9876;Android 15;Celular;\"Pantalla estrellada; funciona\"\n";
        ResultadoImportacion r = importador.importar(new StringReader(csv));
        assertEquals(1, r.getTotalCargados());
        assertEquals("Pantalla estrellada; funciona", r.getEquipos().get(0).getNotas());
    }

    @Test
    @DisplayName("Un equipo marcado como asignado en Monday entra como disponible con nota")
    void asignadoEntraComoDisponible() throws IOException {
        String csv = "Etiqueta,Serie,SO,Tipo,Estado\nEA-020,QWE4567,Windows 11,Laptop,Asignado\n";
        Equipo e = importador.importar(new StringReader(csv)).getEquipos().get(0);
        assertEquals(EstadoEquipo.DISPONIBLE, e.getEstado());
        assertTrue(e.getNotas().contains("registrar la asignación"));
    }
}
