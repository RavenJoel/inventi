package com.joel.inventi.modelo;

/**
 * Colaborador de la empresa al que se le asignan equipos.
 */
public class Colaborador {

    private int idColaborador;
    private String nombre;
    private String area;
    private String puesto;
    private String correo;
    private boolean activo = true;
    private int equiposAsignados;

    public int getIdColaborador() { return idColaborador; }
    public void setIdColaborador(int idColaborador) { this.idColaborador = idColaborador; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public int getEquiposAsignados() { return equiposAsignados; }
    public void setEquiposAsignados(int equiposAsignados) { this.equiposAsignados = equiposAsignados; }
}
