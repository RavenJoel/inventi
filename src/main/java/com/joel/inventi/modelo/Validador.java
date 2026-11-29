package com.joel.inventi.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reglas de validación de los datos que se capturan en los formularios y en la importación.
 * Regresa la lista de errores; si está vacía, los datos son válidos.
 */
public class Validador {

    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern SERIE = Pattern.compile("^[A-Z0-9-]{4,40}$");

    /** Número de serie en mayúsculas y sin espacios, para que no se dupliquen por formato. */
    public static String normalizarSerie(String serie) {
        return serie == null ? null : serie.trim().toUpperCase().replaceAll("\\s+", "");
    }

    public List<String> validarEquipo(Equipo e) {
        List<String> errores = new ArrayList<>();
        if (e.getEtiqueta() == null || e.getEtiqueta().isBlank()) {
            errores.add("La etiqueta interna es obligatoria.");
        } else if (e.getEtiqueta().length() > 20) {
            errores.add("La etiqueta interna no puede tener más de 20 caracteres.");
        }
        if (e.getTipo() == null || e.getTipo().isBlank()) {
            errores.add("El tipo de equipo es obligatorio.");
        }
        String serie = normalizarSerie(e.getNumeroSerie());
        if (serie == null || serie.isEmpty()) {
            errores.add("El número de serie es obligatorio.");
        } else if (!SERIE.matcher(serie).matches()) {
            errores.add("El número de serie solo puede tener letras, números y guiones (4 a 40 caracteres).");
        }
        if (e.getSistemaOperativo() == null || e.getSistemaOperativo().isBlank()) {
            errores.add("El sistema operativo es obligatorio.");
        }
        LocalDate hoy = LocalDate.now();
        if (e.getFechaCompra() != null && e.getFechaCompra().isAfter(hoy)) {
            errores.add("La fecha de compra no puede ser futura.");
        }
        if (e.getFechaCompra() != null && e.getFinGarantia() != null
                && e.getFinGarantia().isBefore(e.getFechaCompra())) {
            errores.add("El fin de la garantía no puede ser anterior a la fecha de compra.");
        }
        if (e.getEstado() == null) {
            errores.add("El estado del equipo es obligatorio.");
        }
        return errores;
    }

    public List<String> validarColaborador(Colaborador c) {
        List<String> errores = new ArrayList<>();
        if (c.getNombre() == null || c.getNombre().trim().length() < 3) {
            errores.add("El nombre del colaborador debe tener al menos 3 caracteres.");
        }
        if (c.getArea() == null || c.getArea().isBlank()) {
            errores.add("El área es obligatoria.");
        }
        if (c.getCorreo() == null || !CORREO.matcher(c.getCorreo().trim()).matches()) {
            errores.add("El correo no tiene un formato válido.");
        }
        return errores;
    }
}
