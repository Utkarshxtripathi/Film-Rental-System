package com.filmrental.controller;

import java.util.List;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    @GetMapping("/{recordKey}")
    public FilmDtos.Film get(@PathVariable String recordKey) {
        return service.find(recordKey);
    }

    /** Owner: Utkarsh — returns the selected film cast. */
    @GetMapping("/{recordKey}/actors")
    public List<FilmDtos.FilmActor> actors(@PathVariable String recordKey) {
        return service.actors(recordKey);
    }

    /** Owner: Utkarsh — returns the selected film categories. */
    @GetMapping("/{recordKey}/categories")
    public List<FilmDtos.FilmCategory> categories(@PathVariable String recordKey) {
        return service.categories(recordKey);
    }

    /** Owner: Utkarsh — returns copy availability by location. */
    @GetMapping("/{recordKey}/inventory")
    public List<FilmDtos.StoreAvailability> availability(@PathVariable String recordKey) {
        return service.availability(recordKey);
    }
}
