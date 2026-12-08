package com.filmrental.repository;

import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class ActorRepository extends ReadOnlyRepository {
    private static final String ACTOR = "SELECT a.actor_id,a.first_name,a.last_name,COUNT(fa.film_id) FROM actor a LEFT JOIN film_actor fa ON fa.actor_id=a.actor_id ";


    public List<Object[]> search(String search, int size, int offset) { return rows(ACTOR + "WHERE LOWER(CONCAT(a.first_name,' ',a.last_name)) LIKE LOWER(?1) GROUP BY a.actor_id,a.first_name,a.last_name ORDER BY a.last_name,a.first_name LIMIT ?2 OFFSET ?3", search, size, offset); }

    public long countSearch(String search) { return count("SELECT COUNT(*) FROM actor WHERE LOWER(CONCAT(first_name,' ',last_name)) LIKE LOWER(?1)", search); }

    public Object[] find(Integer id) { return first(ACTOR + "WHERE a.actor_id=?1 GROUP BY a.actor_id,a.first_name,a.last_name", id); }

    public List<Object[]> films(Integer id) { return rows("SELECT f.film_id,f.title,f.release_year,c.name,f.rating,f.rental_rate FROM film_actor fa JOIN film f ON f.film_id=fa.film_id LEFT JOIN film_category fc ON fc.film_id=f.film_id LEFT JOIN category c ON c.category_id=fc.category_id WHERE fa.actor_id=?1 ORDER BY f.title", id); }
}

