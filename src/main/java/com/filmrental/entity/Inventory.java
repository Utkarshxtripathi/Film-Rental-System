package com.filmrental.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory")
public class Inventory {
    @Id @jakarta.persistence.Column(name = "inventory_id") private Integer id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "film_id") private Film film;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "store_id") private Store store;
    public Integer getId() { return id; }
    public Film getFilm() { return film; }
    public Store getStore() { return store; }
}
