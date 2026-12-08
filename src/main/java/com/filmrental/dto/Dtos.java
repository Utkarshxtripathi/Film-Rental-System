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
    /** Owner: Utkarsh — returns a film and its Sakila details. */
    public record Film(Integer id, String title, Integer year, String category, String rating, BigDecimal rentalRate, String description, String language) {}
    /** Owner: Utkarsh — returns an actor linked to a selected film. */
    public record FilmActor(Integer id, String firstName, String lastName, String character) {}
    /** Owner: Utkarsh — returns a category linked to a selected film. */
    public record FilmCategory(Integer id, String name) {}
    /** Owner: Utkarsh — returns an inventory copy and whether it is checked out. */
    public record InventoryCopy(Integer id, Integer storeId, String status) {}
    /** Owner: Janhavi — returns an actor and their film count. */
    public record Actor(Integer id, String firstName, String lastName, long filmCount) {}
    /** Owner: Janhavi — returns one film in an actor's filmography. */
    public record FilmCredit(Integer id, String title, Integer year, String category, String rating, BigDecimal rentalRate) {}
    /** Owner: Ganesh — returns a category and its film count. */
    public record Category(Integer id, String name, long filmCount) {}
    /** Owner: Ganesh — returns one film belonging to a category. */
    public record CategoryFilm(Integer id, String title, Integer year, String rating, BigDecimal rentalRate) {}
    /** Owner: Ranjan — returns a customer profile. */
    public record Customer(Integer id, String firstName, String lastName, String email, Integer storeId, Boolean active, String address, String city, String country) {}
    /** Owner: Ranjan — returns one rental and its linked film and payment. */
    public record Rental(Integer id, String filmTitle, String rentalDate, String returnDate, BigDecimal amount) {}
    /** Owner: Ranjan — returns one payment record without processing a payment. */
    public record Payment(Integer id, BigDecimal amount, String paymentDate, Integer rentalId) {}
    /** Owner: Vishwanath — returns a store with its manager, address, and counts. */
    public record Store(Integer id, String manager, String address, String city, String country, long inventoryCount, long customerCount, long rentalCount) {}
    /** Owner: Vishwanath — summarizes copy availability for one film at a store. */
    public record StoreInventory(String filmTitle, long totalCopies, long availableCopies) {}
    /** Owner: Vishwanath — returns a customer assigned to a store. */
    public record StoreCustomer(Integer id, String name, String email, Boolean active) {}
    /** Owner: Vishwanath — returns a recent store rental. */
    public record StoreRental(Integer id, String customer, String filmTitle, String rentalDate, String returnDate) {}
}
