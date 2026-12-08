
package com.filmrental.controller;

import com.filmrental.dto.CategoryFilmResponseDTO;
import com.filmrental.dto.CategoryResponseDTO;
import com.filmrental.service.CategoryService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryApiController {

    private final CategoryService categoryService;

    public CategoryApiController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // GET /api/categories
    // GET /api/categories?search=action&page=0&size=10
    @GetMapping
    public Page<CategoryResponseDTO> list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return categoryService.list(search, page, size);
    }

    // GET /api/categories/1
    @GetMapping("/{id}")
    public CategoryResponseDTO get(@PathVariable Short id) {

        return categoryService.find(id);
    }

    // GET /api/categories/1/films
    @GetMapping("/{id}/films")
    public List<CategoryFilmResponseDTO> films(@PathVariable Short id) {

        return categoryService.films(id);
    }
}
