package com.joel.inventi.modelo;

import java.time.LocalDateTime;

/**
 * Entrega de un equipo a un colaborador. Mientras no tenga fecha de devolución, está activa.
 */
public class Asignacion {

    private int idAsignacion;
    private int idEquipo;
    private int idColaborador;
    private LocalDateTime fechaEntrega;
    private LocalDateTime fechaDevolucion;
    private String estadoEntrega;
    private String estadoDevolucion;
    private String entregadoPor;

    // Datos de las tablas relacionadas, para mostrar en el historial y en el resguardo
    private String equipoEtiqueta;
    private String equipoDescripcion;
    private String equipoSerie;
    private String equipoSistema;
    private String colaboradorNombre;
    private String colaboradorArea;
    private String colaboradorPuesto;

    public boolean isActiva() {
        return fechaDevolucion == null;
    }

    public String getFechaEntregaTexto() { return TextoUtil.formatear(fechaEntrega); }
    public String getFechaDevolucionTexto() { return TextoUtil.formatear(fechaDevolucion); }

    public int getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(int idAsignacion) { this.idAsignacion = idAsignacion; }
    public int getIdEquipo() { return idEquipo; }
    public void setIdEquipo(int idEquipo) { this.idEquipo = idEquipo; }
    public int getIdColaborador() { return idColaborador; }
    public void setIdColaborador(int idColaborador) { this.idColaborador = idColaborador; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public LocalDateTime getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDateTime fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
    public String getEstadoEntrega() { return estadoEntrega; }
    public void setEstadoEntrega(String estadoEntrega) { this.estadoEntrega = estadoEntrega; }
    public String getEstadoDevolucion() { return estadoDevolucion; }
    public void setEstadoDevolucion(String estadoDevolucion) { this.estadoDevolucion = estadoDevolucion; }
    public String getEntregadoPor() { return entregadoPor; }
    public void setEntregadoPor(String entregadoPor) { this.entregadoPor = entregadoPor; }
    public String getEquipoEtiqueta() { return equipoEtiqueta; }
    public void setEquipoEtiqueta(String equipoEtiqueta) { this.equipoEtiqueta = equipoEtiqueta; }
    public String getEquipoDescripcion() { return equipoDescripcion; }
    public void setEquipoDescripcion(String equipoDescripcion) { this.equipoDescripcion = equipoDescripcion; }
    public String getEquipoSerie() { return equipoSerie; }
    public void setEquipoSerie(String equipoSerie) { this.equipoSerie = equipoSerie; }
    public String getEquipoSistema() { return equipoSistema; }
    public void setEquipoSistema(String equipoSistema) { this.equipoSistema = equipoSistema; }
    public String getColaboradorNombre() { return colaboradorNombre; }
    public void setColaboradorNombre(String colaboradorNombre) { this.colaboradorNombre = colaboradorNombre; }
    public String getColaboradorArea() { return colaboradorArea; }
    public void setColaboradorArea(String colaboradorArea) { this.colaboradorArea = colaboradorArea; }
    public String getColaboradorPuesto() { return colaboradorPuesto; }
    public void setColaboradorPuesto(String colaboradorPuesto) { this.colaboradorPuesto = colaboradorPuesto; }
}
