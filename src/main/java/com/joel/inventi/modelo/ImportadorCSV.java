package com.joel.inventi.modelo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lee el CSV exportado del tablero de Monday y lo convierte en equipos (RF-08).
 * Las columnas se reconocen por su encabezado, sin importar el orden, las mayúsculas o los acentos.
 */
public class ImportadorCSV {

    private static final Map<String, String> SINONIMOS = new HashMap<>();

    static {
        sinonimos("etiqueta", "etiqueta", "name", "nombre", "equipo", "id interno");
        sinonimos("tipo", "tipo", "tipo de equipo", "categoria");
        sinonimos("marca", "marca", "fabricante");
        sinonimos("modelo", "modelo");
        sinonimos("serie", "numero de serie", "no. de serie", "serie", "serial", "n/s", "s/n");
        sinonimos("so", "sistema operativo", "so", "os");
        sinonimos("compra", "fecha de compra", "compra");
        sinonimos("garantia", "fin de garantia", "garantia", "vence garantia");
        sinonimos("estado", "estado", "status", "estatus");
        sinonimos("seguridad", "solucion de seguridad", "antivirus", "endpoint");
        sinonimos("version", "version de seguridad", "version antivirus");
        sinonimos("notas", "notas", "comentarios", "observaciones");
    }

    private static void sinonimos(String campo, String... encabezados) {
        for (String e : encabezados) {
            SINONIMOS.put(e, campo);
        }
    }

    private final Validador validador = new Validador();

    public ResultadoImportacion importar(Reader origen) throws IOException {
        ResultadoImportacion resultado = new ResultadoImportacion();
        BufferedReader lector = new BufferedReader(origen);
        String primera = lector.readLine();
        if (primera == null) {
            resultado.getRechazados().add("El archivo está vacío.");
            return resultado;
        }
        primera = primera.replace("﻿", ""); // BOM de Excel
        char separador = primera.chars().filter(c -> c == ';').count()
                > primera.chars().filter(c -> c == ',').count() ? ';' : ',';
        Map<String, Integer> columnas = mapearEncabezados(dividir(primera, separador));
        if (!columnas.containsKey("serie") || !columnas.containsKey("etiqueta")) {
            resultado.getRechazados().add("El archivo debe tener al menos las columnas de etiqueta (o nombre) y número de serie.");
            return resultado;
        }
        Set<String> seriesVistas = new HashSet<>();
        String linea;
        int numero = 1;
        while ((linea = lector.readLine()) != null) {
            numero++;
            if (linea.isBlank()) {
                continue;
            }
            List<String> valores = dividir(linea, separador);
            try {
                Equipo e = convertir(valores, columnas);
                List<String> errores = validador.validarEquipo(e);
                if (!errores.isEmpty()) {
                    resultado.getRechazados().add("Renglón " + numero + ": " + String.join(" ", errores));
                } else if (!seriesVistas.add(e.getNumeroSerie())) {
                    resultado.getRechazados().add("Renglón " + numero + ": el número de serie "
                            + e.getNumeroSerie() + " está repetido en el archivo.");
                } else {
                    resultado.getEquipos().add(e);
                }
            } catch (IllegalArgumentException ex) {
                resultado.getRechazados().add("Renglón " + numero + ": " + ex.getMessage());
            }
        }
        return resultado;
    }

    private Map<String, Integer> mapearEncabezados(List<String> encabezados) {
        Map<String, Integer> columnas = new HashMap<>();
        for (int i = 0; i < encabezados.size(); i++) {
            String campo = SINONIMOS.get(TextoUtil.normalizar(encabezados.get(i)));
            if (campo != null && !columnas.containsKey(campo)) {
                columnas.put(campo, i);
            }
        }
        return columnas;
    }

    private Equipo convertir(List<String> v, Map<String, Integer> col) {
        Equipo e = new Equipo();
        e.setEtiqueta(valor(v, col, "etiqueta"));
        e.setTipo(valor(v, col, "tipo"));
        e.setMarca(valor(v, col, "marca"));
        e.setModelo(valor(v, col, "modelo"));
        e.setNumeroSerie(Validador.normalizarSerie(valor(v, col, "serie")));
        e.setSistemaOperativo(valor(v, col, "so"));
        e.setFechaCompra(TextoUtil.leerFecha(valor(v, col, "compra")));
        e.setFinGarantia(TextoUtil.leerFecha(valor(v, col, "garantia")));
        e.setEstado(EstadoEquipo.desdeTexto(valor(v, col, "estado")));
        e.setSolucionSeguridad(valor(v, col, "seguridad"));
        e.setVersionSeguridad(valor(v, col, "version"));
        e.setNotas(valor(v, col, "notas"));
        // Al importar, nadie tiene asignado el equipo todavía en InvenTI
        if (e.getEstado() == EstadoEquipo.ASIGNADO) {
            e.setEstado(EstadoEquipo.DISPONIBLE);
            e.setNotas(((e.getNotas() == null) ? "" : e.getNotas() + " ")
                    + "[Importado como asignado: registrar la asignación en InvenTI]");
        }
        return e;
    }

    private String valor(List<String> v, Map<String, Integer> col, String campo) {
        Integer i = col.get(campo);
        return (i == null || i >= v.size()) ? null : TextoUtil.vacioANulo(v.get(i));
    }

    /** Divide un renglón CSV respetando los valores entre comillas. */
    static List<String> dividir(String linea, char separador) {
        List<String> partes = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (entreComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (c == separador && !entreComillas) {
                partes.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        partes.add(actual.toString());
        return partes;
    }
}
