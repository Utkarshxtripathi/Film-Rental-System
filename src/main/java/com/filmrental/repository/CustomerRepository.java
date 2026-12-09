package com.filmrental.repository;

import com.filmrental.entity.Customer;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Owner: Ranjan — searches customer profiles. */
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    @EntityGraph(attributePaths = "address.city.country")
    Page<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrAddress_City_CityContainingIgnoreCase(
            String firstName, String lastName, String email, String city, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Customer> findByCustomerId(Integer customerId);

    /** Owner: Vishwanath — reads customers assigned to one store. */
    List<Customer> findByStoreIdOrderByLastNameAscFirstNameAsc(Integer storeId);
    long countByStoreId(Integer storeId);
}
