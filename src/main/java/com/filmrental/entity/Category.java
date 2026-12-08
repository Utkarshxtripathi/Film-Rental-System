package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "category")
public class Category {
    @Id @Column(name = "category_id") private Integer id;
    private String name;
    public Integer getId() { return id; }
    public String getName() { return name; }
}
