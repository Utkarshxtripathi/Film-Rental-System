// Owner: Shared Team — carries API data for Utkarsh, Janhavi, Ganesh, Ranjan, and Vishwanath.
package com.filmrental.dto;

import java.math.BigDecimal; // Owner: Shared Team — represents Sakila rental and payment amounts.
import java.util.List; // Owner: Shared Team — carries lists and paged API results.

/**
 * Owner: Shared Team
 * Defines small response records used by the five feature APIs.
 */
public final class Dtos {
    /** Owner: Shared Team — prevents utility-only DTO construction. */
    private Dtos() {}

    /** Owner: Shared Team — wraps one page of a member's master-table results. */
    public record Page<T>(List<T> content, int page, int size, long total) {}
    /** Owner: Janhavi — returns an actor and their film count. */
    public record Actor(String recordKey, String firstName, String lastName, long filmCount) {}
    /** Owner: Janhavi — returns one film in an actor's filmography. */
    public record FilmCredit(String title, Integer year, String category, String rating, BigDecimal rentalRate) {}
    /** Owner: Ganesh — returns a category and its film count. */
    public record Category(String name, long filmCount) {}
    /** Owner: Ganesh — returns one film belonging to a category. */
    public record CategoryFilm(String title, Integer year, String rating, BigDecimal rentalRate) {}
    /** Owner: Vishwanath — returns a store with its manager, address, and counts. */
    public record Store(String recordKey, String manager, String address, String city, String country, long inventoryCount, long customerCount, long rentalCount) {}
    /** Owner: Vishwanath — summarizes copy availability for one film at a store. */
    public record StoreInventory(String filmTitle, long totalCopies, long availableCopies) {}
    /** Owner: Vishwanath — returns a customer assigned to a store. */
    public record StoreCustomer(String name, String email, Boolean active) {}
    /** Owner: Vishwanath — returns a recent store rental. */
    public record StoreRental(String customer, String filmTitle, String rentalDate, String returnDate) {}
}
