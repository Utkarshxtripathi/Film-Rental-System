package com.filmrental.repository;

import com.filmrental.entity.Rental;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Utkarsh — finds currently checked-out copies. */
public interface RentalRepository extends JpaRepository<Rental, Integer> {
    List<Rental> findByInventory_IdInAndReturnDateIsNull(Collection<Integer> inventoryIds);

    /** Owner: Vishwanath — reads rentals by inventory store. */
    List<Rental> findByInventory_Store_IdAndReturnDateIsNull(Integer storeId);
    long countByInventory_Store_Id(Integer storeId);
    @EntityGraph(attributePaths = {"inventory.film", "customer"})
    List<Rental> findTop20ByInventory_Store_IdOrderByRentalDateDescIdDesc(Integer storeId);

    /** Owner: Ranjan — reads a customer's rental history. */
    @EntityGraph(attributePaths = "inventory.film")
    List<Rental> findByCustomer_CustomerIdOrderByRentalDateDescIdDesc(Integer customerId);
    boolean existsByCustomer_CustomerId(Integer customerId);
}
