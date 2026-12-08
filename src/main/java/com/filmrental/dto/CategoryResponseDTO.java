package com.filmrental.dto;

public class CategoryResponseDTO {

    private Short id;
    private String name;
    private long filmCount;

    public CategoryResponseDTO() {
    }

    public CategoryResponseDTO(Short id, String name, long filmCount) {
        this.id = id;
        this.name = name;
        this.filmCount = filmCount;
    }

    public Short getId() {
        return id;
    }

    public void setId(Short id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getFilmCount() {
        return filmCount;
    }

    public void setFilmCount(long filmCount) {
        this.filmCount = filmCount;
    }
}