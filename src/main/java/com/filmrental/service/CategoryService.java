package com.filmrental.service;

import com.filmrental.dto.Dtos;
import com.filmrental.entity.Category;
import com.filmrental.entity.Film;
import com.filmrental.repository.CategoryRepository;
import com.filmrental.repository.FilmRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Owner: Ganesh — provides paged categories and their related films. */
@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categories;
    private final FilmRepository films;

    public CategoryService(CategoryRepository categories, FilmRepository films) {
        this.categories = categories;
        this.films = films;
    }

    public Dtos.Page<Dtos.Category> list(String search, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page must be nonnegative and size must be between 1 and 100");
        }
        String term = search == null ? "" : search.trim();
        var request = PageRequest.of(page, size, Sort.by("id"));
        var result = categories.findByNameContainingIgnoreCase(term, request);
        return new Dtos.Page<>(result.map(this::summary).getContent(), page, size, result.getTotalElements());
    }

    public Dtos.Category find(String name) {
        return summary(category(name));
    }

    public List<Dtos.CategoryFilm> films(String name) {
        return films.findDistinctByCategories_IdOrderByTitleAsc(category(name).getId()).stream()
                .map(CategoryService::film).toList();
    }

    @Transactional
    public Dtos.Category create(String name) {
        String valid = validate(name);
        if (categories.existsByNameIgnoreCase(valid)) throw conflict();
        return summary(categories.save(new Category(valid)));
    }

    @Transactional
    public Dtos.Category rename(String oldName, String newName) {
        Category category = category(oldName);
        String valid = validate(newName);
        if (!category.getName().equalsIgnoreCase(valid) && categories.existsByNameIgnoreCase(valid)) throw conflict();
        category.setName(valid);
        return summary(category);
    }

    private Category category(String name) {
        return categories.findByNameIgnoreCase(name.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private Dtos.Category summary(Category category) {
        return new Dtos.Category(category.getName(), films.countDistinctByCategories_Id(category.getId()));
    }

    private static Dtos.CategoryFilm film(Film film) {
        return new Dtos.CategoryFilm(film.getTitle(), film.getReleaseYear(), film.getRating(), film.getRentalRate());
    }

    private static String validate(String name) {
        if (name == null || name.isBlank() || name.trim().length() > 25) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category name must contain 1 to 25 characters");
        }
        return name.trim();
    }

    private static ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
    }
}
