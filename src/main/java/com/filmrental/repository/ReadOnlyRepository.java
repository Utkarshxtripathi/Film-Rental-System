package com.filmrental.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.util.List;

/** Executes parameterized read-only SQL from repository methods without query annotations. */
public abstract class ReadOnlyRepository {
    @PersistenceContext
    private EntityManager entityManager;

    protected List<Object[]> rows(String sql, Object... values) {
        Query query = entityManager.createNativeQuery(sql);
        for (int i = 0; i < values.length; i++) query.setParameter(i + 1, values[i]);
        return query.getResultList();
    }

    protected Object[] first(String sql, Object... values) {
        List<Object[]> results = rows(sql, values);
        return results.isEmpty() ? null : results.get(0);
    }

    protected long count(String sql, Object... values) {
        Query query = entityManager.createNativeQuery(sql);
        for (int i = 0; i < values.length; i++) query.setParameter(i + 1, values[i]);
        return ((Number) query.getSingleResult()).longValue();
    }
}
