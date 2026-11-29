package com.joel.inventi.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Equipo de cómputo o dispositivo móvil del inventario.
 */
public class Equipo {

    private int idEquipo;
    private String etiqueta;
    private String tipo;
    private String marca;
    private String modelo;
    private String numeroSerie;
    private String sistemaOperativo;
    private LocalDate fechaCompra;
    private LocalDate finGarantia;
    private EstadoEquipo estado = EstadoEquipo.DISPONIBLE;
    private String solucionSeguridad;
    private String versionSeguridad;
    private String notas;
    /** Nombre del colaborador que lo tiene hoy (solo para mostrar en listados). */
    private String colaboradorActual;

    public String getDescripcion() {
        StringBuilder sb = new StringBuilder();
        if (tipo != null) sb.append(tipo).append(' ');
        if (marca != null) sb.append(marca).append(' ');
        if (modelo != null) sb.append(modelo);
        return sb.toString().trim();
    }

    /** Días que faltan para que venza la garantía; null si no se registró. */
    public Long diasParaVencerGarantia(LocalDate hoy) {
        return finGarantia == null ? null : ChronoUnit.DAYS.between(hoy, finGarantia);
    }

    public String getFechaCompraTexto() { return TextoUtil.formatear(fechaCompra); }
    public String getFinGarantiaTexto() { return TextoUtil.formatear(finGarantia); }

    public int getIdEquipo() { return idEquipo; }
    public void setIdEquipo(int idEquipo) { this.idEquipo = idEquipo; }
    public String getEtiqueta() { return etiqueta; }
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getNumeroSerie() { return numeroSerie; }
    public void setNumeroSerie(String numeroSerie) { this.numeroSerie = numeroSerie; }
    public String getSistemaOperativo() { return sistemaOperativo; }
    public void setSistemaOperativo(String sistemaOperativo) { this.sistemaOperativo = sistemaOperativo; }
    public LocalDate getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(LocalDate fechaCompra) { this.fechaCompra = fechaCompra; }
    public LocalDate getFinGarantia() { return finGarantia; }
    public void setFinGarantia(LocalDate finGarantia) { this.finGarantia = finGarantia; }
    public EstadoEquipo getEstado() { return estado; }
    public void setEstado(EstadoEquipo estado) { this.estado = estado; }
    public String getSolucionSeguridad() { return solucionSeguridad; }
    public void setSolucionSeguridad(String solucionSeguridad) { this.solucionSeguridad = solucionSeguridad; }
    public String getVersionSeguridad() { return versionSeguridad; }
    public void setVersionSeguridad(String versionSeguridad) { this.versionSeguridad = versionSeguridad; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public String getColaboradorActual() { return colaboradorActual; }
    public void setColaboradorActual(String colaboradorActual) { this.colaboradorActual = colaboradorActual; }
}
