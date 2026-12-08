package com.filmrental.controller;

import com.filmrental.dto.Dtos;
import com.filmrental.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Owner: Ganesh — exposes category search and linked-film API routes. */
@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryApiController {
    private final CategoryService service;

    public CategoryApiController(CategoryService service) { this.service = service; }

    @GetMapping
    public Dtos.Page<Dtos.Category> list(@RequestParam(defaultValue = "") String search,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        return service.list(search, page, size);
    }

    @GetMapping("/{name}")
    public Dtos.Category get(@PathVariable String name) { return service.find(name); }

    @GetMapping("/{name}/films")
    public List<Dtos.CategoryFilm> films(@PathVariable String name) { return service.films(name); }

    @PostMapping
    public Dtos.Category create(@RequestBody @Valid CategoryRequest request) { return service.create(request.name()); }

    @PutMapping("/{name}")
    public Dtos.Category rename(@PathVariable String name, @RequestBody @Valid CategoryRequest request) {
        return service.rename(name, request.name());
    }

    public record CategoryRequest(@NotBlank @Size(max = 25) String name) {}
}
