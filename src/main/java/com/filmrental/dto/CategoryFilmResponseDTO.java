package com.filmrental.dto;

import java.math.BigDecimal;

public class CategoryFilmResponseDTO {

    private Integer id;
    private String title;
    private Integer year;
    private String rating;
    private BigDecimal rentalRate;

    public CategoryFilmResponseDTO() {
    }

    public CategoryFilmResponseDTO(
            Integer id,
            String title,
            Integer year,
            String rating,
            BigDecimal rentalRate) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.rating = rating;
        this.rentalRate = rentalRate;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public BigDecimal getRentalRate() {
        return rentalRate;
    }

    public void setRentalRate(BigDecimal rentalRate) {
        this.rentalRate = rentalRate;
    }
}