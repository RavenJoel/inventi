package com.joel.inventi.dao;

/**
 * Error de acceso a la base de datos que las capas superiores pueden mostrar sin detalles técnicos.
 */
public class AccesoDatosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
