package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "rental")
public class Rental {
    @Id @Column(name = "rental_id") private Integer id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "inventory_id") private Inventory inventory;
    @Column(name = "return_date") private LocalDateTime returnDate;
    public Inventory getInventory() { return inventory; }
}
