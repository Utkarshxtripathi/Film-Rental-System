package com.filmrental.controller;

import java.util.List;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.filmrental.dto.FilmDtos;
import com.filmrental.service.FilmService;

/** Owner: Utkarsh — read-only REST endpoints for the FILM feature. */
@Validated
@RestController
@RequestMapping("/api/films")
public class FilmController {
    private final FilmService service;

    public FilmController(FilmService service) {
        this.service = service;
    }

    @GetMapping
    public FilmDtos.Page<FilmDtos.Film> list(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.list(search, page, size);
    }

    /** Owner: Utkarsh — returns the selected film. */
    @GetMapping("/{id}")
    public FilmDtos.Film get(@PathVariable("id") @Positive Integer id) {
        return service.find(id);
    }

    /** Owner: Utkarsh — returns the selected film cast. */
    @GetMapping("/{id}/actors")
    public List<FilmDtos.FilmActor> actors(@PathVariable("id") @Positive Integer id) {
        return service.actors(id);
    }

    /** Owner: Utkarsh — returns the selected film categories. */
    @GetMapping("/{id}/categories")
    public List<FilmDtos.FilmCategory> categories(@PathVariable("id") @Positive Integer id) {
        return service.categories(id);
    }

    /** Owner: Utkarsh — returns copy availability by location. */
    @GetMapping("/{id}/inventory")
    public List<FilmDtos.StoreAvailability> availability(@PathVariable("id") @Positive Integer id) {
        return service.availability(id);
    }
}
