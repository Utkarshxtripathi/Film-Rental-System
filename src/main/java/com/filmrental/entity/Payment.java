package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Owner: Ranjan — maps payment history. */
@Entity
@Table(name = "payment")
public class Payment {
    @Id @Column(name = "payment_id") private Integer id;
    private Integer customerId;
    private Integer rentalId;
    private BigDecimal amount;
    private LocalDateTime paymentDate;

    public Integer getId() { return id; }
    public Integer getRentalId() { return rentalId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
}
