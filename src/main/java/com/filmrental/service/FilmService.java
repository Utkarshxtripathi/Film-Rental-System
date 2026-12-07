package com.filmrental.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.filmrental.dto.FilmDtos;
import com.filmrental.repository.FilmRepository;

/** Owner: Utkarsh — coordinates film search, paging, and connected Sakila reads. */
@Service
@Transactional(readOnly = true)
public class FilmService {
    private final FilmRepository repository;

    public FilmService(FilmRepository repository) {
        this.repository = repository;
    }

    /** Owner: Utkarsh — returns one title-search page and its total count. */
    public FilmDtos.Page<FilmDtos.Film> list(String search, int page, int size) {
        String like = "%" + (search == null ? "" : search.trim()) + "%";
        int offset = Math.multiplyExact(page, size);
        List<FilmDtos.Film> films = repository.search(like, size, offset).stream()
                .map(FilmService::film).toList();
        return new FilmDtos.Page<>(films, page, size, repository.countSearch(like));
    }

    /** Owner: Utkarsh — returns one film or a clear 404 response. */
    public FilmDtos.Film find(Integer id) {
        Object[] row = repository.find(id);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Film not found");
        return film(row);
    }

    /** Owner: Utkarsh — returns actor names connected through FILM_ACTOR. */
    public List<FilmDtos.FilmActor> actors(Integer id) {
        find(id);
        return repository.actors(id).stream()
                .map(r -> new FilmDtos.FilmActor(integer(r[0]), text(r[1]), text(r[2]))).toList();
    }

    /** Owner: Utkarsh — returns category names connected through FILM_CATEGORY. */
    public List<FilmDtos.FilmCategory> categories(Integer id) {
        find(id);
        return repository.categories(id).stream()
                .map(r -> new FilmDtos.FilmCategory(integer(r[0]), text(r[1]))).toList();
    }

    /** Owner: Utkarsh — returns copies and current rental state grouped by store city. */
    public List<FilmDtos.StoreAvailability> availability(Integer id) {
        find(id);
        return repository.availability(id).stream()
                .map(r -> new FilmDtos.StoreAvailability(text(r[0]), text(r[1]), number(r[2]),
                        number(r[3]), number(r[4]))).toList();
    }

    private static FilmDtos.Film film(Object[] row) {
        return new FilmDtos.Film(integer(row[0]), text(row[1]), integer(row[2]), text(row[3]),
                text(row[4]), decimal(row[5]), text(row[6]), text(row[7]), integer(row[8]));
    }

    private static Integer integer(Object value) {
        return value == null ? null : ((Number) value).intValue();
    }

    private static long number(Object value) {
        return value == null ? 0 : ((Number) value).longValue();
    }

    private static BigDecimal decimal(Object value) {
        return value == null ? null : value instanceof BigDecimal money ? money : new BigDecimal(value.toString());
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }
}
