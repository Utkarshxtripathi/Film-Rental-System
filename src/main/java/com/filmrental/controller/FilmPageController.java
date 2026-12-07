package com.filmrental.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.filmrental.dto.FilmDtos;
import com.filmrental.service.FilmService;

/** Owner: Utkarsh — renders the film master table and the selected film's connected data. */
@Controller
@Validated
public class FilmPageController {
    private final FilmService service;

    public FilmPageController(FilmService service) {
        this.service = service;
    }

    /** Owner: Utkarsh — renders search results, page controls, and selected film details. */
    @GetMapping("/films")
    public String films(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) @Positive Integer selectedId, Model model) {
        FilmDtos.Page<FilmDtos.Film> results = service.list(search, page, size);
        int pages = (int) ((results.total() + size - 1) / size);
        model.addAttribute("results", results);
        model.addAttribute("search", search);
        model.addAttribute("size", size);
        model.addAttribute("pageNumber", page + 1);
        model.addAttribute("totalPages", pages);
        model.addAttribute("previousPage", Math.max(0, page - 1));
        model.addAttribute("nextPage", Math.min(page + 1, Math.max(0, pages - 1)));
        model.addAttribute("firstResult", results.total() == 0 ? 0 : page * size + 1);
        model.addAttribute("lastResult", Math.min((long) (page + 1) * size, results.total()));

        if (selectedId != null) {
            model.addAttribute("selectedFilm", service.find(selectedId));
            model.addAttribute("actors", service.actors(selectedId));
            model.addAttribute("categories", service.categories(selectedId));
            model.addAttribute("availability", service.availability(selectedId));
        }
        return "films";
    }
}
