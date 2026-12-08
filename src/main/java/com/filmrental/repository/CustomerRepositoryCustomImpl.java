package com.filmrental.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Owner: Ranjan — implements customer operations as named repository methods. */
@Repository
@Transactional(readOnly = true)
public class CustomerRepositoryCustomImpl extends ReadOnlyRepository implements CustomerRepositoryCustom {
    private static final String SUMMARY = "SELECT c.customer_id,c.store_id,c.first_name,c.last_name,c.email,a.address,ci.city,co.country,c.active,c.create_date,c.address_id FROM customer c LEFT JOIN address a ON a.address_id=c.address_id LEFT JOIN city ci ON ci.city_id=a.city_id LEFT JOIN country co ON co.country_id=ci.country_id ";
    private static final String FILTER = "WHERE (?1 IS NULL OR ?1='' OR LOWER(c.first_name) LIKE LOWER(CONCAT('%',?1,'%')) OR LOWER(c.last_name) LIKE LOWER(CONCAT('%',?1,'%')) OR LOWER(COALESCE(c.email,'')) LIKE LOWER(CONCAT('%',?1,'%')) OR LOWER(COALESCE(ci.city,'')) LIKE LOWER(CONCAT('%',?1,'%'))) ";

    public List<Object[]> findCustomerSummaries(String search, int limit, int offset) {
        return rows(SUMMARY + FILTER + "ORDER BY c.customer_id LIMIT ?2 OFFSET ?3", search, limit, offset);
    }

    public long countCustomerSummaries(String search) {
        return count("SELECT COUNT(*) FROM customer c LEFT JOIN address a ON a.address_id=c.address_id LEFT JOIN city ci ON ci.city_id=a.city_id " + FILTER, search);
    }

    public List<Object[]> findCustomerSummaryById(Integer id) {
        return rows(SUMMARY + "WHERE c.customer_id=?1", id);
    }

    public List<Object[]> findRentalsByCustomerId(Integer customerId) {
        return rows("SELECT r.rental_id,r.inventory_id,COALESCE(f.title,'Unknown Film'),r.rental_date,r.return_date FROM rental r LEFT JOIN inventory i ON i.inventory_id=r.inventory_id LEFT JOIN film f ON f.film_id=i.film_id WHERE r.customer_id=?1 ORDER BY r.rental_date DESC", customerId);
    }

    public List<Object[]> findPaymentsByCustomerId(Integer customerId) {
        return rows("SELECT p.payment_id,p.rental_id,p.amount,p.payment_date FROM payment p WHERE p.customer_id=?1 ORDER BY p.payment_date DESC", customerId);
    }

    public Optional<Integer> findCountryIdByName(String country) {
        return firstInteger("SELECT country_id FROM country WHERE LOWER(country)=LOWER(?1) LIMIT 1", country);
    }

    @Transactional
    public void insertCountry(String country) {
        execute("INSERT INTO country (country) VALUES (?1)", country);
    }

    public Optional<Integer> findCityIdByNameAndCountry(String city, Integer countryId) {
        return firstInteger("SELECT city_id FROM city WHERE LOWER(city)=LOWER(?1) AND country_id=?2 LIMIT 1", city, countryId);
    }

    @Transactional
    public void insertCity(String city, Integer countryId) {
        execute("INSERT INTO city (city,country_id) VALUES (?1,?2)", city, countryId);
    }

    @Transactional
    public void insertAddress(String address, Integer cityId) {
        execute("INSERT INTO address (address,district,city_id,phone,location) VALUES (?1,'General',?2,'0000000000',ST_GeomFromText('POINT(0 0)',0))", address, cityId);
    }

    public Integer getLastInsertId() {
        return firstInteger("SELECT LAST_INSERT_ID()").orElseThrow();
    }

    private Optional<Integer> firstInteger(String sql, Object... values) {
        var query = entityManager.createNativeQuery(sql);
        for (int i = 0; i < values.length; i++) query.setParameter(i + 1, values[i]);
        List<?> found = query.getResultList();
        return found.isEmpty() ? Optional.empty() : Optional.of(((Number) found.get(0)).intValue());
    }
}
