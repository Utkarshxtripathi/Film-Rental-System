package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "address")
public class Address {
    @Id @Column(name = "address_id") private Integer id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "city_id") private City city;
    public City getCity() { return city; }
}
