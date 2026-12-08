package com.filmrental.repository;

import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

/** Owner: Shared Team — runs parameterized read-only SQL for feature repositories. */
public abstract class ReadOnlyRepository {
    @PersistenceContext
    protected EntityManager entityManager;

    @SuppressWarnings("unchecked")
    protected List<Object[]> rows(String sql, Object... values) {
        Query query = entityManager.createNativeQuery(sql);
        for (int i = 0; i < values.length; i++) query.setParameter(i + 1, values[i]);
        return query.getResultList();
    }

    protected Object[] first(String sql, Object... values) {
        List<Object[]> found = rows(sql, values);
        return found.isEmpty() ? null : found.get(0);
    }

    protected long count(String sql, Object... values) {
        Query query = entityManager.createNativeQuery(sql);
        for (int i = 0; i < values.length; i++) query.setParameter(i + 1, values[i]);
        return ((Number) query.getSingleResult()).longValue();
    }

    protected int execute(String sql, Object... values) {
        Query query = entityManager.createNativeQuery(sql);
        for (int i = 0; i < values.length; i++) query.setParameter(i + 1, values[i]);
        return query.executeUpdate();
    }
}
