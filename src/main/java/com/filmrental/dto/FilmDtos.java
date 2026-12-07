package com.filmrental.dto;

import java.math.BigDecimal;
import java.util.List;

/** Owner: Utkarsh — response types for the film workspace and read-only API. */
public final class FilmDtos {
    private FilmDtos() {}

    public record Page<T>(List<T> content, int page, int size, long total) {}
    public record Film(Integer id, String title, Integer year, String categories, String rating,
                       BigDecimal rentalRate, String description, String language, Integer length) {}
    public record FilmActor(Integer id, String firstName, String lastName) {}
    public record FilmCategory(Integer id, String name) {}
    public record StoreAvailability(String city, String country, long totalCopies,
                                    long availableCopies, long checkedOutCopies) {}
}
