package com.filmrental.repository;

import com.filmrental.entity.Country;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Ranjan — locates countries by name. */
public interface CountryRepository extends JpaRepository<Country, Integer> {
    Optional<Country> findFirstByNameIgnoreCaseOrderByIdAsc(String name);
}
