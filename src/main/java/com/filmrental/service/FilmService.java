package com.filmrental.service;

import com.filmrental.config.RecordKeys;
import static com.filmrental.config.RecordKeys.Kind.FILM;
import com.filmrental.dto.FilmDtos;
import com.filmrental.entity.Actor;
import com.filmrental.entity.Film;
import com.filmrental.entity.Inventory;
import com.filmrental.repository.FilmRepository;
import com.filmrental.repository.InventoryRepository;
import com.filmrental.repository.RentalRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Owner: Utkarsh — coordinates film search, paging, and connected Sakila reads. */
@Service
@Transactional(readOnly = true)
public class FilmService {
    private final FilmRepository films;
    private final InventoryRepository inventory;
    private final RentalRepository rentals;
    private final RecordKeys keys;

    public FilmService(FilmRepository films, InventoryRepository inventory, RentalRepository rentals, RecordKeys keys) {
        this.films = films;
        this.inventory = inventory;
        this.rentals = rentals;
        this.keys = keys;
    }

    /** Owner: Utkarsh — searches with a derived method and database pagination. */
    public FilmDtos.Page<FilmDtos.Film> list(String search, int page, int size) {
        String term = search == null ? "" : search.trim();
        var result = films.findDistinctByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategories_NameContainingIgnoreCase(
                term, term, term, PageRequest.of(page, size, Sort.by("title")));
        return new FilmDtos.Page<>(result.getContent().stream().map(this::film).toList(),
                page, size, result.getTotalElements());
    }

    /** Owner: Utkarsh — returns one film or a clear 404 response. */
    public FilmDtos.Film find(String key) {
        return film(requireFilm(key));
    }

    /** Owner: Utkarsh — returns actor names connected through FILM_ACTOR. */
    public List<FilmDtos.FilmActor> actors(String key) {
        return requireFilm(key).getActors().stream()
                .sorted(Comparator.comparing(Actor::getLastName).thenComparing(Actor::getFirstName))
                .map(actor -> new FilmDtos.FilmActor(actor.getFirstName(), actor.getLastName()))
                .toList();
    }

    /** Owner: Utkarsh — returns category names connected through FILM_CATEGORY. */
    public List<FilmDtos.FilmCategory> categories(String key) {
        return requireFilm(key).getCategories().stream().sorted(Comparator.comparing(category -> category.getName()))
                .map(category -> new FilmDtos.FilmCategory(category.getName())).toList();
    }

    /** Owner: Utkarsh — summarizes available and checked-out copies by store city. */
    public List<FilmDtos.StoreAvailability> availability(String key) {
        Integer id = requireFilm(key).getId();
        List<Inventory> copies = inventory.findByFilm_Id(id);
        Set<Integer> copyIds = copies.stream().map(Inventory::getId).collect(Collectors.toSet());
        Set<Integer> checkedOut = copyIds.isEmpty() ? Set.of() : rentals
                .findByInventory_IdInAndReturnDateIsNull(copyIds).stream()
                .map(rental -> rental.getInventory().getId()).collect(Collectors.toSet());
        Map<Location, long[]> totals = new HashMap<>();

        for (Inventory copy : copies) {
            var city = copy.getStore().getAddress().getCity();
            Location location = new Location(city.getCity(), city.getCountry().getName());
            long[] counts = totals.computeIfAbsent(location, ignored -> new long[3]);
            counts[0]++;
            counts[checkedOut.contains(copy.getId()) ? 2 : 1]++;
        }

        return totals.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Location::country).thenComparing(Location::city)))
                .map(entry -> new FilmDtos.StoreAvailability(entry.getKey().city(), entry.getKey().country(),
                        entry.getValue()[0], entry.getValue()[1], entry.getValue()[2])).toList();
    }

    private Film requireFilm(String key) {
        return films.findById(keys.decode(FILM, key)).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Film not found"));
    }

    private FilmDtos.Film film(Film film) {
        String categories = film.getCategories().stream().map(category -> category.getName()).sorted()
                .collect(Collectors.joining(", "));
        return new FilmDtos.Film(keys.encode(FILM, film.getId()), film.getTitle(), film.getReleaseYear(), categories,
                film.getRating(), film.getRentalRate(), film.getDescription(), film.getLanguage().getName(),
                film.getLength());
    }

    private record Location(String city, String country) {}
}
