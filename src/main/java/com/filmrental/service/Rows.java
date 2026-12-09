package com.filmrental.service;

import com.filmrental.dto.Dtos;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/** Owner: Vishwanath — maps shared query rows and pages Store and Actor results. */
final class Rows {
    private Rows() {}

    static String text(Object[] row, int index) { return row[index] == null ? null : row[index].toString(); }
    static Integer integer(Object[] row, int index) { return row[index] == null ? null : ((Number) row[index]).intValue(); }
    static Integer year(Object[] row, int index) { Object value = row[index]; return value == null ? null : value instanceof java.sql.Date date ? date.toLocalDate().getYear() : ((Number) value).intValue(); }
    static long number(Object[] row, int index) { return row[index] == null ? 0 : ((Number) row[index]).longValue(); }
    static BigDecimal decimal(Object[] row, int index) { return row[index] == null ? BigDecimal.ZERO : new BigDecimal(row[index].toString()); }
    static boolean bool(Object value) { return value instanceof Boolean b ? b : value instanceof Number n && n.intValue() != 0; }

    static boolean matches(String search, String... values) {
        String term = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        for (String value : values) if (value != null && value.toLowerCase(Locale.ROOT).contains(term)) return true;
        return term.isEmpty();
    }

    static <T> Dtos.Page<T> page(List<T> rows, int page, int size) {
        int safePage = Math.max(0, page), safeSize = Math.max(1, size);
        long start = (long) safePage * safeSize;
        List<T> content = start >= rows.size() ? List.of() : rows.subList((int) start, Math.min(rows.size(), (int) start + safeSize));
        return new Dtos.Page<>(content, safePage, safeSize, rows.size());
    }
}
