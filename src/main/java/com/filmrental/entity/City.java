package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "city")
public class City {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "city_id") private Integer id;
    private String city;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "country_id") private Country country;

    protected City() {}
    public City(String city, Country country) {
        this.city = city;
        this.country = country;
    }

    public String getCity() { return city; }
    public Country getCountry() { return country; }
}
