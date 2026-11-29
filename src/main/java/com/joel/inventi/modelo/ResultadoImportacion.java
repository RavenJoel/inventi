package com.joel.inventi.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Resumen de una importación desde el CSV del tablero de Monday (RF-08).
 */
public class ResultadoImportacion {

    private final List<Equipo> equipos = new ArrayList<>();
    private final List<String> rechazados = new ArrayList<>();

    public List<Equipo> getEquipos() { return equipos; }
    public List<String> getRechazados() { return rechazados; }
    public int getTotalCargados() { return equipos.size(); }
    public int getTotalRechazados() { return rechazados.size(); }
}
