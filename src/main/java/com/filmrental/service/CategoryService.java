
package com.filmrental.service;

import com.filmrental.dto.CategoryFilmResponseDTO;
import com.filmrental.dto.CategoryResponseDTO;
import com.filmrental.entity.Category;
import com.filmrental.entity.FilmCategory;
import com.filmrental.repository.CategoryRepository;
import com.filmrental.repository.FilmCategoryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final FilmCategoryRepository filmCategoryRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            FilmCategoryRepository filmCategoryRepository) {

        this.categoryRepository = categoryRepository;
        this.filmCategoryRepository = filmCategoryRepository;
    }

    // Retrieve all categories for the Thymeleaf page
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Retrieve one category
    @Transactional(readOnly = true)
    public Category getCategoryById(Short categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));
    }

    // Retrieve films belonging to a category for the Thymeleaf page
    @Transactional(readOnly = true)
    public List<FilmCategory> getRelatedFilms(Short categoryId) {

        getCategoryById(categoryId);

        return filmCategoryRepository
                .findByCategory_CategoryId(categoryId);
    }

    // Retrieve categories with search and pagination for the API
    @Transactional(readOnly = true)
    public Page<CategoryResponseDTO> list(
            String search, int page, int size) {

        if (page < 0 || page > 1000000) {
            throw new IllegalArgumentException("Invalid page number");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        String keyword = search == null ? "" : search.trim();

        Pageable pageable = PageRequest.of(page, size);

        Page<Category> categories = keyword.isEmpty()
                ? categoryRepository.findAll(pageable)
                : categoryRepository.findByNameContainingIgnoreCase(
                keyword, pageable);

        return categories.map(category ->
                new CategoryResponseDTO(
                        category.getCategoryId(),
                        category.getName(),
                        filmCategoryRepository.countByCategory_CategoryId(
                                category.getCategoryId())
                ));
    }

    // Retrieve one category as an API DTO
    @Transactional(readOnly = true)
    public CategoryResponseDTO find(Short categoryId) {

        Category category = getCategoryById(categoryId);

        return new CategoryResponseDTO(
                category.getCategoryId(),
                category.getName(),
                filmCategoryRepository.countByCategory_CategoryId(categoryId)
        );
    }

    // Retrieve category films as API DTOs
    @Transactional(readOnly = true)
    public List<CategoryFilmResponseDTO> films(Short categoryId) {

        getCategoryById(categoryId);

        return filmCategoryRepository
                .findByCategory_CategoryId(categoryId)
                .stream()
                .map(filmCategory -> {
                    var film = filmCategory.getFilm();

                    return new CategoryFilmResponseDTO(
                            film.getFilmId(),
                            film.getTitle(),
                            film.getReleaseYear(),
                            film.getRating(),
                            film.getRentalRate()
                    );
                })
                .toList();
    }

    // Add a new category
    @Transactional
    public Category addCategory(String name) {

        String categoryName = validateName(name);

        if (categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new IllegalArgumentException(
                    "This category already exists");
        }

        Category category = new Category();
        category.setName(categoryName);

        return categoryRepository.save(category);
    }

    // Update an existing category
    @Transactional
    public Category updateCategory(Short categoryId, String name) {

        String categoryName = validateName(name);

        Category category = getCategoryById(categoryId);

        if (!category.getName().equalsIgnoreCase(categoryName)
                && categoryRepository.existsByNameIgnoreCase(categoryName)) {

            throw new IllegalArgumentException(
                    "This category already exists");
        }

        category.setName(categoryName);

        return categoryRepository.save(category);
    }

    // Validate category name
    private String validateName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty");
        }

        String categoryName = name.trim();

        if (categoryName.length() > 25) {
            throw new IllegalArgumentException(
                    "Category name cannot exceed 25 characters");
        }

        return categoryName;
    }
}
