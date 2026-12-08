package com.filmrental.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.filmrental.dto.Dtos;
import com.filmrental.repository.ActorRepository;

@Service
public class ActorService {
    private final ActorRepository repository;
    private final DemoFallback fallback;

    public ActorService(ActorRepository repository, DemoFallback fallback) { this.repository = repository; this.fallback = fallback; }

    public Dtos.Page<Dtos.Actor> list(String search, int page, int size) {
        String like = "%" + (search == null ? "" : search.trim()) + "%";
        return fallback.read(() -> new Dtos.Page<>(repository.search(like, size, page * size).stream().map(ActorService::actor).toList(), page, size, repository.countSearch(like)), () -> Rows.page(samples().stream().filter(a -> Rows.matches(search, a.firstName(), a.lastName())).toList(), page, size));
    }

    public Dtos.Actor find(Integer id) {
        return fallback.read(() -> actorOrMissing(repository.find(id), id), () -> samples().stream().filter(a -> a.id().equals(id)).findFirst().orElseThrow(() -> missing(id)));
    }

    public List<Dtos.FilmCredit> films(Integer id) {
        find(id);
        return fallback.read(() -> repository.films(id).stream().map(r -> new Dtos.FilmCredit(Rows.integer(r, 0), Rows.text(r, 1), Rows.integer(r, 2), Rows.text(r, 3), Rows.text(r, 4), Rows.decimal(r, 5))).toList(), () -> List.of(new Dtos.FilmCredit(1, "The Matrix", 1999, "Sci-Fi", "R", new java.math.BigDecimal("4.99")), new Dtos.FilmCredit(2, "Inception", 2010, "Sci-Fi", "PG-13", new java.math.BigDecimal("3.99"))));
    }

    private static Dtos.Actor actor(Object[] r) { return new Dtos.Actor(Rows.integer(r, 0), Rows.text(r, 1), Rows.text(r, 2), Rows.number(r, 3)); }

    private Dtos.Actor actorOrMissing(Object[] r, Integer id) { return r == null ? throwMissing(id) : actor(r); }

    private Dtos.Actor throwMissing(Integer id) { throw missing(id); }

    private ResponseStatusException missing(Integer id) { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Actor " + id + " not found"); }

    private List<Dtos.Actor> samples() { return List.of(new Dtos.Actor(1, "Keanu", "Reeves", 2), new Dtos.Actor(2, "Joseph", "Gordon-Levitt", 1), new Dtos.Actor(3, "Elliot", "Page", 1)); }
}
