// Owner: Vishwanath — maps the existing Sakila STORE master table.
package com.filmrental.entity;

import jakarta.persistence.Column; // Owner: Vishwanath — maps the existing store_id column.
import jakarta.persistence.Entity; // Owner: Vishwanath — marks STORE as a JPA entity.
import jakarta.persistence.Id; // Owner: Vishwanath — identifies the existing store primary key.
import jakarta.persistence.Table; // Owner: Vishwanath — maps the existing store table.

/** Owner: Vishwanath — identifies a Sakila store without changing the schema. */
@Entity
@Table(name = "store")
public class Store {
    @Id @Column(name = "store_id") private Integer id;
}
