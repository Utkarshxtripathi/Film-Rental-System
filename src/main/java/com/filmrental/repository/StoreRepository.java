package com.filmrental.repository;

import com.filmrental.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;

/** Owner: Vishwanath — accesses Sakila stores. */
public interface StoreRepository extends JpaRepository<Store, Integer> {}
