package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "country")
public class Country {
    @Id @Column(name = "country_id") private Integer id;
    @Column(name = "country") private String name;
    public String getName() { return name; }
}
