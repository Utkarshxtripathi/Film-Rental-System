package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Owner: Vishwanath — maps store managers. */
@Entity
@Table(name = "staff")
public class Staff {
    @Id @Column(name = "staff_id") private Integer id;
    private String firstName;
    private String lastName;

    public String getName() { return firstName + " " + lastName; }
}
