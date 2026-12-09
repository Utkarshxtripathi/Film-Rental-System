package com.filmrental.service;

import com.filmrental.config.RecordKeys;
import static com.filmrental.config.RecordKeys.Kind.ACTOR;
import com.filmrental.dto.Dtos;
import com.filmrental.entity.Actor;
import com.filmrental.entity.Category;
import com.filmrental.entity.Film;
import com.filmrental.repository.ActorRepository;
import com.filmrental.repository.FilmRepository;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Owner: Janhavi — searches actors and shows their film credits. */
@Service
@Transactional(readOnly = true)
public class ActorService {
    private final ActorRepository actors;
    private final FilmRepository films;
    private final RecordKeys keys;

    public ActorService(ActorRepository actors, FilmRepository films, RecordKeys keys) {
        this.actors = actors;
        this.films = films;
        this.keys = keys;
    }

    public Dtos.Page<Dtos.Actor> list(String search, int page, int size) {
        String term = Pages.searchTerm(search);
        var matches = actors.findAll(Sort.by("lastName", "firstName", "id")).stream()
                .filter(actor -> Pages.matches(actor.getFirstName() + " " + actor.getLastName(), term))
                .toList();
        return Pages.of(matches, page, size, this::summary);
    }

    public Dtos.Actor find(String key) {
        return summary(requireActor(key));
    }

    public List<Dtos.FilmCredit> films(String key) {
        return films.findDistinctByActors_IdOrderByTitleAsc(requireActor(key).getId()).stream()
                .flatMap(film -> film.getCategories().isEmpty() ? Stream.of(credit(film, null))
                        : film.getCategories().stream().map(Category::getName).sorted()
                                .map(category -> credit(film, category)))
                .toList();
    }

    private Actor requireActor(String key) {
        return actors.findById(keys.decode(ACTOR, key)).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Actor not found."));
    }

    private Dtos.Actor summary(Actor actor) {
        return new Dtos.Actor(keys.encode(ACTOR, actor.getId()), actor.getFirstName(), actor.getLastName(),
                films.countByActors_Id(actor.getId()));
    }

    private static Dtos.FilmCredit credit(Film film, String category) {
        return new Dtos.FilmCredit(film.getTitle(), film.getReleaseYear(),
                category, film.getRating(), film.getRentalRate());
    }
}
