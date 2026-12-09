package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "country")
public class Country {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "country_id") private Integer id;
    @Column(name = "country") private String name;

    protected Country() {}
    public Country(String name) { this.name = name; }

    public Integer getId() { return id; }
    public String getName() { return name; }
}
