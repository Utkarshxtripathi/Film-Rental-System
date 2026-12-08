package com.filmrental.repository;

import com.filmrental.entity.FilmCategory;
import com.filmrental.entity.FilmCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FilmCategoryRepository
        extends JpaRepository<FilmCategory, FilmCategoryId> {

    List<FilmCategory> findByCategory_CategoryId(Short categoryId);

    long countByCategory_CategoryId(Short categoryId);
}