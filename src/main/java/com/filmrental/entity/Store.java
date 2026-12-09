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
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "manager_staff_id") private Staff manager;

    public Integer getId() { return id; }
    public Address getAddress() { return address; }
    public Staff getManager() { return manager; }
}
