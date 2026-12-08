package com.filmrental.repository;

import com.filmrental.entity.Rental;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Utkarsh — finds currently checked-out copies. */
public interface RentalRepository extends JpaRepository<Rental, Integer> {
    List<Rental> findByInventory_IdInAndReturnDateIsNull(Collection<Integer> inventoryIds);
}
