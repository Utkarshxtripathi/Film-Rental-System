package com.filmrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Owner: Ranjan — maps payment history. */
@Entity
@Table(name = "payment")
public class Payment {
    @Id @Column(name = "payment_id") private Integer id;
    private Integer customerId;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "rental_id") private Rental rental;
    private BigDecimal amount;
    private LocalDateTime paymentDate;

    public Rental getRental() { return rental; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
}
