package org.biblioteca.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Métodos utilitários para conversão de datas nos formatos
 * português (dd/MM/yyyy) e inglês (suportado: "MMMM d, yyyy", "MMMM yyyy", "yyyy").
 */
public class DateUtils {
    private static final String[] FORMATOS = {"MMMM d, yyyy", "MMMM yyyy", "yyyy"};

    private DateUtils() {
    }

    /**
     * @param data data em inglês (ex: "January 1, 1900") ou apenas ano ("1900")
     * @return data convertida, ou null se não for possível interpretar
     */
    public static LocalDate parsearDataIngles(String data) {
        if (data == null) return null;
        data = data.trim();

        if (data.matches("\\d{4}")) {
            return LocalDate.of(Integer.parseInt(data), 1, 1);
        }

        for (String formato : FORMATOS) {
            try {
                return LocalDate.parse(data, DateTimeFormatter.ofPattern(formato, Locale.ENGLISH));
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    /**
     * @param data data no formato dd/MM/yyyy
     * @return data convertida, ou null se inválida ou vazia
     */
    public static LocalDate parsearDataBR(String data) {
        if (data == null || data.isBlank())
            return null;
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return LocalDate.parse(data.trim(), fmt);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
