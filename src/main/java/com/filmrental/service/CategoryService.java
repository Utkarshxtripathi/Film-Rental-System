
package com.filmrental.service;

import com.filmrental.entity.Category;
import com.filmrental.entity.FilmCategory;
import com.filmrental.repository.CategoryRepository;
import com.filmrental.repository.FilmCategoryRepository;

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

    // Retrieve all categories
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

    // Retrieve films belonging to a category
    @Transactional(readOnly = true)
    public List<FilmCategory> getRelatedFilms(Short categoryId) {

        getCategoryById(categoryId);

        return filmCategoryRepository
                .findByCategory_CategoryId(categoryId);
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
