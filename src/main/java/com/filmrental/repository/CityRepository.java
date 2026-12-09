package com.filmrental.repository;

import com.filmrental.entity.City;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Ranjan — locates cities within a country. */
public interface CityRepository extends JpaRepository<City, Integer> {
    Optional<City> findFirstByCityIgnoreCaseAndCountry_IdOrderByIdAsc(String city, Integer countryId);
}
