package com.filmrental.repository;

import com.filmrental.entity.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Ranjan — reads a customer's payment history. */
public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    @EntityGraph(attributePaths = "rental.inventory.film")
    List<Payment> findByCustomerIdOrderByPaymentDateDescIdDesc(Integer customerId);
    boolean existsByCustomerId(Integer customerId);
}
