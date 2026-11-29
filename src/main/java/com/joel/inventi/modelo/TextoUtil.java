package com.joel.inventi.modelo;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Utilidades de texto y fechas que usan el modelo y las vistas.
 */
public final class TextoUtil {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private TextoUtil() {
    }

    /** Minúsculas, sin acentos y sin espacios de sobra: sirve para comparar encabezados y estados. */
    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }

    public static String vacioANulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    /** Acepta fechas como 31/12/2026 o 2026-12-31. Regresa null si el texto está vacío. */
    public static LocalDate leerFecha(String texto) {
        String t = vacioANulo(texto);
        if (t == null) {
            return null;
        }
        try {
            if (t.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return LocalDate.parse(t);
            }
            return LocalDate.parse(t, DateTimeFormatter.ofPattern("d/M/yyyy"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha no válida: " + t, e);
        }
    }

    public static String formatear(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FECHA);
    }

    public static String formatear(LocalDateTime fechaHora) {
        return fechaHora == null ? "" : fechaHora.format(FECHA_HORA);
    }
}
