// Owner: Vishwanath — implements the STORE master-table feature.
package com.filmrental.service;

import java.util.List; // Owner: Vishwanath — filters and returns store-related records.

import org.springframework.http.HttpStatus; // Owner: Vishwanath — identifies missing store records.
import org.springframework.stereotype.Service; // Owner: Vishwanath — registers store business logic.
import org.springframework.web.server.ResponseStatusException; // Owner: Vishwanath — returns clear store 404 responses.
import com.filmrental.dto.Dtos; // Owner: Vishwanath — returns store feature response records.
import com.filmrental.repository.StoreRepository; // Owner: Vishwanath — reads Sakila store relationships.

/**
 * Owner: Vishwanath
 * Coordinates STORE search, summary, inventory, customer, and rental reads.
 */
@Service
public class StoreService {
    private final StoreRepository repository;
    private final DemoFallback fallback;

    /**
     * Owner: Vishwanath — connects store queries to sample fallback behavior.
     */
    public StoreService(StoreRepository repository, DemoFallback fallback) {
        this.repository = repository;
        this.fallback = fallback;
    }

    /**
     * Owner: Vishwanath — converts one database row into a store response.
     */
    private static Dtos.Store store(Object[] r) {
        return new Dtos.Store(Rows.integer(r, 0), Rows.text(r, 1), Rows.text(r, 2), Rows.text(r, 3), Rows.text(r, 4), Rows.number(r, 5), Rows.number(r, 6), Rows.number(r, 7));
    }

    /**
     * Owner: Vishwanath — returns one searchable page of stores.
     */
    public Dtos.Page<Dtos.Store> list(String search, int page, int size) {
        String like = "%" + (search == null ? "" : search.trim()) + "%";
        return fallback.read(() -> new Dtos.Page<>(repository.search(like, size, page * size).stream().map(StoreService::store).toList(), page, size, repository.countSearch(like)), () -> Rows.page(samples().stream().filter(s -> Rows.matches(search, s.manager(), s.city())).toList(), page, size));
    }

    /**
     * Owner: Vishwanath — returns one store with manager, address, and counts.
     */
    public Dtos.Store find(Integer id) {
        return fallback.read(() -> storeOrMissing(repository.find(id), id), () -> samples().stream().filter(s -> s.id().equals(id)).findFirst().orElseThrow(() -> missing(id)));
    }

    /**
     * Owner: Vishwanath — returns the store summary card.
     */
    public Dtos.Store summary(Integer id) {
        return find(id);
    }

    /**
     * Owner: Vishwanath — returns per-film inventory totals and available copies.
     */
    public List<Dtos.StoreInventory> inventory(Integer id) {
        find(id);
        return fallback.read(() -> repository.inventory(id).stream().map(r -> new Dtos.StoreInventory(Rows.text(r, 0), Rows.number(r, 1), Rows.number(r, 2))).toList(), () -> List.of(new Dtos.StoreInventory("The Matrix", 3, 2), new Dtos.StoreInventory("Inception", 2, 1)));
    }

    /**
     * Owner: Vishwanath — returns customers assigned to a store.
     */
    public List<Dtos.StoreCustomer> customers(Integer id) {
        find(id);
        return fallback.read(() -> repository.customers(id).stream().map(r -> new Dtos.StoreCustomer(Rows.integer(r, 0), Rows.text(r, 1), Rows.text(r, 2), Rows.bool(r[3]))).toList(), () -> List.of(new Dtos.StoreCustomer(1, "Mary Smith", "mary@example.test", true), new Dtos.StoreCustomer(2, "Patricia Johnson", "patricia@example.test", true)));
    }

    /**
     * Owner: Vishwanath — returns recent rentals made at a store.
     */
    public List<Dtos.StoreRental> rentals(Integer id) {
        find(id);
        return fallback.read(() -> repository.rentals(id).stream().map(r -> new Dtos.StoreRental(Rows.integer(r, 0), Rows.text(r, 1), Rows.text(r, 2), Rows.text(r, 3), Rows.text(r, 4))).toList(), () -> List.of(new Dtos.StoreRental(801, "Mary Smith", "The Matrix", "2026-11-29 10:00:00", "2026-12-01 10:00:00")));
    }

    /**
     * Owner: Vishwanath — returns a store row or raises 404.
     */
    private Dtos.Store storeOrMissing(Object[] r, Integer id) {
        return r == null ? throwMissing(id) : store(r);
    }

    /**
     * Owner: Vishwanath — raises a not-found error for a missing store.
     */
    private Dtos.Store throwMissing(Integer id) {
        throw missing(id);
    }

    /**
     * Owner: Vishwanath — creates a clear store not-found response.
     */
    private ResponseStatusException missing(Integer id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Store " + id + " not found");
    }

    /**
     * Owner: Vishwanath — provides offline store examples for the demo.
     */
    private List<Dtos.Store> samples() {
        return List.of(new Dtos.Store(1, "Mike Hillyer", "47 MySakila Drive", "Lethbridge", "Canada", 3, 2, 2), new Dtos.Store(2, "Jon Stephens", "28 MySQL Boulevard", "Woodridge", "Australia", 2, 1, 1));
    }
}
