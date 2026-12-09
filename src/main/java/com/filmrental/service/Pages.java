package com.filmrental.service;

import com.filmrental.dto.Dtos;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Owner: Shared Team — pages the small Actor and Store master tables. */
final class Pages {
    private Pages() {}

    static String searchTerm(String search) {
        return search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
    }

    static boolean matches(String value, String term) {
        return value.toLowerCase(Locale.ROOT).contains(term);
    }

    static <T, R> Dtos.Page<R> of(List<T> rows, int page, int size, Function<T, R> map) {
        int start = (int) Math.min((long) page * size, rows.size());
        int end = Math.min(start + size, rows.size());
        return new Dtos.Page<>(rows.subList(start, end).stream().map(map).toList(), page, size, rows.size());
    }
}
