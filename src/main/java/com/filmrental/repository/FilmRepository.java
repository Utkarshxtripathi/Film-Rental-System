package com.filmrental.repository;

import com.filmrental.entity.Film;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/** Owner: Utkarsh — searches Sakila films by title, synopsis, or category. */
public interface FilmRepository extends JpaRepository<Film, Integer> {
    Page<Film> findDistinctByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategories_NameContainingIgnoreCase(
            String title, String description, String category, Pageable pageable);

    long countDistinctByCategories_Id(Integer categoryId);
    List<Film> findDistinctByCategories_IdOrderByTitleAsc(Integer categoryId);
}
