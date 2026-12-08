// Owner: Vishwanath — maps the Sakila STORE record and its address.
package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "store")
public class Store {
    @Id @Column(name = "store_id") private Integer id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "address_id") private Address address;
    public Address getAddress() { return address; }
}
