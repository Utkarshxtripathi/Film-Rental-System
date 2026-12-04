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
import com.filmrental.dto.Dtos;
import com.filmrental.service.FilmService;

@Validated
@RestController
@RequestMapping("/api/films")
public class FilmController {
    private final FilmService service;

    public FilmController(FilmService service) {
        this.service = service;
    }

    @GetMapping
    public Dtos.Page<Dtos.Film> list(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.list(search, page, size);
    }

    @GetMapping("/{id}")
    public Dtos.Film get(@PathVariable("id") @Positive Integer id) {
        return service.find(id);
    }

    @GetMapping("/{id}/actors")
    public List<Dtos.FilmActor> actors(@PathVariable("id") @Positive Integer id) {
        return service.actors(id);
    }

    @GetMapping("/{id}/categories")
    public List<Dtos.FilmCategory> categories(@PathVariable("id") @Positive Integer id) {
        return service.categories(id);
    }

    @GetMapping("/{id}/inventory")
    public List<Dtos.InventoryCopy> inventory(@PathVariable("id") @Positive Integer id) {
        return service.inventory(id);
    }
}
