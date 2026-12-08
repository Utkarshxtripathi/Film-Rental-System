package com.filmrental.service;

import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Component
public class DemoFallback {
    public <T> T read(Supplier<T> databaseRead, Supplier<T> fallback) {
        try {
            return databaseRead.get();
        } catch (DataAccessException ex) {
            return fallback.get();
        }
    }
}
