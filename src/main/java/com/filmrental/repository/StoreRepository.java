// Owner: Vishwanath — read-only queries for STORE and its related records.
package com.filmrental.repository;

import java.util.List; // Owner: Vishwanath — returns stores, stock, customers, and rentals.

import org.springframework.stereotype.Repository; // Owner: Vishwanath — registers the store query layer.
import org.springframework.transaction.annotation.Transactional; // Owner: Vishwanath — marks store queries read-only.

/**
 * Owner: Vishwanath
 * Reads STORE, manager/address details, inventory, customers, and recent rentals.
 */
@Repository
@Transactional(readOnly = true)
public class StoreRepository extends ReadOnlyRepository {
    private static final String STORE = "SELECT s.store_id,CONCAT(m.first_name,' ',m.last_name),a.address,ci.city,co.country,(SELECT COUNT(*) FROM inventory i WHERE i.store_id=s.store_id),(SELECT COUNT(*) FROM customer cu WHERE cu.store_id=s.store_id),(SELECT COUNT(*) FROM inventory i JOIN rental r ON r.inventory_id=i.inventory_id WHERE i.store_id=s.store_id) FROM store s JOIN staff m ON m.staff_id=s.manager_staff_id JOIN address a ON a.address_id=s.address_id JOIN city ci ON ci.city_id=a.city_id JOIN country co ON co.country_id=ci.country_id ";

    /**
     * Owner: Vishwanath — searches and pages stores with managers and totals.
     */
    public List<Object[]> search(String search, int size, int offset) {
        return rows(STORE + "WHERE LOWER(CONCAT(m.first_name,' ',m.last_name,' ',ci.city)) LIKE LOWER(?1) ORDER BY s.store_id LIMIT ?2 OFFSET ?3", search, size, offset);
    }

    /**
     * Owner: Vishwanath — counts stores matching manager or city search.
     */
    public long countSearch(String search) {
        return count("SELECT COUNT(*) FROM store s JOIN staff m ON m.staff_id=s.manager_staff_id JOIN address a ON a.address_id=s.address_id JOIN city ci ON ci.city_id=a.city_id WHERE LOWER(CONCAT(m.first_name,' ',m.last_name,' ',ci.city)) LIKE LOWER(?1)", search);
    }

    /**
     * Owner: Vishwanath — finds one store with manager, address, and totals.
     */
    public Object[] find(Integer id) {
        return first(STORE + "WHERE s.store_id=?1", id);
    }

    /**
     * Owner: Vishwanath — summarizes copies and their open-rental availability.
     */
    public List<Object[]> inventory(Integer id) {
        return rows("SELECT f.title,COUNT(i.inventory_id),SUM(CASE WHEN NOT EXISTS (SELECT 1 FROM rental r WHERE r.inventory_id=i.inventory_id AND r.return_date IS NULL) THEN 1 ELSE 0 END) FROM inventory i JOIN film f ON f.film_id=i.film_id WHERE i.store_id=?1 GROUP BY f.film_id,f.title ORDER BY f.title", id);
    }

    /**
     * Owner: Vishwanath — returns customers assigned to the selected store.
     */
    public List<Object[]> customers(Integer id) {
        return rows("SELECT customer_id,CONCAT(first_name,' ',last_name),email,active FROM customer WHERE store_id=?1 ORDER BY last_name,first_name", id);
    }

    /**
     * Owner: Vishwanath — returns recent rentals through inventory and film.
     */
    public List<Object[]> rentals(Integer id) {
        return rows("SELECT r.rental_id,CONCAT(c.first_name,' ',c.last_name),f.title,r.rental_date,r.return_date FROM rental r JOIN inventory i ON i.inventory_id=r.inventory_id JOIN film f ON f.film_id=i.film_id JOIN customer c ON c.customer_id=r.customer_id WHERE i.store_id=?1 ORDER BY r.rental_date DESC LIMIT 20", id);
    }
}
