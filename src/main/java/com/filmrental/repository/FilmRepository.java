package com.filmrental.repository;

import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Owner: Utkarsh — reads Sakila films and their actor, category, and inventory links. */
@Repository
@Transactional(readOnly = true)
public class FilmRepository extends ReadOnlyRepository {
    private static final String FILM_SELECT =
            "SELECT f.film_id, f.title, f.release_year, " +
            "GROUP_CONCAT(DISTINCT c.name ORDER BY c.name SEPARATOR ', '), " +
            "f.rating, f.rental_rate, f.description, l.name, f.length " +
            "FROM film f LEFT JOIN film_category fc ON fc.film_id=f.film_id " +
            "LEFT JOIN category c ON c.category_id=fc.category_id " +
            "JOIN language l ON l.language_id=f.language_id ";

    private static final String GROUP_BY =
            "GROUP BY f.film_id, f.title, f.release_year, f.rating, f.rental_rate, " +
            "f.description, l.name, f.length ";

    /** Owner: Utkarsh — searches film title, synopsis, and category with database paging. */
    public List<Object[]> search(String like, int size, int offset) {
        return rows(FILM_SELECT +
                "WHERE LOWER(f.title) LIKE LOWER(?1) OR LOWER(COALESCE(f.description,'')) LIKE LOWER(?1) " +
                "OR LOWER(COALESCE(c.name,'')) LIKE LOWER(?1) " + GROUP_BY +
                "ORDER BY f.title LIMIT ?2 OFFSET ?3", like, size, offset);
    }

    /** Owner: Utkarsh — counts distinct matching films for page navigation. */
    public long countSearch(String like) {
        return count("SELECT COUNT(DISTINCT f.film_id) FROM film f " +
                "LEFT JOIN film_category fc ON fc.film_id=f.film_id " +
                "LEFT JOIN category c ON c.category_id=fc.category_id " +
                "WHERE LOWER(f.title) LIKE LOWER(?1) OR LOWER(COALESCE(f.description,'')) LIKE LOWER(?1) " +
                "OR LOWER(COALESCE(c.name,'')) LIKE LOWER(?1)", like);
    }

    /** Owner: Utkarsh — loads a selected film with readable category and language values. */
    public Object[] find(Integer id) {
        return first(FILM_SELECT + "WHERE f.film_id=?1 " + GROUP_BY, id);
    }

    /** Owner: Utkarsh — follows FILM_ACTOR to actor names. */
    public List<Object[]> actors(Integer id) {
        return rows("SELECT a.actor_id, a.first_name, a.last_name FROM film_actor fa " +
                "JOIN actor a ON a.actor_id=fa.actor_id WHERE fa.film_id=?1 " +
                "ORDER BY a.last_name, a.first_name", id);
    }

    /** Owner: Utkarsh — follows FILM_CATEGORY to category names. */
    public List<Object[]> categories(Integer id) {
        return rows("SELECT c.category_id, c.name FROM film_category fc " +
                "JOIN category c ON c.category_id=fc.category_id WHERE fc.film_id=?1 " +
                "ORDER BY c.name", id);
    }

    /** Owner: Utkarsh — summarizes copy availability by store location without exposing store keys. */
    public List<Object[]> availability(Integer id) {
        return rows("SELECT ci.city, co.country, COUNT(i.inventory_id), " +
                "SUM(CASE WHEN NOT EXISTS (SELECT 1 FROM rental r WHERE r.inventory_id=i.inventory_id " +
                "AND r.return_date IS NULL) THEN 1 ELSE 0 END), " +
                "SUM(CASE WHEN EXISTS (SELECT 1 FROM rental r WHERE r.inventory_id=i.inventory_id " +
                "AND r.return_date IS NULL) THEN 1 ELSE 0 END) " +
                "FROM inventory i JOIN store s ON s.store_id=i.store_id " +
                "JOIN address ad ON ad.address_id=s.address_id " +
                "JOIN city ci ON ci.city_id=ad.city_id " +
                "JOIN country co ON co.country_id=ci.country_id " +
                "WHERE i.film_id=?1 GROUP BY s.store_id, ci.city, co.country " +
                "ORDER BY co.country, ci.city", id);
    }
}
