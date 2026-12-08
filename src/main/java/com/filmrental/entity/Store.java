package com.filmrental.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "store")
public class Store {
    @Id @jakarta.persistence.Column(name = "store_id") private Integer id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "address_id") private Address address;
    public Address getAddress() { return address; }
}
