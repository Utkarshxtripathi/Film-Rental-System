package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(name = "film")
public class Film {
    @Id @Column(name = "film_id") private Integer id;
    private String title;
    private String description;
    @Column(name = "release_year") private Integer releaseYear;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "language_id") private Language language;
    @Column(name = "rental_rate") private BigDecimal rentalRate;
    private String rating;
    private Integer length;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "film_category", joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"))
    private Set<Category> categories;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "film_actor", joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "actor_id"))
    private Set<Actor> actors;

    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Integer getReleaseYear() { return releaseYear; }
    public Language getLanguage() { return language; }
    public BigDecimal getRentalRate() { return rentalRate; }
    public String getRating() { return rating; }
    public Integer getLength() { return length; }
    public Set<Category> getCategories() { return categories; }
    public Set<Actor> getActors() { return actors; }
}
