package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "actor")
public class Actor {
    @Id @Column(name = "actor_id") private Integer id;
    @Column(name = "first_name") private String firstName;
    @Column(name = "last_name") private String lastName;
    public Integer getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
}
