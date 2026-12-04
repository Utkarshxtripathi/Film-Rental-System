
package com.filmrental.controller;

import com.filmrental.entity.Category;
import com.filmrental.service.CategoryService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Display category management page
    @GetMapping({"/categories", "/workspace/categories"})
    public String showCategories(Model model) {

        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );

        model.addAttribute("selectedCategoryId", null);
        model.addAttribute("relatedFilms", null);

        return "category";
    }

    // Display films belonging to a selected category
    @GetMapping({
            "/categories/{id}",
            "/workspace/categories/{id}"
    })
    public String showCategoryDetails(
            @PathVariable Short id,
            Model model) {

        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );

        try {
            model.addAttribute("relatedFilms",
                    categoryService.getRelatedFilms(id));

            model.addAttribute("selectedCategoryId", id);

        } catch (IllegalArgumentException exception) {

            model.addAttribute("relatedFilms", null);
            model.addAttribute("selectedCategoryId", null);
            model.addAttribute("errorMessage", exception.getMessage());
        }

        return "category";
    }

    // Add a category
    @PostMapping("/categories/add")
    public String addCategory(
            @RequestParam String name,
            RedirectAttributes redirectAttributes) {

        try {
            Category category = categoryService.addCategory(name);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Category added successfully!"
            );

            return "redirect:/categories/" + category.getCategoryId();

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/categories";
        }
    }

    // Edit a category
    @PostMapping("/categories/edit")
    public String editCategory(
            @RequestParam Short categoryId,
            @RequestParam String name,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.updateCategory(categoryId, name);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Category updated successfully!"
            );

            return "redirect:/categories/" + categoryId;

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/categories";
        }
    }
}
