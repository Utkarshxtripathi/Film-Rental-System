// Owner: Vishwanath — exposes the STORE master-table API.
package com.filmrental.controller;

import java.util.List; // Owner: Vishwanath — returns store-related lists.
import jakarta.validation.constraints.Max; // Owner: Vishwanath — caps page size for store search.
import jakarta.validation.constraints.Min; // Owner: Vishwanath — rejects invalid store page values.
import org.springframework.validation.annotation.Validated; // Owner: Vishwanath — enables API parameter validation.
import org.springframework.web.bind.annotation.GetMapping; // Owner: Vishwanath — maps read-only store GET routes.
import org.springframework.web.bind.annotation.PathVariable; // Owner: Vishwanath — binds store record keys from routes.
import org.springframework.web.bind.annotation.RequestMapping; // Owner: Vishwanath — groups routes under /api/stores.
import org.springframework.web.bind.annotation.RequestParam; // Owner: Vishwanath — binds store search and paging.
import org.springframework.web.bind.annotation.RestController; // Owner: Vishwanath — returns store API JSON.
import com.filmrental.dto.Dtos; // Owner: Vishwanath — uses store API response records.
import com.filmrental.service.StoreService; // Owner: Vishwanath — runs store feature logic.

/** Owner: Vishwanath — handles requests for the STORE master table. */
@Validated
@RestController
@RequestMapping("/api/stores")
public class StoreController {
    private final StoreService service;

    /** Owner: Vishwanath — injects the store feature service. */
    public StoreController(StoreService service) { this.service = service; }
    /** Owner: Vishwanath — returns a searchable, paginated store list. */
    @GetMapping public Dtos.Page<Dtos.Store> list(@RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page, @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) { return service.list(search, page, size); }
    /** Owner: Vishwanath — returns one store. */
    @GetMapping("/{recordKey}") public Dtos.Store get(@PathVariable String recordKey) { return service.find(recordKey); }
    /** Owner: Vishwanath — returns manager, address, and store totals. */
    @GetMapping("/{recordKey}/summary") public Dtos.Store summary(@PathVariable String recordKey) { return service.summary(recordKey); }
    /** Owner: Vishwanath — returns inventory totals for one store. */
    @GetMapping("/{recordKey}/inventory") public List<Dtos.StoreInventory> inventory(@PathVariable String recordKey) { return service.inventory(recordKey); }
    /** Owner: Vishwanath — returns customers assigned to one store. */
    @GetMapping("/{recordKey}/customers") public List<Dtos.StoreCustomer> customers(@PathVariable String recordKey) { return service.customers(recordKey); }
    /** Owner: Vishwanath — returns recent rentals for one store. */
    @GetMapping("/{recordKey}/rentals") public List<Dtos.StoreRental> rentals(@PathVariable String recordKey) { return service.rentals(recordKey); }
}
