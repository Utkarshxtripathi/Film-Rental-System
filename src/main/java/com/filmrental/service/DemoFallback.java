package com.filmrental.service;

import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionException;

/** Owner: Vishwanath — supplies demo records when a read cannot reach Sakila. */
@Component
public class DemoFallback {
    public <T> T read(Supplier<T> databaseRead, Supplier<T> fallback) {
        try {
            return databaseRead.get();
        } catch (DataAccessException | TransactionException ex) {
            return fallback.get();
        }
    }
}
