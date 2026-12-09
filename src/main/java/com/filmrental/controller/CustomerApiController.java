package com.filmrental.controller;

import com.filmrental.dto.CustomerDtos.*;
import com.filmrental.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerApiController {

    private final CustomerService customerService;

    public CustomerApiController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // 1. Get all customers (with optional ?search=...&page=0&size=10)
    @GetMapping
    public ResponseEntity<CustomerPageResponse> getAllCustomers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(customerService.getAllCustomers(search, page, size));
    }

    // 2. Get single customer profile by record key
    @GetMapping("/{recordKey}")
    public ResponseEntity<CustomerSummary> getCustomer(@PathVariable String recordKey) {
        return ResponseEntity.ok(customerService.getCustomer(recordKey));
    }

    // 3. Get full customer workspace details (profile + rentals + payments)
    @GetMapping("/{recordKey}/details")
    public ResponseEntity<CustomerDetailResponse> getCustomerDetails(@PathVariable String recordKey) {
        return ResponseEntity.ok(customerService.getCustomerDetails(recordKey));
    }

    // 4. Get customer rental history
    @GetMapping("/{recordKey}/rentals")
    public ResponseEntity<List<RentalHistoryItem>> getCustomerRentals(@PathVariable String recordKey) {
        return ResponseEntity.ok(customerService.getCustomerRentals(recordKey));
    }

    // 5. Get customer payment history
    @GetMapping("/{recordKey}/payments")
    public ResponseEntity<List<PaymentHistoryItem>> getCustomerPayments(@PathVariable String recordKey) {
        return ResponseEntity.ok(customerService.getCustomerPayments(recordKey));
    }

    // 6. Create a new customer
    @PostMapping
    public ResponseEntity<CustomerSummary> createCustomer(@RequestBody CustomerRequest request) {
        CustomerSummary created = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // 7. Update an existing customer
    @PutMapping("/{recordKey}")
    public ResponseEntity<CustomerSummary> updateCustomer(
            @PathVariable String recordKey,
            @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(recordKey, request));
    }

    // 8. Archive / deactivate customer (sets active = false)
    @PatchMapping("/{recordKey}/archive")
    public ResponseEntity<CustomerSummary> archiveCustomer(@PathVariable String recordKey) {
        return ResponseEntity.ok(customerService.deactivateCustomer(recordKey));
    }

    // 9. Delete customer (or safely archive if linked to rentals/payments)
    @DeleteMapping("/{recordKey}")
    public ResponseEntity<MessageResponse> deleteCustomer(@PathVariable String recordKey) {
        String message = customerService.deleteOrArchiveCustomer(recordKey);
        return ResponseEntity.ok(new MessageResponse(message));
    }
}