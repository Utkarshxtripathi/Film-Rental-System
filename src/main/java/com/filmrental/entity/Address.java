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
import org.hibernate.annotations.ColumnTransformer;

@Entity
@Table(name = "address")
public class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "address_id") private Integer id;
    private String address;
    private String district = "General";
    private String phone = "0000000000";
    @ColumnTransformer(read = "ST_AsText(location)", write = "ST_GeomFromText(?, 0)")
    private String location = "POINT(0 0)";
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "city_id") private City city;

    protected Address() {}
    public Address(String address, City city) {
        this.address = address;
        this.city = city;
    }

    public String getAddress() { return address; }
    public City getCity() { return city; }
}
