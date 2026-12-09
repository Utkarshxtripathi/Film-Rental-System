package com.filmrental.repository;

import com.filmrental.entity.Inventory;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Utkarsh — finds film copies and their store locations. */
public interface InventoryRepository extends JpaRepository<Inventory, Integer> {
    List<Inventory> findByFilm_Id(Integer filmId);

    /** Owner: Vishwanath — reads stock at one store. */
    @EntityGraph(attributePaths = "film")
    List<Inventory> findByStore_Id(Integer storeId);
    long countByStore_Id(Integer storeId);
}
