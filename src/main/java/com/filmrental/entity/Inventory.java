
package com.filmrental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id")
    private Integer inventoryId;

    @Column(name = "film_id", nullable = false)
    private Integer filmId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "last_update", insertable = false, updatable = false)
    private LocalDateTime lastUpdate;

    public Inventory() {
    }

    public Integer getInventoryId() {
        return inventoryId;
    }

    public Integer getFilmId() {
        return filmId;
    }

    public Store getStore() {
        return store;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }
}
