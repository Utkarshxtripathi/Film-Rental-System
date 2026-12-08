package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "language")
public class Language {
    @Id @Column(name = "language_id") private Integer id;
    private String name;
    public String getName() { return name; }
}
