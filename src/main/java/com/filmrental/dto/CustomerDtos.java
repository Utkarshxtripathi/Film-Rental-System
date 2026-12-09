package com.filmrental.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CustomerDtos {

    public record CustomerRequest(
            String firstName,
            String lastName,
            String email,
            Boolean active,
            String storeKey,
            String address,
            String city,
            String country
    ) {}

    public record CustomerSummary(
            String recordKey,
            String storeKey,
            String storeName,
            String firstName,
            String lastName,
            String email,
            String address,
            String city,
            String country,
            Boolean active,
            LocalDateTime createDate
    ) {}

    public record RentalHistoryItem(
            String filmTitle,
            LocalDateTime rentalDate,
            LocalDateTime returnDate
    ) {}

    public record PaymentHistoryItem(
            String filmTitle,
            BigDecimal amount,
            LocalDateTime paymentDate
    ) {}

    public record CustomerDetailResponse(
            CustomerSummary profile,
            List<RentalHistoryItem> rentals,
            List<PaymentHistoryItem> payments
    ) {}

    public record CustomerPageResponse(
            List<CustomerSummary> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {}

    public record MessageResponse(
            String message
    ) {}

    public record ErrorResponse(
            String timestamp,
            int status,
            String error,
            String message
    ) {}
}
