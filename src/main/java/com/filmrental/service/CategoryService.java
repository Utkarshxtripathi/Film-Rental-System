package com.filmrental.service;

import com.filmrental.dto.Dtos;
import com.filmrental.entity.Category;
import com.filmrental.entity.Film;
import com.filmrental.repository.CategoryRepository;
import com.filmrental.repository.FilmRepository;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Owner: Ganesh — provides paged category records and their related films. */
@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final FilmRepository films;
    private final DemoFallback fallback;

    public CategoryService(CategoryRepository categories, FilmRepository films, DemoFallback fallback) {
        this.categories = categories;
        this.films = films;
        this.fallback = fallback;
    }

    public Dtos.Page<Dtos.Category> list(String search, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page must be nonnegative and size must be between 1 and 100");
        }
        String term = search == null ? "" : search.trim();
        PageRequest request = PageRequest.of(page, size);
        return fallback.read(() -> {
            Page<Category> found = term.isEmpty() ? categories.findAll(request) : categories.findByNameContainingIgnoreCase(term, request);
            return new Dtos.Page<>(found.getContent().stream().map(this::summary).toList(), page, size, found.getTotalElements());
        }, () -> Rows.page(samples().stream().filter(category -> Rows.matches(term, category.name())).toList(), page, size));
    }

    public Dtos.Category find(String name) {
        return fallback.read(() -> summary(category(name)), () -> samples().stream()
                .filter(category -> category.name().equalsIgnoreCase(name.trim())).findFirst().orElseThrow(this::missing));
    }

    public List<Dtos.CategoryFilm> films(String name) {
        return fallback.read(() -> {
            Category category = category(name);
            return films.findDistinctByCategories_IdOrderByTitleAsc(category.getId()).stream().map(CategoryService::film).toList();
        }, () -> demoFilms(name));
    }

    @Transactional
    public Dtos.Category create(String name) {
        String valid = validate(name);
        if (categories.existsByNameIgnoreCase(valid)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        return summary(categories.save(new Category(valid)));
    }

    @Transactional
    public Dtos.Category rename(String oldName, String newName) {
        Category category = category(oldName);
        String valid = validate(newName);
        if (!category.getName().equalsIgnoreCase(valid) && categories.existsByNameIgnoreCase(valid)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }
        category.setName(valid);
        return summary(categories.save(category));
    }

    private Category category(String name) {
        return categories.findByNameIgnoreCase(name.trim())
                .orElseThrow(this::missing);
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

    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"); }

    private List<Dtos.Category> samples() {
        return List.of(new Dtos.Category("Action", 2), new Dtos.Category("Comedy", 1), new Dtos.Category("Sci-Fi", 2));
    }

    private List<Dtos.CategoryFilm> demoFilms(String name) {
        List<Dtos.CategoryFilm> examples = switch (name.trim().toLowerCase()) {
            case "action" -> List.of(new Dtos.CategoryFilm("The Matrix", 1999, "R", new BigDecimal("4.99")),
                    new Dtos.CategoryFilm("Speed", 1994, "R", new BigDecimal("3.99")));
            case "comedy" -> List.of(new Dtos.CategoryFilm("Mrs. Doubtfire", 1993, "PG-13", new BigDecimal("2.99")));
            case "sci-fi" -> List.of(new Dtos.CategoryFilm("The Matrix", 1999, "R", new BigDecimal("4.99")),
                    new Dtos.CategoryFilm("Inception", 2010, "PG-13", new BigDecimal("3.99")));
            default -> throw missing();
        };
        return examples;
    }
}
